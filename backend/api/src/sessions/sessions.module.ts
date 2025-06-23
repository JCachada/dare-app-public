// ABOUTME: Sessions module configuration with TypeORM entities
// ABOUTME: Exports controllers and services for session management
import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { SessionsService } from './sessions.service';
import { SessionsController, DevicesController } from './sessions.controller';
import { Session } from '../entities/session.entity';
import { Device } from '../entities/device.entity';

@Module({
  imports: [TypeOrmModule.forFeature([Session, Device])],
  controllers: [SessionsController, DevicesController],
  providers: [SessionsService],
  exports: [SessionsService],
})
export class SessionsModule {}
