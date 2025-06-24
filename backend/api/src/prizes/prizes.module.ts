// ABOUTME: NestJS module configuration for prizes feature
// ABOUTME: Registers controller, service and repository dependencies
import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { PrizesService } from './prizes.service';
import { PrizesController } from './prizes.controller';
import { Prize } from '../entities/prize.entity';
import { Device } from '../entities/device.entity';
import { Dare } from '../entities/dare.entity';
import { EntityLimitsGuard } from '../common/guards/entity-limits.guard';

@Module({
  imports: [TypeOrmModule.forFeature([Prize, Device, Dare])],
  controllers: [PrizesController],
  providers: [PrizesService, EntityLimitsGuard],
  exports: [PrizesService],
})
export class PrizesModule {}
