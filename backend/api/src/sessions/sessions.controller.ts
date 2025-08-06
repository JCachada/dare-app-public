// ABOUTME: Controller for session management endpoints
// ABOUTME: Handles HTTP requests for creating sessions and registering devices
import { Body, Controller, Post } from '@nestjs/common';
import { ApiTags, ApiOperation, ApiResponse } from '@nestjs/swagger';
import { SessionsService } from './sessions.service';
import { CreateSessionDto } from './dto/create-session.dto';
import { CreateSessionResponseDto } from './dto/create-session-response.dto';
import { CreateDeviceDto } from '../devices/dto/create-device.dto';
import { Session } from '../entities/session.entity';
import { Device } from '../entities/device.entity';

@ApiTags('sessions')
@Controller('sessions')
export class SessionsController {
  constructor(private readonly sessionsService: SessionsService) {}

  @Post()
  @ApiOperation({
    summary: 'Create a new session',
    description: 'Creates a new dare session with the first device',
  })
  @ApiResponse({
    status: 201,
    description: 'Session created successfully',
    type: CreateSessionResponseDto,
  })
  @ApiResponse({ status: 400, description: 'Invalid input data' })
  createSession(@Body() createSessionDto: CreateSessionDto) {
    return this.sessionsService.createSession(createSessionDto);
  }
}

@ApiTags('devices')
@Controller('devices')
export class DevicesController {
  constructor(private readonly sessionsService: SessionsService) {}

  @Post()
  @ApiOperation({
    summary: 'Join a session',
    description: 'Registers a new device to an existing session',
  })
  @ApiResponse({
    status: 201,
    description: 'Device registered successfully',
    type: Device,
  })
  @ApiResponse({ status: 400, description: 'Invalid input data' })
  @ApiResponse({ status: 404, description: 'Session not found' })
  @ApiResponse({
    status: 409,
    description: 'Session already has a device with this role',
  })
  createDevice(@Body() createDeviceDto: CreateDeviceDto) {
    return this.sessionsService.createDevice(createDeviceDto);
  }
}
