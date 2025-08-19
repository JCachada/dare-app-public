// ABOUTME: Unit tests for NotificationsService business logic
// ABOUTME: Tests notification creation, cross-role targeting, and multi-device scenarios
import { Test, TestingModule } from '@nestjs/testing';
import { getRepositoryToken } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { NotFoundException } from '@nestjs/common';
import { NotificationsService } from '../../../src/notifications/notifications.service';
import { Notification } from '../../../src/entities/notification.entity';
import { NotificationPreference } from '../../../src/entities/notification-preference.entity';
import { Device, DeviceRole } from '../../../src/entities/device.entity';
import { AppWebSocketGateway } from '../../../src/websocket/websocket.gateway';
import { CreateNotificationDto } from '../../../src/notifications/dto/create-notification.dto';

describe('NotificationsService', () => {
  let service: NotificationsService;
  let notificationRepository: Repository<Notification>;
  let deviceRepository: Repository<Device>;
  let websocketGateway: AppWebSocketGateway;

  const mockNotificationRepository = {
    create: jest.fn(),
    save: jest.fn(),
    find: jest.fn(),
    findOne: jest.fn(),
    update: jest.fn(),
  };

  const mockNotificationPreferenceRepository = {
    find: jest.fn(),
    findOne: jest.fn(),
    create: jest.fn(),
    save: jest.fn(),
  };

  const mockDeviceRepository = {
    findOne: jest.fn(),
    find: jest.fn(),
  };

  const mockWebSocketGateway = {
    emitToDevice: jest.fn(),
  };

  beforeEach(async () => {
    const module: TestingModule = await Test.createTestingModule({
      providers: [
        NotificationsService,
        {
          provide: getRepositoryToken(Notification),
          useValue: mockNotificationRepository,
        },
        {
          provide: getRepositoryToken(NotificationPreference),
          useValue: mockNotificationPreferenceRepository,
        },
        {
          provide: getRepositoryToken(Device),
          useValue: mockDeviceRepository,
        },
        {
          provide: AppWebSocketGateway,
          useValue: mockWebSocketGateway,
        },
      ],
    }).compile();

    service = module.get<NotificationsService>(NotificationsService);
    notificationRepository = module.get<Repository<Notification>>(
      getRepositoryToken(Notification),
    );
    deviceRepository = module.get<Repository<Device>>(
      getRepositoryToken(Device),
    );
    websocketGateway = module.get<AppWebSocketGateway>(AppWebSocketGateway);
  });

  beforeEach(() => {
    jest.resetAllMocks();
  });

  describe('createNotificationForCrossRoleAction', () => {
    const sessionId = '123e4567-e89b-12d3-a456-426614174000';
    const actorDeviceId = '123e4567-e89b-12d3-a456-426614174001';
    const eventType = 'dare.created';
    const message = 'New dare created: Test Dare';

    it('should create notifications for all opposite role devices when actor is DARER', async () => {
      // Arrange
      const actorDevice = {
        id: actorDeviceId,
        sessionId,
        role: DeviceRole.DARER,
      };

      const targetDevices = [
        {
          id: '123e4567-e89b-12d3-a456-426614174002',
          sessionId,
          role: DeviceRole.DOER,
        },
        {
          id: '123e4567-e89b-12d3-a456-426614174003',
          sessionId,
          role: DeviceRole.DOER,
        },
        {
          id: '123e4567-e89b-12d3-a456-426614174004',
          sessionId,
          role: DeviceRole.DOER,
        },
      ];

      const savedNotifications = targetDevices.map((device, index) => ({
        id: `notif-${index}`,
        sessionId,
        message,
        eventType,
        targetDeviceId: device.id,
        createdAt: new Date(),
      }));

      mockDeviceRepository.findOne.mockResolvedValue(actorDevice);
      mockDeviceRepository.find.mockResolvedValue(targetDevices);
      mockNotificationRepository.create.mockImplementation((dto) => dto);
      mockNotificationRepository.save
        .mockResolvedValueOnce(savedNotifications[0])
        .mockResolvedValueOnce(savedNotifications[1])
        .mockResolvedValueOnce(savedNotifications[2]);

      // Act
      await service.createNotificationForCrossRoleAction(
        sessionId,
        actorDeviceId,
        eventType,
        message,
      );

      // Assert
      expect(mockDeviceRepository.findOne).toHaveBeenCalledWith({
        where: { id: actorDeviceId },
      });
      expect(mockDeviceRepository.find).toHaveBeenCalledWith({
        where: {
          sessionId,
          role: DeviceRole.DOER,
        },
      });

      // Verify notification creation for each target device
      expect(mockNotificationRepository.create).toHaveBeenCalledTimes(3);
      expect(mockNotificationRepository.save).toHaveBeenCalledTimes(3);

      targetDevices.forEach((device) => {
        expect(mockNotificationRepository.create).toHaveBeenCalledWith({
          sessionId,
          message,
          eventType,
          targetDeviceId: device.id,
        });
      });

      // Verify WebSocket emissions for each target device
      expect(mockWebSocketGateway.emitToDevice).toHaveBeenCalledTimes(3);
      savedNotifications.forEach((notif) => {
        expect(mockWebSocketGateway.emitToDevice).toHaveBeenCalledWith(
          sessionId,
          notif.targetDeviceId,
          'notification',
          {
            id: notif.id,
            message: notif.message,
            eventType: notif.eventType,
            createdAt: notif.createdAt,
          },
        );
      });
    });

    it('should create notifications for all opposite role devices when actor is DOER', async () => {
      // Arrange
      const actorDevice = {
        id: actorDeviceId,
        sessionId,
        role: DeviceRole.DOER,
      };

      const targetDevices = [
        {
          id: '123e4567-e89b-12d3-a456-426614174005',
          sessionId,
          role: DeviceRole.DARER,
        },
        {
          id: '123e4567-e89b-12d3-a456-426614174006',
          sessionId,
          role: DeviceRole.DARER,
        },
      ];

      const savedNotifications = targetDevices.map((device, index) => ({
        id: `notif-${index}`,
        sessionId,
        message,
        eventType,
        targetDeviceId: device.id,
        createdAt: new Date(),
      }));

      mockDeviceRepository.findOne.mockResolvedValue(actorDevice);
      mockDeviceRepository.find.mockResolvedValue(targetDevices);
      mockNotificationRepository.create.mockImplementation((dto) => dto);
      mockNotificationRepository.save
        .mockResolvedValueOnce(savedNotifications[0])
        .mockResolvedValueOnce(savedNotifications[1]);

      // Act
      await service.createNotificationForCrossRoleAction(
        sessionId,
        actorDeviceId,
        eventType,
        message,
      );

      // Assert
      expect(mockDeviceRepository.findOne).toHaveBeenCalledWith({
        where: { id: actorDeviceId },
      });
      expect(mockDeviceRepository.find).toHaveBeenCalledWith({
        where: {
          sessionId,
          role: DeviceRole.DARER,
        },
      });

      // Verify notification creation for each target device
      expect(mockNotificationRepository.create).toHaveBeenCalledTimes(2);
      expect(mockNotificationRepository.save).toHaveBeenCalledTimes(2);

      targetDevices.forEach((device) => {
        expect(mockNotificationRepository.create).toHaveBeenCalledWith({
          sessionId,
          message,
          eventType,
          targetDeviceId: device.id,
        });
      });

      // Verify WebSocket emissions for each target device
      expect(mockWebSocketGateway.emitToDevice).toHaveBeenCalledTimes(2);
      savedNotifications.forEach((notif) => {
        expect(mockWebSocketGateway.emitToDevice).toHaveBeenCalledWith(
          sessionId,
          notif.targetDeviceId,
          'notification',
          {
            id: notif.id,
            message: notif.message,
            eventType: notif.eventType,
            createdAt: notif.createdAt,
          },
        );
      });
    });

    it('should handle case when no target devices exist', async () => {
      // Arrange
      const actorDevice = {
        id: actorDeviceId,
        sessionId,
        role: DeviceRole.DARER,
      };

      mockDeviceRepository.findOne.mockResolvedValue(actorDevice);
      mockDeviceRepository.find.mockResolvedValue([]); // No target devices

      // Act
      await service.createNotificationForCrossRoleAction(
        sessionId,
        actorDeviceId,
        eventType,
        message,
      );

      // Assert
      expect(mockDeviceRepository.findOne).toHaveBeenCalledWith({
        where: { id: actorDeviceId },
      });
      expect(mockDeviceRepository.find).toHaveBeenCalledWith({
        where: {
          sessionId,
          role: DeviceRole.DOER,
        },
      });

      // Verify no notifications were created
      expect(mockNotificationRepository.create).not.toHaveBeenCalled();
      expect(mockNotificationRepository.save).not.toHaveBeenCalled();
      expect(mockWebSocketGateway.emitToDevice).not.toHaveBeenCalled();
    });

    it('should handle case when actor device is not found', async () => {
      // Arrange
      mockDeviceRepository.findOne.mockResolvedValue(null);

      // Act
      await service.createNotificationForCrossRoleAction(
        sessionId,
        actorDeviceId,
        eventType,
        message,
      );

      // Assert
      expect(mockDeviceRepository.findOne).toHaveBeenCalledWith({
        where: { id: actorDeviceId },
      });

      // Should not proceed to find target devices or create notifications
      expect(mockDeviceRepository.find).not.toHaveBeenCalled();
      expect(mockNotificationRepository.create).not.toHaveBeenCalled();
      expect(mockNotificationRepository.save).not.toHaveBeenCalled();
      expect(mockWebSocketGateway.emitToDevice).not.toHaveBeenCalled();
    });

    it('should create notification for single opposite role device', async () => {
      // Arrange
      const actorDevice = {
        id: actorDeviceId,
        sessionId,
        role: DeviceRole.DOER,
      };

      const targetDevices = [
        {
          id: '123e4567-e89b-12d3-a456-426614174007',
          sessionId,
          role: DeviceRole.DARER,
        },
      ];

      const savedNotification = {
        id: 'notif-single',
        sessionId,
        message,
        eventType,
        targetDeviceId: targetDevices[0].id,
        createdAt: new Date(),
      };

      mockDeviceRepository.findOne.mockResolvedValue(actorDevice);
      mockDeviceRepository.find.mockResolvedValue(targetDevices);
      mockNotificationRepository.create.mockImplementation((dto) => dto);
      mockNotificationRepository.save.mockResolvedValue(savedNotification);

      // Act
      await service.createNotificationForCrossRoleAction(
        sessionId,
        actorDeviceId,
        eventType,
        message,
      );

      // Assert
      expect(mockNotificationRepository.create).toHaveBeenCalledTimes(1);
      expect(mockNotificationRepository.save).toHaveBeenCalledTimes(1);
      expect(mockWebSocketGateway.emitToDevice).toHaveBeenCalledTimes(1);

      expect(mockNotificationRepository.create).toHaveBeenCalledWith({
        sessionId,
        message,
        eventType,
        targetDeviceId: targetDevices[0].id,
      });

      expect(mockWebSocketGateway.emitToDevice).toHaveBeenCalledWith(
        sessionId,
        savedNotification.targetDeviceId,
        'notification',
        {
          id: savedNotification.id,
          message: savedNotification.message,
          eventType: savedNotification.eventType,
          createdAt: savedNotification.createdAt,
        },
      );
    });
  });

  describe('createNotification', () => {
    it('should create notification and emit WebSocket event', async () => {
      // Arrange
      const createNotificationDto: CreateNotificationDto = {
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        message: 'Test notification',
        eventType: 'test.event',
        targetDeviceId: '123e4567-e89b-12d3-a456-426614174001',
      };

      const savedNotification = {
        id: 'notif-123',
        ...createNotificationDto,
        createdAt: new Date(),
      };

      mockNotificationRepository.create.mockReturnValue(createNotificationDto);
      mockNotificationRepository.save.mockResolvedValue(savedNotification);

      // Act
      const result = await service.createNotification(createNotificationDto);

      // Assert
      expect(mockNotificationRepository.create).toHaveBeenCalledWith(
        createNotificationDto,
      );
      expect(mockNotificationRepository.save).toHaveBeenCalledWith(
        createNotificationDto,
      );
      expect(mockWebSocketGateway.emitToDevice).toHaveBeenCalledWith(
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
      expect(result).toEqual(savedNotification);
    });
  });

  describe('findBySessionAndDevice', () => {
    it('should find notifications for session and device', async () => {
      // Arrange
      const sessionId = '123e4567-e89b-12d3-a456-426614174000';
      const deviceId = '123e4567-e89b-12d3-a456-426614174001';
      const notifications = [
        {
          id: 'notif-1',
          sessionId,
          targetDeviceId: deviceId,
          message: 'Test 1',
          eventType: 'test.event',
          createdAt: new Date(),
        },
        {
          id: 'notif-2',
          sessionId,
          targetDeviceId: deviceId,
          message: 'Test 2',
          eventType: 'test.event',
          createdAt: new Date(),
        },
      ];

      mockNotificationRepository.find.mockResolvedValue(notifications);

      // Act
      const result = await service.findBySessionAndDevice(sessionId, deviceId);

      // Assert
      expect(mockNotificationRepository.find).toHaveBeenCalledWith({
        where: {
          sessionId,
          targetDeviceId: deviceId,
        },
        order: {
          createdAt: 'DESC',
        },
      });
      expect(result).toEqual(notifications);
    });
  });

  describe('markAsRead', () => {
    it('should mark notification as read', async () => {
      // Arrange
      const notificationId = 'notif-123';
      const deviceId = '123e4567-e89b-12d3-a456-426614174001';
      const notification = {
        id: notificationId,
        targetDeviceId: deviceId,
        readByDeviceId: null,
      };
      const updatedNotification = {
        ...notification,
        readByDeviceId: deviceId,
      };

      mockNotificationRepository.findOne.mockResolvedValue(notification);
      mockNotificationRepository.save.mockResolvedValue(updatedNotification);

      // Act
      const result = await service.markAsRead(notificationId, deviceId);

      // Assert
      expect(mockNotificationRepository.findOne).toHaveBeenCalledWith({
        where: { id: notificationId },
      });
      expect(mockNotificationRepository.save).toHaveBeenCalledWith({
        ...notification,
        readByDeviceId: deviceId,
      });
      expect(result).toEqual(updatedNotification);
    });

    it('should throw NotFoundException when notification not found', async () => {
      // Arrange
      const notificationId = 'invalid-id';
      const deviceId = '123e4567-e89b-12d3-a456-426614174001';

      mockNotificationRepository.findOne.mockResolvedValue(null);

      // Act & Assert
      await expect(
        service.markAsRead(notificationId, deviceId),
      ).rejects.toThrow(NotFoundException);
    });

    it('should throw NotFoundException when device is not target', async () => {
      // Arrange
      const notificationId = 'notif-123';
      const deviceId = '123e4567-e89b-12d3-a456-426614174001';
      const notification = {
        id: notificationId,
        targetDeviceId: 'other-device-id',
        readByDeviceId: null,
      };

      mockNotificationRepository.findOne.mockResolvedValue(notification);

      // Act & Assert
      await expect(
        service.markAsRead(notificationId, deviceId),
      ).rejects.toThrow(NotFoundException);
    });
  });
});
