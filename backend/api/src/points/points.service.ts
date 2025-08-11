// ABOUTME: Service handling points logic including awarding points for completed dares
// ABOUTME: Ensures atomic updates and proper validation with audit logging
import {
  Injectable,
  NotFoundException,
  BadRequestException,
} from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository, DataSource } from 'typeorm';
import { Points } from '../entities/points.entity';
import { AuditLog, AuditAction } from '../entities/audit-log.entity';
import { Dare, DareState } from '../entities/dare.entity';
import { DareAttempt, DareAttemptState } from '../entities/dare-attempt.entity';
import { Device, DeviceRole } from '../entities/device.entity';
import { AwardPointsDto } from './dto/award-points.dto';

@Injectable()
export class PointsService {
  constructor(
    @InjectRepository(Points)
    private pointsRepository: Repository<Points>,
    @InjectRepository(AuditLog)
    private auditLogRepository: Repository<AuditLog>,
    @InjectRepository(Dare)
    private dareRepository: Repository<Dare>,
    @InjectRepository(DareAttempt)
    private dareAttemptRepository: Repository<DareAttempt>,
    @InjectRepository(Device)
    private deviceRepository: Repository<Device>,
    private dataSource: DataSource,
  ) {}

  async getPointsBySession(sessionId: string): Promise<Points> {
    let points = await this.pointsRepository.findOne({
      where: { sessionId },
    });

    if (!points) {
      points = this.pointsRepository.create({
        sessionId,
        currentTotal: 0,
      });
      points = await this.pointsRepository.save(points);
    }

    return points;
  }

  async awardPoints(
    awardPointsDto: AwardPointsDto,
    deviceId: string,
  ): Promise<Points> {
    const {
      sessionId,
      dareId,
      points: pointsToAward,
      description,
    } = awardPointsDto;

    return await this.dataSource.transaction(async (manager) => {
      // Verify device has DARER role
      const device = await manager.findOne(Device, {
        where: { id: deviceId, sessionId },
      });

      if (!device) {
        throw new NotFoundException('Device not found in session');
      }

      if (device.role !== DeviceRole.DARER) {
        throw new BadRequestException('Only DARER can award points');
      }

      // Verify dare exists and is completed
      const dare = await manager.findOne(Dare, {
        where: { id: dareId, sessionId },
      });

      if (!dare) {
        throw new NotFoundException('Dare not found');
      }

      if (dare.state !== DareState.COMPLETED) {
        throw new BadRequestException(
          'Can only award points for completed dares',
        );
      }

      if (dare.pointsAwarded) {
        throw new BadRequestException('Points already awarded for this dare');
      }

      // Get or create points record
      let pointsRecord = await manager.findOne(Points, {
        where: { sessionId },
      });

      const oldTotal = pointsRecord?.currentTotal || 0;

      if (!pointsRecord) {
        pointsRecord = manager.create(Points, {
          sessionId,
          currentTotal: pointsToAward,
        });
      } else {
        pointsRecord.currentTotal += pointsToAward;
      }

      // Save points atomically
      const savedPoints = await manager.save(Points, pointsRecord);

      // Mark dare as points awarded
      dare.pointsAwarded = true;
      await manager.save(Dare, dare);

      // Create audit log entry
      const auditLog = manager.create(AuditLog, {
        sessionId,
        deviceId,
        entityType: 'Points',
        entityId: savedPoints.id,
        action: AuditAction.AWARD_POINTS,
        oldValues: { currentTotal: oldTotal },
        newValues: { currentTotal: savedPoints.currentTotal },
        description:
          description ||
          `Awarded ${pointsToAward} points for dare: ${dare.title}`,
      });

      await manager.save(AuditLog, auditLog);

      return savedPoints;
    });
  }

  async awardPointsForAttempt(attemptId: string): Promise<Points> {
    return await this.dataSource.transaction(async (manager) => {
      // Get the attempt with dare details
      const attempt = await manager.findOne(DareAttempt, {
        where: { id: attemptId },
        relations: ['dare'],
      });

      if (!attempt) {
        throw new NotFoundException('Dare attempt not found');
      }

      if (attempt.state !== DareAttemptState.APPROVED) {
        throw new BadRequestException(
          'Can only award points for approved attempts',
        );
      }

      const dare = attempt.dare;
      const sessionId = attempt.sessionId;

      // Get or create points record
      let pointsRecord = await manager.findOne(Points, {
        where: { sessionId },
      });

      const oldTotal = pointsRecord?.currentTotal || 0;

      if (!pointsRecord) {
        pointsRecord = manager.create(Points, {
          sessionId,
          currentTotal: dare.points,
        });
      } else {
        pointsRecord.currentTotal += dare.points;
      }

      // Save points atomically
      const savedPoints = await manager.save(Points, pointsRecord);

      // Create audit log entry
      const auditLog = manager.create(AuditLog, {
        sessionId,
        deviceId: attempt.deviceId,
        entityType: 'Points',
        entityId: savedPoints.id,
        action: AuditAction.AWARD_POINTS,
        oldValues: { currentTotal: oldTotal },
        newValues: { currentTotal: savedPoints.currentTotal },
        description: `Awarded ${dare.points} points for approved attempt of: ${dare.title}`,
      });

      await manager.save(AuditLog, auditLog);

      return savedPoints;
    });
  }

  async getAuditLog(sessionId: string): Promise<AuditLog[]> {
    return this.auditLogRepository.find({
      where: { sessionId },
      order: { createdAt: 'DESC' },
    });
  }
}
