// ABOUTME: Unit tests for SessionsService business logic
// ABOUTME: Tests session creation, device registration, and error conditions
import { Test, TestingModule } from '@nestjs/testing';
import { getRepositoryToken } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { ConflictException, NotFoundException } from '@nestjs/common';
import { SessionsService } from '../../../src/sessions/sessions.service';
import { Session } from '../../../src/entities/session.entity';
import { Device, DeviceRole } from '../../../src/entities/device.entity';

describe('SessionsService', () => {
  let service: SessionsService;
  let sessionRepository: Repository<Session>;
  let deviceRepository: Repository<Device>;

  const mockSessionRepository = {
    create: jest.fn(),
    save: jest.fn(),
    findOne: jest.fn(),
  };

  const mockDeviceRepository = {
    create: jest.fn(),
    save: jest.fn(),
    findOne: jest.fn(),
  };

  beforeEach(async () => {
    const module: TestingModule = await Test.createTestingModule({
      providers: [
        SessionsService,
        {
          provide: getRepositoryToken(Session),
          useValue: mockSessionRepository,
        },
        {
          provide: getRepositoryToken(Device),
          useValue: mockDeviceRepository,
        },
      ],
    }).compile();

    service = module.get<SessionsService>(SessionsService);
    sessionRepository = module.get<Repository<Session>>(
      getRepositoryToken(Session),
    );
    deviceRepository = module.get<Repository<Device>>(
      getRepositoryToken(Device),
    );
  });

  afterEach(() => {
    jest.clearAllMocks();
  });

  describe('createSession', () => {
    it('should create a session and device successfully', async () => {
      const createSessionDto = {
        role: DeviceRole.DARER,
        friendlyName: 'Test Darer',
      };

      const mockSession = {
        id: '123e4567-e89b-12d3-a456-426614174000',
        createdByDeviceId: 'temp',
      };
      const mockDevice = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        role: DeviceRole.DARER,
        friendlyName: 'Test Darer',
      };

      mockSessionRepository.create.mockReturnValue(mockSession);
      mockSessionRepository.save
        .mockResolvedValueOnce(mockSession)
        .mockResolvedValueOnce({
          ...mockSession,
          createdByDeviceId: '123e4567-e89b-12d3-a456-426614174001',
        });
      mockDeviceRepository.create.mockReturnValue(mockDevice);
      mockDeviceRepository.save.mockResolvedValue(mockDevice);

      const result = await service.createSession(createSessionDto);

      expect(result).toEqual({
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        deviceId: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DARER,
      });
      expect(mockSessionRepository.create).toHaveBeenCalledWith({
        createdByDeviceId: 'temp',
      });
      expect(mockDeviceRepository.create).toHaveBeenCalledWith({
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        role: DeviceRole.DARER,
        friendlyName: 'Test Darer',
      });
    });
  });

  describe('createDevice', () => {
    it('should create a device successfully', async () => {
      const createDeviceDto = {
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        role: DeviceRole.DOER,
        friendlyName: 'Test Doer',
      };

      const mockSession = { id: '123e4567-e89b-12d3-a456-426614174000' };
      const mockDevice = {
        id: '123e4567-e89b-12d3-a456-426614174002',
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        role: DeviceRole.DOER,
        friendlyName: 'Test Doer',
      };

      mockSessionRepository.findOne.mockResolvedValue(mockSession);
      mockDeviceRepository.findOne.mockResolvedValue(null);
      mockDeviceRepository.create.mockReturnValue(mockDevice);
      mockDeviceRepository.save.mockResolvedValue(mockDevice);

      const result = await service.createDevice(createDeviceDto);

      expect(result).toEqual({
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        deviceId: '123e4567-e89b-12d3-a456-426614174002',
        role: DeviceRole.DOER,
      });
    });

    it('should throw NotFoundException if session does not exist', async () => {
      const createDeviceDto = {
        sessionId: '123e4567-e89b-12d3-a456-426614174999',
        role: DeviceRole.DOER,
        friendlyName: 'Test Doer',
      };

      mockSessionRepository.findOne.mockResolvedValue(null);

      await expect(service.createDevice(createDeviceDto)).rejects.toThrow(
        NotFoundException,
      );
    });

    it('should throw ConflictException if role is already taken', async () => {
      const createDeviceDto = {
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        role: DeviceRole.DARER,
        friendlyName: 'Another Darer',
      };

      const mockSession = { id: '123e4567-e89b-12d3-a456-426614174000' };
      const existingDevice = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        role: DeviceRole.DARER,
      };

      mockSessionRepository.findOne.mockResolvedValue(mockSession);
      mockDeviceRepository.findOne.mockResolvedValue(existingDevice);

      await expect(service.createDevice(createDeviceDto)).rejects.toThrow(
        ConflictException,
      );
    });

    it('should allow rejoining with same role and friendly name', async () => {
      const createDeviceDto = {
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        role: DeviceRole.DARER,
        friendlyName: 'Test Darer', // Same name as existing device
      };

      const mockSession = { id: '123e4567-e89b-12d3-a456-426614174000' };
      const existingDevice = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        role: DeviceRole.DARER,
        friendlyName: 'Test Darer', // Same name - should allow rejoin
      };

      mockSessionRepository.findOne.mockResolvedValue(mockSession);
      mockDeviceRepository.findOne.mockResolvedValue(existingDevice);

      const result = await service.createDevice(createDeviceDto);

      // Should return the existing device (rejoin)
      expect(result).toEqual({
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        deviceId: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DARER,
      });
      // Should not create a new device
      expect(mockDeviceRepository.create).not.toHaveBeenCalled();
      expect(mockDeviceRepository.save).not.toHaveBeenCalled();
    });

    it('should throw ConflictException if role is taken by different friendly name', async () => {
      const createDeviceDto = {
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        role: DeviceRole.DARER,
        friendlyName: 'Different Darer', // Different name
      };

      const mockSession = { id: '123e4567-e89b-12d3-a456-426614174000' };
      const existingDevice = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        role: DeviceRole.DARER,
        friendlyName: 'Original Darer', // Different name - should conflict
      };

      mockSessionRepository.findOne.mockResolvedValue(mockSession);
      mockDeviceRepository.findOne.mockResolvedValue(existingDevice);

      await expect(service.createDevice(createDeviceDto)).rejects.toThrow(
        ConflictException,
      );
    });
  });
});
