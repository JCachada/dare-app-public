// ABOUTME: Unit tests for DaresService business logic
// ABOUTME: Tests CRUD operations, state transitions, and role-based permissions
import { Test, TestingModule } from '@nestjs/testing';
import { getRepositoryToken } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import {
  NotFoundException,
  BadRequestException,
  ForbiddenException,
} from '@nestjs/common';
import { DaresService } from '../../../src/dares/dares.service';
import { Dare, DareState } from '../../../src/entities/dare.entity';
import { Device, DeviceRole } from '../../../src/entities/device.entity';
import { NotificationsService } from '../../../src/notifications/notifications.service';

describe('DaresService', () => {
  let service: DaresService;
  let daresRepository: Repository<Dare>;
  let devicesRepository: Repository<Device>;

  const mockDaresRepository = {
    create: jest.fn(),
    save: jest.fn(),
    find: jest.fn(),
    findOne: jest.fn(),
    count: jest.fn(),
    remove: jest.fn(),
  };

  const mockDevicesRepository = {
    findOne: jest.fn(),
  };

  const mockNotificationsService = {
    createNotificationForCrossRoleAction: jest.fn(),
  };

  beforeEach(async () => {
    const module: TestingModule = await Test.createTestingModule({
      providers: [
        DaresService,
        {
          provide: getRepositoryToken(Dare),
          useValue: mockDaresRepository,
        },
        {
          provide: getRepositoryToken(Device),
          useValue: mockDevicesRepository,
        },
        {
          provide: NotificationsService,
          useValue: mockNotificationsService,
        },
      ],
    }).compile();

    service = module.get<DaresService>(DaresService);
    daresRepository = module.get<Repository<Dare>>(getRepositoryToken(Dare));
    devicesRepository = module.get<Repository<Device>>(
      getRepositoryToken(Device),
    );
  });

  beforeEach(() => {
    jest.resetAllMocks();
  });

  afterEach(() => {
    jest.clearAllMocks();
  });

  describe('create', () => {
    const createDareDto = {
      sessionId: 'session-1',
      title: 'Test Dare',
      conditions: 'Do something',
      points: 10,
    };

    it('should create dare with ACTIVE state for DARER role', async () => {
      const device = { id: 'device-1', role: DeviceRole.DARER };
      const savedDare = {
        ...createDareDto,
        id: 'dare-1',
        state: DareState.ACTIVE,
        proposerDeviceId: undefined,
        createdAt: new Date(),
        updatedAt: new Date(),
      };

      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.count
        .mockResolvedValueOnce(0)
        .mockResolvedValueOnce(0);
      mockDaresRepository.create.mockReturnValue(savedDare);
      mockDaresRepository.save.mockResolvedValue(savedDare);

      const result = await service.create(createDareDto, 'device-1');

      expect(result.state).toBe(DareState.ACTIVE);
      expect(mockDaresRepository.create).toHaveBeenCalledWith({
        ...createDareDto,
        state: DareState.ACTIVE,
        proposerDeviceId: undefined,
      });
    });

    it('should create dare with PROPOSED state for DOER role', async () => {
      const device = { id: 'device-1', role: DeviceRole.DOER };
      const savedDare = {
        ...createDareDto,
        id: 'dare-2',
        state: DareState.PROPOSED,
        proposerDeviceId: 'device-1',
        createdAt: new Date(),
        updatedAt: new Date(),
      };

      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.count
        .mockResolvedValueOnce(0)
        .mockResolvedValueOnce(0);
      mockDaresRepository.create.mockReturnValue(savedDare);
      mockDaresRepository.save.mockResolvedValue(savedDare);

      const result = await service.create(createDareDto, 'device-1');

      expect(result.state).toBe(DareState.PROPOSED);
      expect(mockDaresRepository.create).toHaveBeenCalledWith({
        ...createDareDto,
        state: DareState.PROPOSED,
        proposerDeviceId: 'device-1',
      });
      expect(
        mockNotificationsService.createNotificationForCrossRoleAction,
      ).toHaveBeenCalledWith(
        savedDare.sessionId,
        'device-1',
        'dare.proposed',
        `New dare proposed: ${savedDare.title}`,
      );
    });

    it('should throw NotFoundException when device not found', async () => {
      mockDevicesRepository.findOne.mockResolvedValue(null);

      await expect(
        service.create(createDareDto, 'invalid-device'),
      ).rejects.toThrow(NotFoundException);
    });

    it('should throw BadRequestException when active dares limit exceeded', async () => {
      const device = { id: 'device-1', role: DeviceRole.DARER };

      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.count
        .mockResolvedValueOnce(20)
        .mockResolvedValueOnce(0);

      await expect(service.create(createDareDto, 'device-1')).rejects.toThrow(
        BadRequestException,
      );
    });

    it('should throw BadRequestException when proposed dares limit exceeded', async () => {
      const device = { id: 'device-1', role: DeviceRole.DOER };

      mockDevicesRepository.findOne.mockResolvedValue(device);
      // Mock sequence: activeDares count returns 0, proposedDares count returns 5
      mockDaresRepository.count
        .mockResolvedValueOnce(0) // activeDares count
        .mockResolvedValueOnce(5); // proposedDares count (>= 5 triggers exception)

      await expect(service.create(createDareDto, 'device-1')).rejects.toThrow(
        new BadRequestException('Maximum 5 proposed dares allowed'),
      );
    });
  });

  describe('update', () => {
    const mockDare = {
      id: 'dare-1',
      sessionId: 'session-1',
      title: 'Test Dare',
      state: DareState.PROPOSED,
      proposerDeviceId: 'device-1',
    };

    it('should allow DOER to complete their own active dare', async () => {
      const activeDare = { ...mockDare, state: DareState.ACTIVE };
      const device = { id: 'device-1', role: DeviceRole.DOER };
      const updateDto = { state: DareState.COMPLETED };

      mockDaresRepository.findOne.mockResolvedValue(activeDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.save.mockResolvedValue({
        ...activeDare,
        ...updateDto,
      });

      const result = await service.update('dare-1', updateDto, 'device-1');

      expect(result.state).toBe(DareState.COMPLETED);
    });

    it('should allow DARER to approve proposed dare', async () => {
      const device = { id: 'device-2', role: DeviceRole.DARER };
      const updateDto = { state: DareState.ACTIVE };

      mockDaresRepository.findOne.mockResolvedValue(mockDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.save.mockResolvedValue({ ...mockDare, ...updateDto });

      const result = await service.update('dare-1', updateDto, 'device-2');

      expect(result.state).toBe(DareState.ACTIVE);
      expect(
        mockNotificationsService.createNotificationForCrossRoleAction,
      ).toHaveBeenCalledWith(
        mockDare.sessionId,
        'device-2',
        'dare.approved',
        `Dare approved: ${mockDare.title}`,
      );
    });

    it('should throw ForbiddenException when DOER tries to approve dare', async () => {
      const device = { id: 'device-1', role: DeviceRole.DOER };
      const updateDto = { state: DareState.ACTIVE };
      const proposedDare = { ...mockDare, state: DareState.PROPOSED };

      mockDaresRepository.findOne.mockResolvedValue(proposedDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);

      await expect(
        service.update('dare-1', updateDto, 'device-1'),
      ).rejects.toThrow(ForbiddenException);
    });

    it('should throw BadRequestException for invalid state transition', async () => {
      const completedDare = { ...mockDare, state: DareState.COMPLETED };
      const device = { id: 'device-1', role: DeviceRole.DARER };
      const updateDto = { state: DareState.PROPOSED };

      mockDaresRepository.findOne.mockResolvedValue(completedDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);

      await expect(
        service.update('dare-1', updateDto, 'device-1'),
      ).rejects.toThrow(BadRequestException);
    });
  });

  describe('remove', () => {
    it('should allow DARER to delete any dare', async () => {
      const mockDare = { id: 'dare-1', state: DareState.ACTIVE };
      const device = { id: 'device-1', role: DeviceRole.DARER };

      mockDaresRepository.findOne.mockResolvedValue(mockDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.remove.mockResolvedValue(undefined);

      await service.remove('dare-1', 'device-1');

      expect(mockDaresRepository.remove).toHaveBeenCalledWith(mockDare);
    });

    it('should allow DOER to delete their own proposed dare', async () => {
      const mockDare = {
        id: 'dare-1',
        state: DareState.PROPOSED,
        proposerDeviceId: 'device-1',
      };
      const device = { id: 'device-1', role: DeviceRole.DOER };

      mockDaresRepository.findOne.mockResolvedValue(mockDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.remove.mockResolvedValue(undefined);

      await service.remove('dare-1', 'device-1');

      expect(mockDaresRepository.remove).toHaveBeenCalledWith(mockDare);
    });

    it('should throw ForbiddenException when DOER tries to delete active dare', async () => {
      const mockDare = { id: 'dare-1', state: DareState.ACTIVE };
      const device = { id: 'device-1', role: DeviceRole.DOER };

      mockDaresRepository.findOne.mockResolvedValue(mockDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);

      await expect(service.remove('dare-1', 'device-1')).rejects.toThrow(
        ForbiddenException,
      );
    });
  });

  describe('findBySession', () => {
    it('should return dares filtered by session and state', async () => {
      const mockDares = [
        { id: 'dare-1', sessionId: 'session-1', state: DareState.ACTIVE },
      ];

      mockDaresRepository.find.mockResolvedValue(mockDares);

      const result = await service.findBySession('session-1', DareState.ACTIVE);

      expect(result).toEqual(mockDares);
      expect(mockDaresRepository.find).toHaveBeenCalledWith({
        where: { sessionId: 'session-1', state: DareState.ACTIVE },
        order: { createdAt: 'DESC' },
      });
    });
  });

  describe('findOne', () => {
    it('should return dare when found', async () => {
      const mockDare = { id: 'dare-1' };
      mockDaresRepository.findOne.mockResolvedValue(mockDare);

      const result = await service.findOne('dare-1');

      expect(result).toEqual(mockDare);
    });

    it('should throw NotFoundException when dare not found', async () => {
      mockDaresRepository.findOne.mockResolvedValue(null);

      await expect(service.findOne('invalid-id')).rejects.toThrow(
        NotFoundException,
      );
    });
  });
});
