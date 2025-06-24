// ABOUTME: NestJS module configuration for prizes feature
// ABOUTME: Registers controller, service and repository dependencies
import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { PrizesService } from './prizes.service';
import { PrizesController } from './prizes.controller';
import { Prize } from '../entities/prize.entity';
import { Device } from '../entities/device.entity';

@Module({
  imports: [TypeOrmModule.forFeature([Prize, Device])],
  controllers: [PrizesController],
  providers: [PrizesService],
  exports: [PrizesService],
})
export class PrizesModule {}
