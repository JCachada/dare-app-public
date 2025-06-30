import { Test, TestingModule } from '@nestjs/testing';
import { ExecutionContext, BadRequestException } from '@nestjs/common';
import { Reflector } from '@nestjs/core';
import { getRepositoryToken } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import {
  EntityLimitsGuard,
  ENTITY_LIMITS_KEY,
} from '../../../../src/common/guards/entity-limits.guard';
import { Dare, DareState } from '../../../../src/entities/dare.entity';
import { Prize, PrizeState } from '../../../../src/entities/prize.entity';

describe('EntityLimitsGuard', () => {
  let guard: EntityLimitsGuard;
  let reflector: Reflector;
  let daresRepository: Repository<Dare>;
  let prizesRepository: Repository<Prize>;

  const mockExecutionContext = {
    switchToHttp: () => ({
      getRequest: () => ({
        body: { sessionId: '123e4567-e89b-12d3-a456-426614174000' },
        query: {},
      }),
    }),
    getHandler: () => ({}),
  } as ExecutionContext;

  const mockDaresRepository = {
    count: jest.fn(),
    createQueryBuilder: jest.fn(() => ({
      delete: jest.fn().mockReturnThis(),
      where: jest.fn().mockReturnThis(),
      andWhere: jest.fn().mockReturnThis(),
      execute: jest.fn(),
    })),
  };

  const mockPrizesRepository = {
    count: jest.fn(),
    createQueryBuilder: jest.fn(() => ({
      delete: jest.fn().mockReturnThis(),
      where: jest.fn().mockReturnThis(),
      andWhere: jest.fn().mockReturnThis(),
      execute: jest.fn(),
    })),
  };

  beforeEach(async () => {
    const module: TestingModule = await Test.createTestingModule({
      providers: [
        EntityLimitsGuard,
        Reflector,
        {
          provide: getRepositoryToken(Dare),
          useValue: mockDaresRepository,
        },
        {
          provide: getRepositoryToken(Prize),
          useValue: mockPrizesRepository,
        },
      ],
    }).compile();

    guard = module.get<EntityLimitsGuard>(EntityLimitsGuard);
    reflector = module.get<Reflector>(Reflector);
    daresRepository = module.get<Repository<Dare>>(getRepositoryToken(Dare));
    prizesRepository = module.get<Repository<Prize>>(getRepositoryToken(Prize));
  });

  afterEach(() => {
    jest.clearAllMocks();
  });

  describe('canActivate', () => {
    it('should return true when no limits are configured', async () => {
      jest.spyOn(reflector, 'get').mockReturnValue(undefined);

      const result = await guard.canActivate(mockExecutionContext);

      expect(result).toBe(true);
      expect(reflector.get).toHaveBeenCalledWith(ENTITY_LIMITS_KEY, {});
    });

    it('should return true when sessionId is missing', async () => {
      const contextWithoutSessionId = {
        ...mockExecutionContext,
        switchToHttp: () => ({
          getRequest: () => ({
            body: {},
            query: {},
          }),
        }),
      } as ExecutionContext;

      jest.spyOn(reflector, 'get').mockReturnValue({ activeDares: 5 });

      const result = await guard.canActivate(contextWithoutSessionId);

      expect(result).toBe(true);
    });

    it('should extract sessionId from query params when not in body', async () => {
      const contextWithQuerySessionId = {
        ...mockExecutionContext,
        switchToHttp: () => ({
          getRequest: () => ({
            body: {},
            query: { sessionId: '123e4567-e89b-12d3-a456-426614174001' },
          }),
        }),
      } as ExecutionContext;

      jest.spyOn(reflector, 'get').mockReturnValue({ activeDares: 5 });
      mockDaresRepository.count.mockResolvedValue(3);

      const result = await guard.canActivate(contextWithQuerySessionId);

      expect(result).toBe(true);
      expect(mockDaresRepository.count).toHaveBeenCalledWith({
        where: {
          sessionId: '123e4567-e89b-12d3-a456-426614174001',
          state: DareState.ACTIVE,
        },
      });
    });

    it('should throw BadRequestException when active dares limit is exceeded', async () => {
      jest.spyOn(reflector, 'get').mockReturnValue({ activeDares: 5 });
      mockDaresRepository.count.mockResolvedValue(5);

      await expect(guard.canActivate(mockExecutionContext)).rejects.toThrow(
        new BadRequestException('Maximum 5 active dares allowed'),
      );
    });

    it('should throw BadRequestException when proposed dares limit is exceeded', async () => {
      jest.spyOn(reflector, 'get').mockReturnValue({ proposedDares: 3 });
      mockDaresRepository.count.mockResolvedValue(3);

      await expect(guard.canActivate(mockExecutionContext)).rejects.toThrow(
        new BadRequestException('Maximum 3 proposed dares allowed'),
      );
    });

    it('should throw BadRequestException when available prizes limit is exceeded', async () => {
      jest.spyOn(reflector, 'get').mockReturnValue({ availablePrizes: 10 });
      mockPrizesRepository.count.mockResolvedValue(10);

      await expect(guard.canActivate(mockExecutionContext)).rejects.toThrow(
        new BadRequestException('Maximum 10 available prizes allowed'),
      );
    });

    it('should throw BadRequestException when proposed prizes limit is exceeded', async () => {
      jest.spyOn(reflector, 'get').mockReturnValue({ proposedPrizes: 2 });
      mockPrizesRepository.count.mockResolvedValue(2);

      await expect(guard.canActivate(mockExecutionContext)).rejects.toThrow(
        new BadRequestException('Maximum 2 proposed prizes allowed'),
      );
    });

    it('should perform lazy cleanup for proposed dares before counting', async () => {
      jest.spyOn(reflector, 'get').mockReturnValue({ proposedDares: 5 });
      mockDaresRepository.count.mockResolvedValue(3);

      const result = await guard.canActivate(mockExecutionContext);

      expect(result).toBe(true);
      expect(mockDaresRepository.createQueryBuilder).toHaveBeenCalled();
    });

    it('should perform lazy cleanup for proposed prizes before counting', async () => {
      jest.spyOn(reflector, 'get').mockReturnValue({ proposedPrizes: 5 });
      mockPrizesRepository.count.mockResolvedValue(3);

      const result = await guard.canActivate(mockExecutionContext);

      expect(result).toBe(true);
      expect(mockPrizesRepository.createQueryBuilder).toHaveBeenCalled();
    });

    it('should check multiple limits in one request', async () => {
      jest.spyOn(reflector, 'get').mockReturnValue({
        activeDares: 5,
        proposedDares: 3,
        availablePrizes: 10,
        proposedPrizes: 2,
      });

      mockDaresRepository.count
        .mockResolvedValueOnce(3) // activeDares count
        .mockResolvedValueOnce(2); // proposedDares count

      mockPrizesRepository.count
        .mockResolvedValueOnce(8) // availablePrizes count
        .mockResolvedValueOnce(1); // proposedPrizes count

      const result = await guard.canActivate(mockExecutionContext);

      expect(result).toBe(true);
      expect(mockDaresRepository.count).toHaveBeenCalledTimes(2);
      expect(mockPrizesRepository.count).toHaveBeenCalledTimes(2);
    });

    it('should ignore unknown limit types', async () => {
      jest.spyOn(reflector, 'get').mockReturnValue({
        activeDares: 5,
        unknownLimitType: 10,
      });
      mockDaresRepository.count.mockResolvedValue(3);

      const result = await guard.canActivate(mockExecutionContext);

      expect(result).toBe(true);
      expect(mockDaresRepository.count).toHaveBeenCalledTimes(1);
      expect(mockPrizesRepository.count).not.toHaveBeenCalled();
    });
  });
});
