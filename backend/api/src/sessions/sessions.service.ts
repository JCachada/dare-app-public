// ABOUTME: Service for managing session creation and device registration
// ABOUTME: Handles business logic for session/device pairing with role enforcement
import {
  Injectable,
  ConflictException,
  NotFoundException,
} from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { Session } from '../entities/session.entity';
import { Device, DeviceRole } from '../entities/device.entity';
import { CreateSessionDto } from './dto/create-session.dto';
import { CreateDeviceDto } from '../devices/dto/create-device.dto';

@Injectable()
export class SessionsService {
  constructor(
    @InjectRepository(Session)
    private sessionsRepository: Repository<Session>,
    @InjectRepository(Device)
    private devicesRepository: Repository<Device>,
  ) {}

  async createSession(createSessionDto: CreateSessionDto) {
    const session = this.sessionsRepository.create({
      createdByDeviceId: 'temp', // Will be updated after device creation
    });
    const savedSession = await this.sessionsRepository.save(session);

    const device = this.devicesRepository.create({
      sessionId: savedSession.id,
      role: createSessionDto.role,
      friendlyName: createSessionDto.friendlyName,
    });
    const savedDevice = await this.devicesRepository.save(device);

    // Update session with the device ID
    savedSession.createdByDeviceId = savedDevice.id;
    await this.sessionsRepository.save(savedSession);

    return {
      sessionId: savedSession.id,
      deviceId: savedDevice.id,
      role: savedDevice.role,
    };
  }

  async createDevice(createDeviceDto: CreateDeviceDto) {
    // Check if session exists
    const session = await this.sessionsRepository.findOne({
      where: { id: createDeviceDto.sessionId },
    });

    if (!session) {
      throw new NotFoundException('Session not found');
    }

    // Check if role is already taken
    const existingDevice = await this.devicesRepository.findOne({
      where: {
        sessionId: createDeviceDto.sessionId,
        role: createDeviceDto.role,
      },
    });

    if (existingDevice) {
      // Allow rejoining if the friendly name matches
      if (existingDevice.friendlyName === createDeviceDto.friendlyName) {
        // Return existing device details (rejoin)
        return {
          sessionId: existingDevice.sessionId,
          deviceId: existingDevice.id,
          role: existingDevice.role,
        };
      }

      // Reject if different friendly name is trying to use same role
      throw new ConflictException(
        `Role ${createDeviceDto.role} is already taken in this session`,
      );
    }

    const device = this.devicesRepository.create({
      sessionId: createDeviceDto.sessionId,
      role: createDeviceDto.role,
      friendlyName: createDeviceDto.friendlyName,
    });

    const savedDevice = await this.devicesRepository.save(device);

    return {
      sessionId: savedDevice.sessionId,
      deviceId: savedDevice.id,
      role: savedDevice.role,
    };
  }
}
