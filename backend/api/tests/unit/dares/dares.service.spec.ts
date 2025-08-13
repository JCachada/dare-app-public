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
import {
  DareAttempt,
  DareAttemptState,
} from '../../../src/entities/dare-attempt.entity';
import { Device, DeviceRole } from '../../../src/entities/device.entity';
import { NotificationsService } from '../../../src/notifications/notifications.service';
import { PointsService } from '../../../src/points/points.service';

describe('DaresService', () => {
  let service: DaresService;
  let daresRepository: Repository<Dare>;
  let dareAttemptsRepository: Repository<DareAttempt>;
  let devicesRepository: Repository<Device>;

  const mockDaresRepository = {
    create: jest.fn(),
    save: jest.fn(),
    find: jest.fn(),
    findOne: jest.fn(),
    count: jest.fn(),
    remove: jest.fn(),
  };

  const mockDareAttemptsRepository = {
    create: jest.fn(),
    save: jest.fn(),
    find: jest.fn(),
    findOne: jest.fn(),
  };

  const mockDevicesRepository = {
    findOne: jest.fn(),
  };

  const mockNotificationsService = {
    createNotificationForCrossRoleAction: jest.fn(),
  };

  const mockPointsService = {
    awardPointsForAttempt: jest.fn(),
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
          provide: getRepositoryToken(DareAttempt),
          useValue: mockDareAttemptsRepository,
        },
        {
          provide: getRepositoryToken(Device),
          useValue: mockDevicesRepository,
        },
        {
          provide: NotificationsService,
          useValue: mockNotificationsService,
        },
        {
          provide: PointsService,
          useValue: mockPointsService,
        },
      ],
    }).compile();

    service = module.get<DaresService>(DaresService);
    daresRepository = module.get<Repository<Dare>>(getRepositoryToken(Dare));
    dareAttemptsRepository = module.get<Repository<DareAttempt>>(
      getRepositoryToken(DareAttempt),
    );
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
      sessionId: '123e4567-e89b-12d3-a456-426614174000',
      title: 'Test Dare',
      conditions: 'Do something',
      points: 10,
    };

    it('should create dare with ACTIVE state for DARER role', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DARER,
      };
      const savedDare = {
        ...createDareDto,
        id: '123e4567-e89b-12d3-a456-426614174010',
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

      const result = await service.create(
        createDareDto,
        '123e4567-e89b-12d3-a456-426614174001',
      );

      expect(result.state).toBe(DareState.ACTIVE);
      expect(mockDaresRepository.create).toHaveBeenCalledWith({
        ...createDareDto,
        state: DareState.ACTIVE,
        proposerDeviceId: undefined,
      });
    });

    it('should create dare with PROPOSED state for DOER role', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };
      const savedDare = {
        ...createDareDto,
        id: '123e4567-e89b-12d3-a456-426614174011',
        state: DareState.PROPOSED,
        proposerDeviceId: '123e4567-e89b-12d3-a456-426614174001',
        createdAt: new Date(),
        updatedAt: new Date(),
      };

      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.count
        .mockResolvedValueOnce(0)
        .mockResolvedValueOnce(0);
      mockDaresRepository.create.mockReturnValue(savedDare);
      mockDaresRepository.save.mockResolvedValue(savedDare);

      const result = await service.create(
        createDareDto,
        '123e4567-e89b-12d3-a456-426614174001',
      );

      expect(result.state).toBe(DareState.PROPOSED);
      expect(mockDaresRepository.create).toHaveBeenCalledWith({
        ...createDareDto,
        state: DareState.PROPOSED,
        proposerDeviceId: '123e4567-e89b-12d3-a456-426614174001',
      });
      expect(
        mockNotificationsService.createNotificationForCrossRoleAction,
      ).toHaveBeenCalledWith(
        savedDare.sessionId,
        '123e4567-e89b-12d3-a456-426614174001',
        'dare.proposed',
        `New dare proposed: ${savedDare.title}`,
      );
    });

    it('should throw NotFoundException when device not found', async () => {
      mockDevicesRepository.findOne.mockResolvedValue(null);

      await expect(
        service.create(createDareDto, '123e4567-e89b-12d3-a456-426614174999'),
      ).rejects.toThrow(NotFoundException);
    });

    it('should throw BadRequestException when active dares limit exceeded', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DARER,
      };

      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.count
        .mockResolvedValueOnce(20)
        .mockResolvedValueOnce(0);

      await expect(
        service.create(createDareDto, '123e4567-e89b-12d3-a456-426614174001'),
      ).rejects.toThrow(BadRequestException);
    });

    it('should throw BadRequestException when proposed dares limit exceeded', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };

      mockDevicesRepository.findOne.mockResolvedValue(device);
      // Mock sequence: activeDares count returns 0, proposedDares count returns 5
      mockDaresRepository.count
        .mockResolvedValueOnce(0) // activeDares count
        .mockResolvedValueOnce(5); // proposedDares count (>= 5 triggers exception)

      await expect(
        service.create(createDareDto, '123e4567-e89b-12d3-a456-426614174001'),
      ).rejects.toThrow(
        new BadRequestException('Maximum 5 proposed dares allowed'),
      );
    });
  });

  describe('update', () => {
    const mockDare = {
      id: '123e4567-e89b-12d3-a456-426614174010',
      sessionId: '123e4567-e89b-12d3-a456-426614174000',
      title: 'Test Dare',
      state: DareState.PROPOSED,
      proposerDeviceId: '123e4567-e89b-12d3-a456-426614174001',
    };

    it('should allow DOER to submit active dare for review', async () => {
      const activeDare = { ...mockDare, state: DareState.ACTIVE };
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };
      const updateDto = { state: DareState.IN_REVIEW };

      mockDaresRepository.findOne.mockResolvedValue(activeDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.save.mockResolvedValue({
        ...activeDare,
        ...updateDto,
      });

      const result = await service.update(
        '123e4567-e89b-12d3-a456-426614174010',
        updateDto,
        '123e4567-e89b-12d3-a456-426614174001',
      );

      expect(result.state).toBe(DareState.IN_REVIEW);
    });

    it('should allow DARER to approve proposed dare', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174002',
        role: DeviceRole.DARER,
      };
      const updateDto = { state: DareState.ACTIVE };

      mockDaresRepository.findOne.mockResolvedValue(mockDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.save.mockResolvedValue({ ...mockDare, ...updateDto });

      const result = await service.update(
        '123e4567-e89b-12d3-a456-426614174010',
        updateDto,
        '123e4567-e89b-12d3-a456-426614174002',
      );

      expect(result.state).toBe(DareState.ACTIVE);
      expect(
        mockNotificationsService.createNotificationForCrossRoleAction,
      ).toHaveBeenCalledWith(
        mockDare.sessionId,
        '123e4567-e89b-12d3-a456-426614174002',
        'dare.approved',
        `Dare approved: ${mockDare.title}`,
      );
    });

    it('should allow DARER to approve IN_REVIEW dare', async () => {
      const inReviewDare = { ...mockDare, state: DareState.IN_REVIEW };
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174002',
        role: DeviceRole.DARER,
      };
      const updateDto = { state: DareState.COMPLETED };

      mockDaresRepository.findOne.mockResolvedValue(inReviewDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.save.mockResolvedValue({
        ...inReviewDare,
        ...updateDto,
      });

      const result = await service.update(
        '123e4567-e89b-12d3-a456-426614174010',
        updateDto,
        '123e4567-e89b-12d3-a456-426614174002',
      );

      expect(result.state).toBe(DareState.COMPLETED);
      expect(
        mockNotificationsService.createNotificationForCrossRoleAction,
      ).toHaveBeenCalledWith(
        inReviewDare.sessionId,
        '123e4567-e89b-12d3-a456-426614174002',
        'dare.completed',
        `Dare completed: ${inReviewDare.title}`,
      );
    });

    it('should throw ForbiddenException when DOER tries to approve dare', async () => {
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };
      const updateDto = { state: DareState.ACTIVE };
      const proposedDare = { ...mockDare, state: DareState.PROPOSED };

      mockDaresRepository.findOne.mockResolvedValue(proposedDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);

      await expect(
        service.update(
          '123e4567-e89b-12d3-a456-426614174010',
          updateDto,
          '123e4567-e89b-12d3-a456-426614174001',
        ),
      ).rejects.toThrow(ForbiddenException);
    });

    it('should throw BadRequestException for invalid state transition', async () => {
      const completedDare = { ...mockDare, state: DareState.COMPLETED };
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DARER,
      };
      const updateDto = { state: DareState.PROPOSED };

      mockDaresRepository.findOne.mockResolvedValue(completedDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);

      await expect(
        service.update(
          '123e4567-e89b-12d3-a456-426614174010',
          updateDto,
          '123e4567-e89b-12d3-a456-426614174001',
        ),
      ).rejects.toThrow(BadRequestException);
    });

    it('should throw BadRequestException when trying to directly complete repeatable dare', async () => {
      const repeatableDare = {
        ...mockDare,
        state: DareState.ACTIVE,
        isRepeatable: true,
      };
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };
      const updateDto = { state: DareState.COMPLETED };

      mockDaresRepository.findOne.mockResolvedValue(repeatableDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);

      await expect(
        service.update(
          '123e4567-e89b-12d3-a456-426614174010',
          updateDto,
          '123e4567-e89b-12d3-a456-426614174001',
        ),
      ).rejects.toThrow(
        new BadRequestException(
          'Repeatable dares cannot be marked as completed directly. Submit an attempt instead.',
        ),
      );
    });
  });

  describe('remove', () => {
    it('should allow DARER to delete any dare', async () => {
      const mockDare = {
        id: '123e4567-e89b-12d3-a456-426614174010',
        state: DareState.ACTIVE,
      };
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DARER,
      };

      mockDaresRepository.findOne.mockResolvedValue(mockDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.remove.mockResolvedValue(undefined);

      await service.remove(
        '123e4567-e89b-12d3-a456-426614174010',
        '123e4567-e89b-12d3-a456-426614174001',
      );

      expect(mockDaresRepository.remove).toHaveBeenCalledWith(mockDare);
    });

    it('should allow DOER to delete their own proposed dare', async () => {
      const mockDare = {
        id: '123e4567-e89b-12d3-a456-426614174010',
        state: DareState.PROPOSED,
        proposerDeviceId: '123e4567-e89b-12d3-a456-426614174001',
      };
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };

      mockDaresRepository.findOne.mockResolvedValue(mockDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);
      mockDaresRepository.remove.mockResolvedValue(undefined);

      await service.remove(
        '123e4567-e89b-12d3-a456-426614174010',
        '123e4567-e89b-12d3-a456-426614174001',
      );

      expect(mockDaresRepository.remove).toHaveBeenCalledWith(mockDare);
    });

    it('should throw ForbiddenException when DOER tries to delete active dare', async () => {
      const mockDare = {
        id: '123e4567-e89b-12d3-a456-426614174010',
        state: DareState.ACTIVE,
      };
      const device = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        role: DeviceRole.DOER,
      };

      mockDaresRepository.findOne.mockResolvedValue(mockDare);
      mockDevicesRepository.findOne.mockResolvedValue(device);

      await expect(
        service.remove(
          '123e4567-e89b-12d3-a456-426614174010',
          '123e4567-e89b-12d3-a456-426614174001',
        ),
      ).rejects.toThrow(ForbiddenException);
    });
  });

  describe('findBySession', () => {
    it('should return dares filtered by session and state', async () => {
      const mockDares = [
        {
          id: '123e4567-e89b-12d3-a456-426614174010',
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
          state: DareState.ACTIVE,
        },
      ];

      mockDaresRepository.find.mockResolvedValue(mockDares);

      const result = await service.findBySession(
        '123e4567-e89b-12d3-a456-426614174000',
        DareState.ACTIVE,
      );

      expect(result).toEqual(mockDares);
      expect(mockDaresRepository.find).toHaveBeenCalledWith({
        where: {
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
          state: DareState.ACTIVE,
        },
        order: { createdAt: 'DESC' },
      });
    });
  });

  describe('findOne', () => {
    it('should return dare when found', async () => {
      const mockDare = { id: '123e4567-e89b-12d3-a456-426614174010' };
      mockDaresRepository.findOne.mockResolvedValue(mockDare);

      const result = await service.findOne(
        '123e4567-e89b-12d3-a456-426614174010',
      );

      expect(result).toEqual(mockDare);
    });

    it('should throw NotFoundException when dare not found', async () => {
      mockDaresRepository.findOne.mockResolvedValue(null);

      await expect(
        service.findOne('123e4567-e89b-12d3-a456-426614174999'),
      ).rejects.toThrow(NotFoundException);
    });
  });

  describe('Repeatable Dare Functionality', () => {
    describe('createAttempt', () => {
      const mockRepeatableDare = {
        id: '123e4567-e89b-12d3-a456-426614174010',
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        title: 'Repeatable Test Dare',
        state: DareState.ACTIVE,
        isRepeatable: true,
      };

      const mockDevice = {
        id: '123e4567-e89b-12d3-a456-426614174001',
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        role: DeviceRole.DOER,
      };

      const createAttemptDto = {
        dareId: '123e4567-e89b-12d3-a456-426614174010',
        submissionNotes: 'I completed the challenge successfully',
      };

      it('should successfully create dare attempt for repeatable dare', async () => {
        const mockAttempt = {
          id: '123e4567-e89b-12d3-a456-426614174020',
          dareId: mockRepeatableDare.id,
          sessionId: mockRepeatableDare.sessionId,
          deviceId: mockDevice.id,
          submissionNotes: createAttemptDto.submissionNotes,
          state: DareAttemptState.PENDING,
          createdAt: new Date(),
          updatedAt: new Date(),
        };

        mockDevicesRepository.findOne.mockResolvedValue(mockDevice);
        mockDaresRepository.findOne.mockResolvedValue(mockRepeatableDare);
        mockDareAttemptsRepository.create.mockReturnValue(mockAttempt);
        mockDareAttemptsRepository.save.mockResolvedValue(mockAttempt);

        const result = await service.createAttempt(
          createAttemptDto,
          mockDevice.id,
        );

        expect(result).toEqual(mockAttempt);
        expect(mockDareAttemptsRepository.create).toHaveBeenCalledWith({
          dareId: mockRepeatableDare.id,
          sessionId: mockRepeatableDare.sessionId,
          deviceId: mockDevice.id,
          submissionNotes: createAttemptDto.submissionNotes,
          state: DareAttemptState.PENDING,
        });
        expect(
          mockNotificationsService.createNotificationForCrossRoleAction,
        ).toHaveBeenCalledWith(
          mockRepeatableDare.sessionId,
          mockDevice.id,
          'dare.attempt.submitted',
          `New attempt submitted for: ${mockRepeatableDare.title}`,
        );
      });

      it('should throw NotFoundException when device not found', async () => {
        mockDevicesRepository.findOne.mockResolvedValue(null);

        await expect(
          service.createAttempt(createAttemptDto, 'invalid-device-id'),
        ).rejects.toThrow(NotFoundException);
      });

      it('should throw ForbiddenException when device is not DOER', async () => {
        const darerDevice = { ...mockDevice, role: DeviceRole.DARER };
        mockDevicesRepository.findOne.mockResolvedValue(darerDevice);

        await expect(
          service.createAttempt(createAttemptDto, darerDevice.id),
        ).rejects.toThrow(
          new ForbiddenException('Only Dare Doers can submit attempts'),
        );
      });

      it('should throw BadRequestException when dare is not repeatable', async () => {
        const nonRepeatableDare = {
          ...mockRepeatableDare,
          isRepeatable: false,
        };
        mockDevicesRepository.findOne.mockResolvedValue(mockDevice);
        mockDaresRepository.findOne.mockResolvedValue(nonRepeatableDare);

        await expect(
          service.createAttempt(createAttemptDto, mockDevice.id),
        ).rejects.toThrow(
          new BadRequestException('This dare is not repeatable'),
        );
      });

      it('should throw BadRequestException when dare is not active', async () => {
        const inactiveDare = {
          ...mockRepeatableDare,
          state: DareState.PROPOSED,
        };
        mockDevicesRepository.findOne.mockResolvedValue(mockDevice);
        mockDaresRepository.findOne.mockResolvedValue(inactiveDare);

        await expect(
          service.createAttempt(createAttemptDto, mockDevice.id),
        ).rejects.toThrow(
          new BadRequestException('Can only submit attempts for active dares'),
        );
      });

      it('should throw ForbiddenException when device session differs from dare session', async () => {
        const differentSessionDevice = {
          ...mockDevice,
          sessionId: 'different-session-id',
        };
        mockDevicesRepository.findOne.mockResolvedValue(differentSessionDevice);
        mockDaresRepository.findOne.mockResolvedValue(mockRepeatableDare);

        await expect(
          service.createAttempt(createAttemptDto, differentSessionDevice.id),
        ).rejects.toThrow(
          new ForbiddenException(
            'Cannot submit attempt for dare from different session',
          ),
        );
      });
    });

    describe('reviewAttempt', () => {
      const mockAttempt = {
        id: '123e4567-e89b-12d3-a456-426614174020',
        dareId: '123e4567-e89b-12d3-a456-426614174010',
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        deviceId: '123e4567-e89b-12d3-a456-426614174001',
        state: DareAttemptState.PENDING,
        submissionNotes: 'I completed the challenge',
        reviewNotes: null,
        dare: {
          id: '123e4567-e89b-12d3-a456-426614174010',
          title: 'Repeatable Test Dare',
        },
      };

      const mockDarerDevice = {
        id: '123e4567-e89b-12d3-a456-426614174002',
        sessionId: '123e4567-e89b-12d3-a456-426614174000',
        role: DeviceRole.DARER,
      };

      it('should successfully approve dare attempt', async () => {
        const reviewDto: {
          state: DareAttemptState.APPROVED | DareAttemptState.REJECTED;
          reviewNotes: string;
        } = {
          state: DareAttemptState.APPROVED,
          reviewNotes: 'Great job!',
        };
        const updatedAttempt = { ...mockAttempt, ...reviewDto };

        mockDevicesRepository.findOne.mockResolvedValue(mockDarerDevice);
        mockDareAttemptsRepository.findOne.mockResolvedValue(mockAttempt);
        mockDareAttemptsRepository.save.mockResolvedValue(updatedAttempt);
        mockPointsService.awardPointsForAttempt.mockResolvedValue(undefined);

        const result = await service.reviewAttempt(
          mockAttempt.id,
          reviewDto,
          mockDarerDevice.id,
        );

        expect(result).toEqual(updatedAttempt);
        expect(mockPointsService.awardPointsForAttempt).toHaveBeenCalledWith(
          mockAttempt.id,
        );
        expect(
          mockNotificationsService.createNotificationForCrossRoleAction,
        ).toHaveBeenCalledWith(
          mockAttempt.sessionId,
          mockDarerDevice.id,
          'dare.attempt.approved',
          `Attempt approved for: ${mockAttempt.dare.title}`,
        );
      });

      it('should keep repeatable dare ACTIVE after attempt approval', async () => {
        const reviewDto: {
          state: DareAttemptState.APPROVED | DareAttemptState.REJECTED;
          reviewNotes: string;
        } = {
          state: DareAttemptState.APPROVED,
          reviewNotes: 'Great job!',
        };
        const repeatableDare = {
          id: '123e4567-e89b-12d3-a456-426614174010',
          state: DareState.ACTIVE,
          isRepeatable: true,
        };
        const attemptWithDare = {
          ...mockAttempt,
          state: DareAttemptState.PENDING, // Ensure it's in PENDING state
          dare: repeatableDare,
        };
        const updatedAttempt = { ...attemptWithDare, ...reviewDto };

        mockDevicesRepository.findOne.mockResolvedValue(mockDarerDevice);
        mockDareAttemptsRepository.findOne.mockResolvedValue(attemptWithDare);
        mockDareAttemptsRepository.save.mockResolvedValue(updatedAttempt);
        mockPointsService.awardPointsForAttempt.mockResolvedValue(undefined);

        await service.reviewAttempt(
          mockAttempt.id,
          reviewDto,
          mockDarerDevice.id,
        );

        // Verify the dare repository is NOT called to update the dare state
        // The dare should remain ACTIVE and unchanged
        expect(mockDaresRepository.save).not.toHaveBeenCalled();
        expect(mockPointsService.awardPointsForAttempt).toHaveBeenCalledWith(
          mockAttempt.id,
        );
      });

      it('should successfully reject dare attempt', async () => {
        const reviewDto: {
          state: DareAttemptState.APPROVED | DareAttemptState.REJECTED;
          reviewNotes: string;
        } = {
          state: DareAttemptState.REJECTED,
          reviewNotes: 'Try again with better form',
        };
        const freshMockAttempt = {
          ...mockAttempt,
          state: DareAttemptState.PENDING,
        };
        const updatedAttempt = { ...freshMockAttempt, ...reviewDto };

        mockDevicesRepository.findOne.mockResolvedValue(mockDarerDevice);
        mockDareAttemptsRepository.findOne.mockResolvedValue(freshMockAttempt);
        mockDareAttemptsRepository.save.mockResolvedValue(updatedAttempt);

        const result = await service.reviewAttempt(
          freshMockAttempt.id,
          reviewDto,
          mockDarerDevice.id,
        );

        expect(result).toEqual(updatedAttempt);
        expect(mockPointsService.awardPointsForAttempt).not.toHaveBeenCalled();
        expect(
          mockNotificationsService.createNotificationForCrossRoleAction,
        ).toHaveBeenCalledWith(
          freshMockAttempt.sessionId,
          mockDarerDevice.id,
          'dare.attempt.rejected',
          `Attempt rejected for: ${freshMockAttempt.dare.title}`,
        );
      });

      it('should throw NotFoundException when device not found', async () => {
        const reviewDto: {
          state: DareAttemptState.APPROVED | DareAttemptState.REJECTED;
        } = { state: DareAttemptState.APPROVED };
        mockDevicesRepository.findOne.mockResolvedValue(null);

        await expect(
          service.reviewAttempt(mockAttempt.id, reviewDto, 'invalid-device-id'),
        ).rejects.toThrow(NotFoundException);
      });

      it('should throw ForbiddenException when device is not DARER', async () => {
        const doerDevice = { ...mockDarerDevice, role: DeviceRole.DOER };
        const reviewDto: {
          state: DareAttemptState.APPROVED | DareAttemptState.REJECTED;
        } = { state: DareAttemptState.APPROVED };
        mockDevicesRepository.findOne.mockResolvedValue(doerDevice);

        await expect(
          service.reviewAttempt(mockAttempt.id, reviewDto, doerDevice.id),
        ).rejects.toThrow(
          new ForbiddenException('Only Darers can review attempts'),
        );
      });

      it('should throw NotFoundException when attempt not found', async () => {
        const reviewDto: {
          state: DareAttemptState.APPROVED | DareAttemptState.REJECTED;
        } = { state: DareAttemptState.APPROVED };
        mockDevicesRepository.findOne.mockResolvedValue(mockDarerDevice);
        mockDareAttemptsRepository.findOne.mockResolvedValue(null);

        await expect(
          service.reviewAttempt(
            'invalid-attempt-id',
            reviewDto,
            mockDarerDevice.id,
          ),
        ).rejects.toThrow(new NotFoundException('Dare attempt not found'));
      });

      it('should throw ForbiddenException when device session differs from attempt session', async () => {
        const differentSessionDevice = {
          ...mockDarerDevice,
          sessionId: 'different-session-id',
        };
        const reviewDto: {
          state: DareAttemptState.APPROVED | DareAttemptState.REJECTED;
        } = { state: DareAttemptState.APPROVED };
        mockDevicesRepository.findOne.mockResolvedValue(differentSessionDevice);
        mockDareAttemptsRepository.findOne.mockResolvedValue(mockAttempt);

        await expect(
          service.reviewAttempt(
            mockAttempt.id,
            reviewDto,
            differentSessionDevice.id,
          ),
        ).rejects.toThrow(
          new ForbiddenException(
            'Cannot review attempt from different session',
          ),
        );
      });

      it('should throw BadRequestException when attempt is already reviewed', async () => {
        const reviewedAttempt = {
          ...mockAttempt,
          state: DareAttemptState.APPROVED,
        };
        const reviewDto: {
          state: DareAttemptState.APPROVED | DareAttemptState.REJECTED;
        } = { state: DareAttemptState.REJECTED };
        mockDevicesRepository.findOne.mockResolvedValue(mockDarerDevice);
        mockDareAttemptsRepository.findOne.mockResolvedValue(reviewedAttempt);

        await expect(
          service.reviewAttempt(
            reviewedAttempt.id,
            reviewDto,
            mockDarerDevice.id,
          ),
        ).rejects.toThrow(
          new BadRequestException('Attempt has already been reviewed'),
        );
      });
    });

    describe('findAttemptsBySession', () => {
      it('should return attempts filtered by session', async () => {
        const mockAttempts = [
          {
            id: '123e4567-e89b-12d3-a456-426614174020',
            sessionId: '123e4567-e89b-12d3-a456-426614174000',
            state: DareAttemptState.PENDING,
            dare: { title: 'Test Dare' },
          },
        ];

        mockDareAttemptsRepository.find.mockResolvedValue(mockAttempts);

        const result = await service.findAttemptsBySession(
          '123e4567-e89b-12d3-a456-426614174000',
        );

        expect(result).toEqual(mockAttempts);
        expect(mockDareAttemptsRepository.find).toHaveBeenCalledWith({
          where: { sessionId: '123e4567-e89b-12d3-a456-426614174000' },
          relations: ['dare'],
          order: { createdAt: 'DESC' },
        });
      });

      it('should return attempts filtered by session and state', async () => {
        const mockAttempts = [
          {
            id: '123e4567-e89b-12d3-a456-426614174020',
            sessionId: '123e4567-e89b-12d3-a456-426614174000',
            state: DareAttemptState.APPROVED,
            dare: { title: 'Test Dare' },
          },
        ];

        mockDareAttemptsRepository.find.mockResolvedValue(mockAttempts);

        const result = await service.findAttemptsBySession(
          '123e4567-e89b-12d3-a456-426614174000',
          DareAttemptState.APPROVED,
        );

        expect(result).toEqual(mockAttempts);
        expect(mockDareAttemptsRepository.find).toHaveBeenCalledWith({
          where: {
            sessionId: '123e4567-e89b-12d3-a456-426614174000',
            state: DareAttemptState.APPROVED,
          },
          relations: ['dare'],
          order: { createdAt: 'DESC' },
        });
      });
    });

    describe('findAttemptsByDare', () => {
      it('should return attempts for a specific dare', async () => {
        const mockAttempts = [
          {
            id: '123e4567-e89b-12d3-a456-426614174020',
            dareId: '123e4567-e89b-12d3-a456-426614174010',
            state: DareAttemptState.APPROVED,
          },
          {
            id: '123e4567-e89b-12d3-a456-426614174021',
            dareId: '123e4567-e89b-12d3-a456-426614174010',
            state: DareAttemptState.PENDING,
          },
        ];

        mockDareAttemptsRepository.find.mockResolvedValue(mockAttempts);

        const result = await service.findAttemptsByDare(
          '123e4567-e89b-12d3-a456-426614174010',
        );

        expect(result).toEqual(mockAttempts);
        expect(mockDareAttemptsRepository.find).toHaveBeenCalledWith({
          where: { dareId: '123e4567-e89b-12d3-a456-426614174010' },
          order: { createdAt: 'DESC' },
        });
      });
    });
  });
});
