import { Injectable, Logger } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository, MoreThan } from 'typeorm';
import { Session } from '../../entities/session.entity';
import { Device } from '../../entities/device.entity';

@Injectable()
export class CleanupService {
  private readonly logger = new Logger(CleanupService.name);

  constructor(
    @InjectRepository(Session)
    private sessionRepository: Repository<Session>,
    @InjectRepository(Device)
    private deviceRepository: Repository<Device>,
  ) {}

  async cleanupInactiveSessions(): Promise<number> {
    // Find sessions where all devices haven't been seen for 3 months
    const threeMonthsAgo = new Date();
    threeMonthsAgo.setMonth(threeMonthsAgo.getMonth() - 3);

    // Get sessions that have no devices active in the last 3 months
    const inactiveSessions = await this.sessionRepository
      .createQueryBuilder('session')
      .leftJoin('session.devices', 'device')
      .where(
        `NOT EXISTS (
          SELECT 1 FROM devices d
          WHERE d.session_id = session.id
          AND d.last_seen_at > :threeMonthsAgo
        )`,
        { threeMonthsAgo },
      )
      .getMany();

    if (inactiveSessions.length === 0) {
      return 0;
    }

    // Delete the inactive sessions (cascade will handle related entities)
    const sessionIds = inactiveSessions.map((s) => s.id);
    await this.sessionRepository.delete(sessionIds);

    this.logger.log(`Cleaned up ${inactiveSessions.length} inactive sessions`);
    return inactiveSessions.length;
  }

  async isSessionActive(sessionId: string): Promise<boolean> {
    // Check if session has any devices that were seen in the last 3 months
    const threeMonthsAgo = new Date();
    threeMonthsAgo.setMonth(threeMonthsAgo.getMonth() - 3);

    const activeDevice = await this.deviceRepository.findOne({
      where: {
        sessionId,
        lastSeenAt: MoreThan(threeMonthsAgo),
      },
    });

    return activeDevice !== null;
  }

  async cleanupOnSessionAccess(sessionId: string): Promise<void> {
    // Check if this session should be cleaned up
    const isActive = await this.isSessionActive(sessionId);

    if (!isActive) {
      await this.sessionRepository.delete(sessionId);
      this.logger.log(`Cleaned up inactive session ${sessionId} on access`);
    }
  }
}
