// ABOUTME: NestJS module configuration for dares feature
// ABOUTME: Registers controller, service and repository dependencies
import { Module, forwardRef } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { DaresService } from './dares.service';
import { DaresController } from './dares.controller';
import { Dare } from '../entities/dare.entity';
import { Device } from '../entities/device.entity';
import { Prize } from '../entities/prize.entity';
import { Session } from '../entities/session.entity';
import { NotificationsModule } from '../notifications/notifications.module';
import { EntityLimitsGuard } from '../common/guards/entity-limits.guard';

@Module({
  imports: [
    TypeOrmModule.forFeature([Dare, Device, Prize, Session]),
    forwardRef(() => NotificationsModule),
  ],
  controllers: [DaresController],
  providers: [DaresService, EntityLimitsGuard],
  exports: [DaresService],
})
export class DaresModule {}
