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

      const mockSession = { id: 'session-1', createdByDeviceId: 'temp' };
      const mockDevice = {
        id: 'device-1',
        sessionId: 'session-1',
        role: DeviceRole.DARER,
        friendlyName: 'Test Darer',
      };

      mockSessionRepository.create.mockReturnValue(mockSession);
      mockSessionRepository.save
        .mockResolvedValueOnce(mockSession)
        .mockResolvedValueOnce({
          ...mockSession,
          createdByDeviceId: 'device-1',
        });
      mockDeviceRepository.create.mockReturnValue(mockDevice);
      mockDeviceRepository.save.mockResolvedValue(mockDevice);

      const result = await service.createSession(createSessionDto);

      expect(result).toEqual({
        sessionId: 'session-1',
        deviceId: 'device-1',
        role: DeviceRole.DARER,
      });
      expect(mockSessionRepository.create).toHaveBeenCalledWith({
        createdByDeviceId: 'temp',
      });
      expect(mockDeviceRepository.create).toHaveBeenCalledWith({
        sessionId: 'session-1',
        role: DeviceRole.DARER,
        friendlyName: 'Test Darer',
      });
    });
  });

  describe('createDevice', () => {
    it('should create a device successfully', async () => {
      const createDeviceDto = {
        sessionId: 'session-1',
        role: DeviceRole.DOER,
        friendlyName: 'Test Doer',
      };

      const mockSession = { id: 'session-1' };
      const mockDevice = {
        id: 'device-2',
        sessionId: 'session-1',
        role: DeviceRole.DOER,
        friendlyName: 'Test Doer',
      };

      mockSessionRepository.findOne.mockResolvedValue(mockSession);
      mockDeviceRepository.findOne.mockResolvedValue(null);
      mockDeviceRepository.create.mockReturnValue(mockDevice);
      mockDeviceRepository.save.mockResolvedValue(mockDevice);

      const result = await service.createDevice(createDeviceDto);

      expect(result).toEqual({
        sessionId: 'session-1',
        deviceId: 'device-2',
        role: DeviceRole.DOER,
      });
    });

    it('should throw NotFoundException if session does not exist', async () => {
      const createDeviceDto = {
        sessionId: 'nonexistent-session',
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
        sessionId: 'session-1',
        role: DeviceRole.DARER,
        friendlyName: 'Another Darer',
      };

      const mockSession = { id: 'session-1' };
      const existingDevice = {
        id: 'device-1',
        sessionId: 'session-1',
        role: DeviceRole.DARER,
      };

      mockSessionRepository.findOne.mockResolvedValue(mockSession);
      mockDeviceRepository.findOne.mockResolvedValue(existingDevice);

      await expect(service.createDevice(createDeviceDto)).rejects.toThrow(
        ConflictException,
      );
    });
  });
});
