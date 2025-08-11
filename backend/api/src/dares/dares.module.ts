// ABOUTME: NestJS module configuration for dares feature
// ABOUTME: Registers controller, service and repository dependencies
import { Module, forwardRef } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { DaresService } from './dares.service';
import { DaresController } from './dares.controller';
import { Dare } from '../entities/dare.entity';
import { DareAttempt } from '../entities/dare-attempt.entity';
import { Device } from '../entities/device.entity';
import { Prize } from '../entities/prize.entity';
import { Session } from '../entities/session.entity';
import { NotificationsModule } from '../notifications/notifications.module';
import { PointsModule } from '../points/points.module';
import { EntityLimitsGuard } from '../common/guards/entity-limits.guard';

@Module({
  imports: [
    TypeOrmModule.forFeature([Dare, DareAttempt, Device, Prize, Session]),
    forwardRef(() => NotificationsModule),
    forwardRef(() => PointsModule),
  ],
  controllers: [DaresController],
  providers: [DaresService, EntityLimitsGuard],
  exports: [DaresService],
})
export class DaresModule {}
