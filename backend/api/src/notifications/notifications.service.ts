import { Injectable, NotFoundException } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository, IsNull } from 'typeorm';
import { Notification } from '../entities/notification.entity';
import { NotificationPreference } from '../entities/notification-preference.entity';
import { Device, DeviceRole } from '../entities/device.entity';
import { CreateNotificationDto } from './dto/create-notification.dto';
import { AppWebSocketGateway } from '../websocket/websocket.gateway';

@Injectable()
export class NotificationsService {
  constructor(
    @InjectRepository(Notification)
    private notificationRepository: Repository<Notification>,
    @InjectRepository(NotificationPreference)
    private notificationPreferenceRepository: Repository<NotificationPreference>,
    @InjectRepository(Device)
    private deviceRepository: Repository<Device>,
    private websocketGateway: AppWebSocketGateway,
  ) {}

  async createNotification(
    createNotificationDto: CreateNotificationDto,
  ): Promise<Notification> {
    const notification = this.notificationRepository.create(
      createNotificationDto,
    );
    const savedNotification = await this.notificationRepository.save(
      notification,
    );

    // Emit real-time event to target device
    this.websocketGateway.emitToDevice(
      savedNotification.sessionId,
      savedNotification.targetDeviceId,
      'notification',
      {
        id: savedNotification.id,
        message: savedNotification.message,
        eventType: savedNotification.eventType,
        createdAt: savedNotification.createdAt,
      },
    );

    return savedNotification;
  }

  async findBySessionAndDevice(
    sessionId: string,
    deviceId: string,
  ): Promise<Notification[]> {
    return this.notificationRepository.find({
      where: {
        sessionId,
        targetDeviceId: deviceId,
      },
      order: {
        createdAt: 'DESC',
      },
    });
  }

  async markAsRead(
    notificationId: string,
    deviceId: string,
  ): Promise<Notification> {
    const notification = await this.notificationRepository.findOne({
      where: { id: notificationId },
    });

    if (!notification) {
      throw new NotFoundException('Notification not found');
    }

    if (notification.targetDeviceId !== deviceId) {
      throw new NotFoundException('Notification not found');
    }

    notification.readByDeviceId = deviceId;
    return this.notificationRepository.save(notification);
  }

  async markAllAsRead(sessionId: string, deviceId: string): Promise<void> {
    await this.notificationRepository.update(
      {
        sessionId,
        targetDeviceId: deviceId,
        readByDeviceId: IsNull(),
      },
      {
        readByDeviceId: deviceId,
      },
    );
  }

  async createNotificationForCrossRoleAction(
    sessionId: string,
    actorDeviceId: string,
    eventType: string,
    message: string,
  ): Promise<void> {
    // Find the actor device to determine their role
    const actorDevice = await this.deviceRepository.findOne({
      where: { id: actorDeviceId },
    });

    if (!actorDevice) {
      return;
    }

    // Find devices in the session with the opposite role
    const targetRole =
      actorDevice.role === DeviceRole.DARER
        ? DeviceRole.DOER
        : DeviceRole.DARER;
    const targetDevices = await this.deviceRepository.find({
      where: {
        sessionId,
        role: targetRole,
      },
    });

    // Create notifications for all target devices
    for (const targetDevice of targetDevices) {
      await this.createNotification({
        sessionId,
        message,
        eventType,
        targetDeviceId: targetDevice.id,
      });
    }
  }

  async getNotificationPreferences(
    deviceId: string,
  ): Promise<NotificationPreference[]> {
    return this.notificationPreferenceRepository.find({
      where: { deviceId },
    });
  }

  async updateNotificationPreference(
    deviceId: string,
    eventType: string,
    pushEnabled: boolean,
  ): Promise<NotificationPreference> {
    let preference = await this.notificationPreferenceRepository.findOne({
      where: { deviceId, eventType },
    });

    if (preference) {
      preference.pushEnabled = pushEnabled;
    } else {
      preference = this.notificationPreferenceRepository.create({
        deviceId,
        eventType,
        pushEnabled,
      });
    }

    return this.notificationPreferenceRepository.save(preference);
  }
}
