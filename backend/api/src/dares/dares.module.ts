// ABOUTME: NestJS module configuration for dares feature
// ABOUTME: Registers controller, service and repository dependencies
import { Module, forwardRef } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { DaresService } from './dares.service';
import { DaresController } from './dares.controller';
import { Dare } from '../entities/dare.entity';
import { Device } from '../entities/device.entity';
import { NotificationsModule } from '../notifications/notifications.module';

@Module({
  imports: [
    TypeOrmModule.forFeature([Dare, Device]),
    forwardRef(() => NotificationsModule),
  ],
  controllers: [DaresController],
  providers: [DaresService],
  exports: [DaresService],
})
export class DaresModule {}
