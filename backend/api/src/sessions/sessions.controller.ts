// ABOUTME: Controller for session management endpoints
// ABOUTME: Handles HTTP requests for creating sessions and registering devices
import { Body, Controller, Post } from '@nestjs/common';
import { SessionsService } from './sessions.service';
import { CreateSessionDto } from './dto/create-session.dto';
import { CreateDeviceDto } from '../devices/dto/create-device.dto';

@Controller('sessions')
export class SessionsController {
  constructor(private readonly sessionsService: SessionsService) {}

  @Post()
  createSession(@Body() createSessionDto: CreateSessionDto) {
    return this.sessionsService.createSession(createSessionDto);
  }
}

@Controller('devices')
export class DevicesController {
  constructor(private readonly sessionsService: SessionsService) {}

  @Post()
  createDevice(@Body() createDeviceDto: CreateDeviceDto) {
    return this.sessionsService.createDevice(createDeviceDto);
  }
}
