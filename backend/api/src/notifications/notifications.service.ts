import { Injectable, NotFoundException } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository, IsNull } from 'typeorm';
import { Notification } from '../entities/notification.entity';
import { NotificationPreference } from '../entities/notification-preference.entity';
import { Device, DeviceRole } from '../entities/device.entity';
import { CreateNotificationDto } from './dto/create-notification.dto';

@Injectable()
export class NotificationsService {
  constructor(
    @InjectRepository(Notification)
    private notificationRepository: Repository<Notification>,
    @InjectRepository(NotificationPreference)
    private notificationPreferenceRepository: Repository<NotificationPreference>,
    @InjectRepository(Device)
    private deviceRepository: Repository<Device>,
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
    try {
      // Find the actor device to determine their role
      const actorDevice = await this.deviceRepository.findOne({
        where: { id: actorDeviceId },
      });

      if (!actorDevice) {
        console.log(`[NotificationsService] Actor device not found: ${actorDeviceId}`);
        return;
      }

      console.log(`[NotificationsService] Actor device found: role=${actorDevice.role}, deviceId=${actorDeviceId}`);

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

      console.log(`[NotificationsService] Found ${targetDevices.length} target devices with role ${targetRole} in session ${sessionId}`);

      if (targetDevices.length === 0) {
        console.log(`[NotificationsService] No target devices found for opposite role ${targetRole} in session ${sessionId}`);
        return;
      }

      // Create notifications for all target devices
      for (const targetDevice of targetDevices) {
        console.log(`[NotificationsService] Creating notification for target device: ${targetDevice.id}`);
        await this.createNotification({
          sessionId,
          message,
          eventType,
          targetDeviceId: targetDevice.id,
        });
        console.log(`[NotificationsService] Notification created successfully for device: ${targetDevice.id}`);
      }
    } catch (error) {
      console.error(`[NotificationsService] Error creating cross-role notification:`, error);
      // Don't rethrow to avoid breaking the main operation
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
