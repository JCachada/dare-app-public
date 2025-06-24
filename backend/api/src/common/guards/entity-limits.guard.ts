import {
  Injectable,
  CanActivate,
  ExecutionContext,
  BadRequestException,
  SetMetadata,
} from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { Reflector } from '@nestjs/core';
import { Dare, DareState } from '../../entities/dare.entity';
import { Prize, PrizeState } from '../../entities/prize.entity';

export const ENTITY_LIMITS_KEY = 'entityLimits';

export interface EntityLimitsConfig {
  activeDares?: number;
  proposedDares?: number;
  availablePrizes?: number;
  proposedPrizes?: number;
}

export const EntityLimits = (config: EntityLimitsConfig) =>
  SetMetadata(ENTITY_LIMITS_KEY, config);

@Injectable()
export class EntityLimitsGuard implements CanActivate {
  constructor(
    private reflector: Reflector,
    @InjectRepository(Dare)
    private daresRepository: Repository<Dare>,
    @InjectRepository(Prize)
    private prizesRepository: Repository<Prize>,
  ) {}

  async canActivate(context: ExecutionContext): Promise<boolean> {
    const config = this.reflector.get<EntityLimitsConfig>(
      ENTITY_LIMITS_KEY,
      context.getHandler(),
    );

    if (!config) {
      return true; // No limits configured
    }

    const request = context.switchToHttp().getRequest();
    const sessionId = request.body?.sessionId || request.query?.sessionId;

    if (!sessionId) {
      return true; // Can't check limits without session ID
    }

    // Check each configured limit
    for (const [limitType, maxCount] of Object.entries(config)) {
      await this.checkLimit(limitType, maxCount, sessionId);
    }

    return true;
  }

  private async checkLimit(
    limitType: string,
    maxCount: number,
    sessionId: string,
  ): Promise<void> {
    let currentCount = 0;
    let errorMessage = '';

    switch (limitType) {
      case 'activeDares':
        currentCount = await this.daresRepository.count({
          where: { sessionId, state: DareState.ACTIVE },
        });
        errorMessage = `Maximum ${maxCount} active dares allowed`;
        break;

      case 'proposedDares':
        // Clean up old rejected dares before counting
        await this.cleanupRejectedDares(sessionId);
        currentCount = await this.daresRepository.count({
          where: { sessionId, state: DareState.PROPOSED },
        });
        errorMessage = `Maximum ${maxCount} proposed dares allowed`;
        break;

      case 'availablePrizes':
        currentCount = await this.prizesRepository.count({
          where: { sessionId, state: PrizeState.AVAILABLE },
        });
        errorMessage = `Maximum ${maxCount} available prizes allowed`;
        break;

      case 'proposedPrizes':
        // Clean up old rejected prizes before counting
        await this.cleanupRejectedPrizes(sessionId);
        currentCount = await this.prizesRepository.count({
          where: { sessionId, state: PrizeState.PROPOSED },
        });
        errorMessage = `Maximum ${maxCount} proposed prizes allowed`;
        break;

      default:
        return; // Unknown limit type, skip
    }

    if (currentCount >= maxCount) {
      throw new BadRequestException(errorMessage);
    }
  }

  private async cleanupRejectedDares(sessionId: string): Promise<void> {
    // Delete rejected dares older than 30 days
    const thirtyDaysAgo = new Date();
    thirtyDaysAgo.setDate(thirtyDaysAgo.getDate() - 30);

    await this.daresRepository
      .createQueryBuilder()
      .delete()
      .where('sessionId = :sessionId', { sessionId })
      .andWhere('state = :state', { state: DareState.REJECTED })
      .andWhere('updatedAt < :thirtyDaysAgo', { thirtyDaysAgo })
      .execute();
  }

  private async cleanupRejectedPrizes(sessionId: string): Promise<void> {
    // Delete rejected prizes older than 30 days
    const thirtyDaysAgo = new Date();
    thirtyDaysAgo.setDate(thirtyDaysAgo.getDate() - 30);

    await this.prizesRepository
      .createQueryBuilder()
      .delete()
      .where('sessionId = :sessionId', { sessionId })
      .andWhere('state = :state', { state: PrizeState.REJECTED })
      .andWhere('updatedAt < :thirtyDaysAgo', { thirtyDaysAgo })
      .execute();
  }
}
