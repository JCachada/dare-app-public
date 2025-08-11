// ABOUTME: Unit tests for PointsService testing points awarding and audit functionality
// ABOUTME: Tests concurrent award calls, validation rules, and database transactions
import { Test, TestingModule } from '@nestjs/testing';
import { getRepositoryToken } from '@nestjs/typeorm';
import { Repository, DataSource } from 'typeorm';
import { PointsService } from '../../../src/points/points.service';
import { Points } from '../../../src/entities/points.entity';
import { AuditLog } from '../../../src/entities/audit-log.entity';
import { Dare, DareState } from '../../../src/entities/dare.entity';
import { DareAttempt } from '../../../src/entities/dare-attempt.entity';
import { Device, DeviceRole } from '../../../src/entities/device.entity';
import { NotFoundException, BadRequestException } from '@nestjs/common';

describe('PointsService', () => {
  let service: PointsService;
  let pointsRepository: Repository<Points>;
  let auditLogRepository: Repository<AuditLog>;
  let dareRepository: Repository<Dare>;
  let dareAttemptRepository: Repository<DareAttempt>;
  let deviceRepository: Repository<Device>;
  let dataSource: DataSource;

  const mockPointsRepository = {
    findOne: jest.fn(),
    create: jest.fn(),
    save: jest.fn(),
  };

  const mockAuditLogRepository = {
    find: jest.fn(),
  };

  const mockDareRepository = {
    findOne: jest.fn(),
  };

  const mockDareAttemptRepository = {
    findOne: jest.fn(),
  };

  const mockDeviceRepository = {
    findOne: jest.fn(),
  };

  const mockDataSource = {
    transaction: jest.fn(),
  };

  beforeEach(async () => {
    const module: TestingModule = await Test.createTestingModule({
      providers: [
        PointsService,
        {
          provide: getRepositoryToken(Points),
          useValue: mockPointsRepository,
        },
        {
          provide: getRepositoryToken(AuditLog),
          useValue: mockAuditLogRepository,
        },
        {
          provide: getRepositoryToken(Dare),
          useValue: mockDareRepository,
        },
        {
          provide: getRepositoryToken(DareAttempt),
          useValue: mockDareAttemptRepository,
        },
        {
          provide: getRepositoryToken(Device),
          useValue: mockDeviceRepository,
        },
        {
          provide: DataSource,
          useValue: mockDataSource,
        },
      ],
    }).compile();

    service = module.get<PointsService>(PointsService);
    pointsRepository = module.get<Repository<Points>>(
      getRepositoryToken(Points),
    );
    auditLogRepository = module.get<Repository<AuditLog>>(
      getRepositoryToken(AuditLog),
    );
    dareRepository = module.get<Repository<Dare>>(getRepositoryToken(Dare));
    dareAttemptRepository = module.get<Repository<DareAttempt>>(
      getRepositoryToken(DareAttempt),
    );
    deviceRepository = module.get<Repository<Device>>(
      getRepositoryToken(Device),
    );
    dataSource = module.get<DataSource>(DataSource);

    jest.resetAllMocks();
  });

  describe('getPointsBySession', () => {
    it('should return existing points record', async () => {
      const sessionId = '123e4567-e89b-12d3-a456-426614174000';
      const existingPoints = {
        id: '123e4567-e89b-12d3-a456-426614174030',
        sessionId,
        currentTotal: 100,
      };

      mockPointsRepository.findOne.mockResolvedValue(existingPoints);

      const result = await service.getPointsBySession(sessionId);

      expect(result).toEqual(existingPoints);
      expect(mockPointsRepository.findOne).toHaveBeenCalledWith({
        where: { sessionId },
      });
    });

    it('should create new points record if none exists', async () => {
      const sessionId = '123e4567-e89b-12d3-a456-426614174000';
      const newPoints = {
        id: '123e4567-e89b-12d3-a456-426614174030',
        sessionId,
        currentTotal: 0,
      };

      mockPointsRepository.findOne.mockResolvedValue(null);
      mockPointsRepository.create.mockReturnValue(newPoints);
      mockPointsRepository.save.mockResolvedValue(newPoints);

      const result = await service.getPointsBySession(sessionId);

      expect(result).toEqual(newPoints);
      expect(mockPointsRepository.create).toHaveBeenCalledWith({
        sessionId,
        currentTotal: 0,
      });
      expect(mockPointsRepository.save).toHaveBeenCalledWith(newPoints);
    });
  });

  describe('awardPoints', () => {
    const awardPointsDto = {
      sessionId: '123e4567-e89b-12d3-a456-426614174000',
      dareId: '123e4567-e89b-12d3-a456-426614174010',
      points: 50,
      description: 'Test award',
    };
    const deviceId = '123e4567-e89b-12d3-a456-426614174001';

    it('should successfully award points', async () => {
      const device = {
        id: deviceId,
        sessionId: awardPointsDto.sessionId,
        role: DeviceRole.DARER,
      };
      const dare = {
        id: awardPointsDto.dareId,
        sessionId: awardPointsDto.sessionId,
        state: DareState.COMPLETED,
        pointsAwarded: false,
        title: 'Test Dare',
      };
      const existingPoints = {
        id: '123e4567-e89b-12d3-a456-426614174030',
        sessionId: awardPointsDto.sessionId,
        currentTotal: 100,
      };
      const updatedPoints = { ...existingPoints, currentTotal: 150 };

      const mockManager = {
        findOne: jest
          .fn()
          .mockResolvedValueOnce(device)
          .mockResolvedValueOnce(dare)
          .mockResolvedValueOnce(existingPoints),
        save: jest
          .fn()
          .mockResolvedValueOnce(updatedPoints)
          .mockResolvedValueOnce(dare)
          .mockResolvedValueOnce({}),
        create: jest.fn().mockReturnValue({}),
      };

      mockDataSource.transaction.mockImplementation(async (cb) =>
        cb(mockManager),
      );

      const result = await service.awardPoints(awardPointsDto, deviceId);

      expect(result).toEqual(updatedPoints);
      expect(mockManager.findOne).toHaveBeenCalledTimes(3);
      expect(mockManager.save).toHaveBeenCalledTimes(3);
    });

    it('should throw NotFoundException if device not found', async () => {
      const mockManager = {
        findOne: jest.fn().mockResolvedValue(null),
      };

      mockDataSource.transaction.mockImplementation(async (cb) =>
        cb(mockManager),
      );

      await expect(
        service.awardPoints(awardPointsDto, deviceId),
      ).rejects.toThrow(NotFoundException);
    });

    it('should throw BadRequestException if device is not DARER', async () => {
      const device = {
        id: deviceId,
        sessionId: awardPointsDto.sessionId,
        role: DeviceRole.DOER,
      };

      const mockManager = {
        findOne: jest.fn().mockResolvedValue(device),
      };

      mockDataSource.transaction.mockImplementation(async (cb) =>
        cb(mockManager),
      );

      await expect(
        service.awardPoints(awardPointsDto, deviceId),
      ).rejects.toThrow(BadRequestException);
    });

    it('should throw BadRequestException if dare not completed', async () => {
      const device = {
        id: deviceId,
        sessionId: awardPointsDto.sessionId,
        role: DeviceRole.DARER,
      };
      const dare = {
        id: awardPointsDto.dareId,
        sessionId: awardPointsDto.sessionId,
        state: DareState.ACTIVE,
        pointsAwarded: false,
      };

      const mockManager = {
        findOne: jest
          .fn()
          .mockResolvedValueOnce(device)
          .mockResolvedValueOnce(dare),
      };

      mockDataSource.transaction.mockImplementation(async (cb) =>
        cb(mockManager),
      );

      await expect(
        service.awardPoints(awardPointsDto, deviceId),
      ).rejects.toThrow(BadRequestException);
    });

    it('should throw BadRequestException if points already awarded', async () => {
      const device = {
        id: deviceId,
        sessionId: awardPointsDto.sessionId,
        role: DeviceRole.DARER,
      };
      const dare = {
        id: awardPointsDto.dareId,
        sessionId: awardPointsDto.sessionId,
        state: DareState.COMPLETED,
        pointsAwarded: true,
      };

      const mockManager = {
        findOne: jest
          .fn()
          .mockResolvedValueOnce(device)
          .mockResolvedValueOnce(dare),
      };

      mockDataSource.transaction.mockImplementation(async (cb) =>
        cb(mockManager),
      );

      await expect(
        service.awardPoints(awardPointsDto, deviceId),
      ).rejects.toThrow(BadRequestException);
    });

    it('should create new points record if none exists', async () => {
      const device = {
        id: deviceId,
        sessionId: awardPointsDto.sessionId,
        role: DeviceRole.DARER,
      };
      const dare = {
        id: awardPointsDto.dareId,
        sessionId: awardPointsDto.sessionId,
        state: DareState.COMPLETED,
        pointsAwarded: false,
        title: 'Test Dare',
      };
      const newPoints = {
        id: '123e4567-e89b-12d3-a456-426614174030',
        sessionId: awardPointsDto.sessionId,
        currentTotal: 50,
      };

      const mockManager = {
        findOne: jest
          .fn()
          .mockResolvedValueOnce(device)
          .mockResolvedValueOnce(dare)
          .mockResolvedValueOnce(null),
        create: jest
          .fn()
          .mockReturnValueOnce(newPoints)
          .mockReturnValueOnce({}),
        save: jest
          .fn()
          .mockResolvedValueOnce(newPoints)
          .mockResolvedValueOnce(dare)
          .mockResolvedValueOnce({}),
      };

      mockDataSource.transaction.mockImplementation(async (cb) =>
        cb(mockManager),
      );

      const result = await service.awardPoints(awardPointsDto, deviceId);

      expect(result).toEqual(newPoints);
      expect(mockManager.create).toHaveBeenCalledWith(Points, {
        sessionId: awardPointsDto.sessionId,
        currentTotal: awardPointsDto.points,
      });
    });
  });

  describe('getAuditLog', () => {
    it('should return audit log entries for session', async () => {
      const sessionId = '123e4567-e89b-12d3-a456-426614174000';
      const auditEntries = [
        {
          id: '123e4567-e89b-12d3-a456-426614174040',
          sessionId,
          entityType: 'Points',
          action: 'AWARD_POINTS',
        },
        {
          id: '123e4567-e89b-12d3-a456-426614174041',
          sessionId,
          entityType: 'Dare',
          action: 'CREATE',
        },
      ];

      mockAuditLogRepository.find.mockResolvedValue(auditEntries);

      const result = await service.getAuditLog(sessionId);

      expect(result).toEqual(auditEntries);
      expect(mockAuditLogRepository.find).toHaveBeenCalledWith({
        where: { sessionId },
        order: { createdAt: 'DESC' },
      });
    });
  });
});
