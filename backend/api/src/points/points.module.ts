// ABOUTME: Module configuration for points functionality
// ABOUTME: Provides points service and controller with required entity repositories
import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { PointsController } from './points.controller';
import { PointsService } from './points.service';
import { Points } from '../entities/points.entity';
import { AuditLog } from '../entities/audit-log.entity';
import { Dare } from '../entities/dare.entity';
import { DareAttempt } from '../entities/dare-attempt.entity';
import { Device } from '../entities/device.entity';

@Module({
  imports: [
    TypeOrmModule.forFeature([Points, AuditLog, Dare, DareAttempt, Device]),
  ],
  controllers: [PointsController],
  providers: [PointsService],
  exports: [PointsService],
})
export class PointsModule {}
