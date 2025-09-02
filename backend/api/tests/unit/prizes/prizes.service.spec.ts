// ABOUTME: Unit tests for PrizesService business logic
// ABOUTME: Tests CRUD operations, state transitions, and role-based permissions
import { Test, TestingModule } from '@nestjs/testing';
import { getRepositoryToken } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import {
  NotFoundException,
  BadRequestException,
  ForbiddenException,
} from '@nestjs/common';
import { PrizesService } from '../../../src/prizes/prizes.service';
import { Prize, PrizeState } from '../../../src/entities/prize.entity';
import { Device, DeviceRole } from '../../../src/entities/device.entity';
import { NotificationsService } from '../../../src/notifications/notifications.service';

describe('PrizesService', () => {
  let service: PrizesService;
  let prizesRepository: Repository<Prize>;
  let devicesRepository: Repository<Device>;

  const mockPrizesRepository = {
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
    createNotificationForCrossRoleAction: jest.fn().mockResolvedValue(undefined),
  };

  beforeEach(async () => {
    const module: TestingModule = await Test.createTestingModule({
      providers: [
        PrizesService,
        {
          provide: getRepositoryToken(Prize),
          useValue: mockPrizesRepository,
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

    service = module.get<PrizesService>(PrizesService);
    prizesRepository = module.get<Repository<Prize>>(getRepositoryToken(Prize));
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
    const createPrizeDto = {
      sessionId: '123e4567-e89b-12d3-a456-426614174000',
      name: 'Test Prize',
      description: 'Test prize description',
      cost: 50,
      comments: 'A reward',
    };

    it('should create prize with AVAILABLE state for DARER role', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DARER,
      };
      const savedPrize = {
        ...createPrizeDto,
        id: '123e4567-e89b-12d3-a456-426614174020',
        state: PrizeState.AVAILABLE,
        proposerDeviceId: undefined,
        createdAt: new Date(),
        updatedAt: new Date(),
      };

      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockPrizesRepository.count
        .mockResolvedValueOnce(0)
        .mockResolvedValueOnce(0);
      mockPrizesRepository.create.mockReturnValue(savedPrize);
      mockPrizesRepository.save.mockResolvedValue(savedPrize);

      const result = await service.create(
        createPrizeDto,
        '123e4567-e89b-12d3-a456-426614174001',
      );

      expect(result.state).toBe(PrizeState.AVAILABLE);
      expect(mockPrizesRepository.create).toHaveBeenCalledWith({
        ...createPrizeDto,
        state: PrizeState.AVAILABLE,
        proposerDeviceId: undefined,
      });
      expect(
        mockNotificationsService.createNotificationForCrossRoleAction,
      ).toHaveBeenCalledWith(
        savedPrize.sessionId,
        '123e4567-e89b-12d3-a456-426614174001',
        'prize.created',
        `New prize available: ${savedPrize.name}`,
      );
    });

    it('should create prize with PROPOSED state for DOER role', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };
      const savedPrize = {
        ...createPrizeDto,
        id: '123e4567-e89b-12d3-a456-426614174021',
        state: PrizeState.PROPOSED,
        proposerDeviceId: '123e4567-e89b-12d3-a456-426614174001',
        createdAt: new Date(),
        updatedAt: new Date(),
      };

      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockPrizesRepository.count
        .mockResolvedValueOnce(0)
        .mockResolvedValueOnce(0);
      mockPrizesRepository.create.mockReturnValue(savedPrize);
      mockPrizesRepository.save.mockResolvedValue(savedPrize);

      const result = await service.create(
        createPrizeDto,
        '123e4567-e89b-12d3-a456-426614174001',
      );

      expect(result.state).toBe(PrizeState.PROPOSED);
      expect(mockPrizesRepository.create).toHaveBeenCalledWith({
        ...createPrizeDto,
        state: PrizeState.PROPOSED,
        proposerDeviceId: '123e4567-e89b-12d3-a456-426614174001',
      });
      expect(
        mockNotificationsService.createNotificationForCrossRoleAction,
      ).toHaveBeenCalledWith(
        savedPrize.sessionId,
        '123e4567-e89b-12d3-a456-426614174001',
        'prize.proposed',
        `New prize proposed: ${savedPrize.name}`,
      );
    });

    it('should throw NotFoundException when device not found', async () => {
      mockDevicesRepository.findOne.mockResolvedValue(null);

      await expect(
        service.create(createPrizeDto, '123e4567-e89b-12d3-a456-426614174999'),
      ).rejects.toThrow(NotFoundException);
    });

    it('should throw BadRequestException when available prizes limit exceeded', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DARER,
      };

      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockPrizesRepository.count
        .mockResolvedValueOnce(20)
        .mockResolvedValueOnce(0);

      await expect(
        service.create(createPrizeDto, '123e4567-e89b-12d3-a456-426614174001'),
      ).rejects.toThrow(BadRequestException);
    });

    it('should throw BadRequestException when proposed prizes limit exceeded', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };

      mockDevicesRepository.findOne.mockResolvedValue(device);
      // Mock sequence: availablePrizes count returns 0, proposedPrizes count returns 5
      mockPrizesRepository.count
        .mockResolvedValueOnce(0) // availablePrizes count
        .mockResolvedValueOnce(5); // proposedPrizes count (>= 5 triggers exception)

      await expect(
        service.create(createPrizeDto, '123e4567-e89b-12d3-a456-426614174001'),
      ).rejects.toThrow(
        new BadRequestException('Maximum 5 proposed prizes allowed'),
      );
    });
  });

  describe('update', () => {
    const mockPrize = {
      id: '123e4567-e89b-12d3-a456-426614174020',
      sessionId: '123e4567-e89b-12d3-a456-426614174000',
      name: 'Test Prize',
      state: PrizeState.PROPOSED,
      proposerDeviceId: '123e4567-e89b-12d3-a456-426614174001',
    };

    it('should allow DOER to redeem available prize', async () => {
      const availablePrize = { ...mockPrize, state: PrizeState.AVAILABLE };
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };
      const updateDto = { state: PrizeState.REDEEMED };

      mockPrizesRepository.findOne.mockResolvedValue(availablePrize);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockPrizesRepository.save.mockResolvedValue({
        ...availablePrize,
        ...updateDto,
      });

      const result = await service.update(
        '123e4567-e89b-12d3-a456-426614174020',
        updateDto,
        '123e4567-e89b-12d3-a456-426614174001',
      );

      expect(result.state).toBe(PrizeState.REDEEMED);
      expect(
        mockNotificationsService.createNotificationForCrossRoleAction,
      ).toHaveBeenCalledWith(
        availablePrize.sessionId,
        '123e4567-e89b-12d3-a456-426614174001',
        'prize.redeemed',
        `Prize redeemed: ${availablePrize.name}`,
      );
    });

    it('should allow DARER to approve proposed prize', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174002',
        role: DeviceRole.DARER,
      };
      const updateDto = { state: PrizeState.AVAILABLE };

      mockPrizesRepository.findOne.mockResolvedValue(mockPrize);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockPrizesRepository.save.mockResolvedValue({
        ...mockPrize,
        ...updateDto,
      });

      const result = await service.update(
        '123e4567-e89b-12d3-a456-426614174020',
        updateDto,
        '123e4567-e89b-12d3-a456-426614174002',
      );

      expect(result.state).toBe(PrizeState.AVAILABLE);
      expect(
        mockNotificationsService.createNotificationForCrossRoleAction,
      ).toHaveBeenCalledWith(
        mockPrize.sessionId,
        '123e4567-e89b-12d3-a456-426614174002',
        'prize.approved',
        `Prize approved: ${mockPrize.name}`,
      );
    });

    it('should throw ForbiddenException when DOER tries to approve prize', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };
      const updateDto = { state: PrizeState.AVAILABLE };
      const proposedPrize = { ...mockPrize, state: PrizeState.PROPOSED };

      mockPrizesRepository.findOne.mockResolvedValue(proposedPrize);
      mockDevicesRepository.findOne.mockResolvedValue(device);

      await expect(
        service.update(
          '123e4567-e89b-12d3-a456-426614174020',
          updateDto,
          '123e4567-e89b-12d3-a456-426614174001',
        ),
      ).rejects.toThrow(ForbiddenException);
    });

    it('should allow DARER to reject proposed prize and send notification', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174002',
        role: DeviceRole.DARER,
      };
      const updateDto = { state: PrizeState.REJECTED };

      mockPrizesRepository.findOne.mockResolvedValue(mockPrize);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockPrizesRepository.save.mockResolvedValue({
        ...mockPrize,
        ...updateDto,
      });

      const result = await service.update(
        '123e4567-e89b-12d3-a456-426614174020',
        updateDto,
        '123e4567-e89b-12d3-a456-426614174002',
      );

      expect(result.state).toBe(PrizeState.REJECTED);
      expect(
        mockNotificationsService.createNotificationForCrossRoleAction,
      ).toHaveBeenCalledWith(
        mockPrize.sessionId,
        '123e4567-e89b-12d3-a456-426614174002',
        'prize.rejected',
        `Prize rejected: ${mockPrize.name}`,
      );
    });

    it('should throw BadRequestException for invalid state transition', async () => {
      const redeemedPrize = { ...mockPrize, state: PrizeState.REDEEMED };
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DARER,
      };
      const updateDto = { state: PrizeState.PROPOSED };

      mockPrizesRepository.findOne.mockResolvedValue(redeemedPrize);
      mockDevicesRepository.findOne.mockResolvedValue(device);

      await expect(
        service.update(
          '123e4567-e89b-12d3-a456-426614174020',
          updateDto,
          '123e4567-e89b-12d3-a456-426614174001',
        ),
      ).rejects.toThrow(BadRequestException);
    });
  });

  describe('remove', () => {
    it('should allow DARER to delete any prize', async () => {
      const mockPrize = {
        id: '123e4567-e89b-12d3-a456-426614174020',
        state: PrizeState.AVAILABLE,
      };
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DARER,
      };

      mockPrizesRepository.findOne.mockResolvedValue(mockPrize);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockPrizesRepository.remove.mockResolvedValue(undefined);

      await service.remove(
        '123e4567-e89b-12d3-a456-426614174020',
        '123e4567-e89b-12d3-a456-426614174001',
      );

      expect(mockPrizesRepository.remove).toHaveBeenCalledWith(mockPrize);
    });

    it('should allow DOER to delete their own proposed prize', async () => {
      const mockPrize = {
        id: '123e4567-e89b-12d3-a456-426614174020',
        state: PrizeState.PROPOSED,
        proposerDeviceId: '123e4567-e89b-12d3-a456-426614174001',
      };
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };

      mockPrizesRepository.findOne.mockResolvedValue(mockPrize);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockPrizesRepository.remove.mockResolvedValue(undefined);

      await service.remove(
        '123e4567-e89b-12d3-a456-426614174020',
        '123e4567-e89b-12d3-a456-426614174001',
      );

      expect(mockPrizesRepository.remove).toHaveBeenCalledWith(mockPrize);
    });

    it('should throw ForbiddenException when DOER tries to delete available prize', async () => {
      const mockPrize = {
        id: '123e4567-e89b-12d3-a456-426614174020',
        state: PrizeState.AVAILABLE,
      };
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };

      mockPrizesRepository.findOne.mockResolvedValue(mockPrize);
      mockDevicesRepository.findOne.mockResolvedValue(device);

      await expect(
        service.remove(
          '123e4567-e89b-12d3-a456-426614174020',
          '123e4567-e89b-12d3-a456-426614174001',
        ),
      ).rejects.toThrow(ForbiddenException);
    });
  });

  describe('findBySession', () => {
    it('should return prizes filtered by session and state', async () => {
      const mockPrizes = [
        {
          id: '123e4567-e89b-12d3-a456-426614174020',
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
          state: PrizeState.AVAILABLE,
        },
      ];

      mockPrizesRepository.find.mockResolvedValue(mockPrizes);

      const result = await service.findBySession(
        '123e4567-e89b-12d3-a456-426614174000',
        PrizeState.AVAILABLE,
      );

      expect(result).toEqual(mockPrizes);
      expect(mockPrizesRepository.find).toHaveBeenCalledWith({
        where: {
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
          state: PrizeState.AVAILABLE,
        },
        order: { createdAt: 'DESC' },
      });
    });
  });

  describe('findOne', () => {
    it('should return prize when found', async () => {
      const mockPrize = { id: '123e4567-e89b-12d3-a456-426614174020' };
      mockPrizesRepository.findOne.mockResolvedValue(mockPrize);

      const result = await service.findOne(
        '123e4567-e89b-12d3-a456-426614174020',
      );

      expect(result).toEqual(mockPrize);
    });

    it('should throw NotFoundException when prize not found', async () => {
      mockPrizesRepository.findOne.mockResolvedValue(null);

      await expect(
        service.findOne('123e4567-e89b-12d3-a456-426614174999'),
      ).rejects.toThrow(NotFoundException);
    });
  });
});
