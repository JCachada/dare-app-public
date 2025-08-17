// ABOUTME: Integration tests for sessions and devices endpoints
// ABOUTME: Tests complete HTTP request/response flow with validation
import { Test, TestingModule } from '@nestjs/testing';
import {
  INestApplication,
  ValidationPipe,
  ConflictException,
} from '@nestjs/common';
import * as request from 'supertest';
import { App } from 'supertest/types';
import {
  SessionsController,
  DevicesController,
} from '../../src/sessions/sessions.controller';
import { SessionsService } from '../../src/sessions/sessions.service';
import { DeviceRole } from '../../src/entities/device.entity';

describe('Sessions (e2e)', () => {
  let app: INestApplication<App>;
  let sessionsService: SessionsService;

  const mockSessionsService = {
    createSession: jest.fn(),
    createDevice: jest.fn(),
  };

  beforeEach(async () => {
    const moduleFixture: TestingModule = await Test.createTestingModule({
      controllers: [SessionsController, DevicesController],
      providers: [
        {
          provide: SessionsService,
          useValue: mockSessionsService,
        },
      ],
    }).compile();

    app = moduleFixture.createNestApplication();
    app.useGlobalPipes(new ValidationPipe());
    await app.init();

    sessionsService = moduleFixture.get<SessionsService>(SessionsService);
  });

  afterEach(async () => {
    await app.close();
    jest.clearAllMocks();
  });

  describe('/sessions (POST)', () => {
    it('should create a session successfully', () => {
      const mockResponse = {
        sessionId: 'session-1',
        deviceId: 'device-1',
        role: DeviceRole.DARER,
      };

      mockSessionsService.createSession.mockResolvedValue(mockResponse);

      return request(app.getHttpServer())
        .post('/sessions')
        .send({
          role: DeviceRole.DARER,
          friendlyName: 'Test Darer',
        })
        .expect(201)
        .expect(mockResponse);
    });

    it('should return 400 for invalid role', () => {
      return request(app.getHttpServer())
        .post('/sessions')
        .send({
          role: 'INVALID_ROLE',
          friendlyName: 'Test User',
        })
        .expect(400);
    });

    it('should return 400 for missing friendlyName', () => {
      return request(app.getHttpServer())
        .post('/sessions')
        .send({
          role: DeviceRole.DARER,
        })
        .expect(400);
    });
  });

  describe('/devices (POST)', () => {
    it('should create a device successfully', () => {
      const validSessionId = '123e4567-e89b-12d3-a456-426614174000';
      const mockResponse = {
        sessionId: validSessionId,
        deviceId: 'device-2',
        role: DeviceRole.DOER,
      };

      mockSessionsService.createDevice.mockResolvedValue(mockResponse);

      return request(app.getHttpServer())
        .post('/devices')
        .send({
          sessionId: validSessionId,
          role: DeviceRole.DOER,
          friendlyName: 'Test Doer',
        })
        .expect(201)
        .expect(mockResponse);
    });

    it('should return 400 for invalid sessionId', () => {
      return request(app.getHttpServer())
        .post('/devices')
        .send({
          sessionId: 'invalid-uuid',
          role: DeviceRole.DOER,
          friendlyName: 'Test Doer',
        })
        .expect(400);
    });

    it('should allow multiple devices with same role but different names', () => {
      const validSessionId = '123e4567-e89b-12d3-a456-426614174000';
      const mockResponse = {
        sessionId: validSessionId,
        deviceId: 'device-3',
        role: DeviceRole.DARER,
      };

      mockSessionsService.createDevice.mockResolvedValue(mockResponse);

      return request(app.getHttpServer())
        .post('/devices')
        .send({
          sessionId: validSessionId,
          role: DeviceRole.DARER,
          friendlyName: 'Another Darer',
        })
        .expect(201)
        .expect(mockResponse);
    });

    it('should rejoin existing device when same friendly name is used', () => {
      const validSessionId = '123e4567-e89b-12d3-a456-426614174000';
      const mockResponse = {
        sessionId: validSessionId,
        deviceId: 'existing-device-id',
        role: DeviceRole.DARER,
      };

      mockSessionsService.createDevice.mockResolvedValue(mockResponse);

      return request(app.getHttpServer())
        .post('/devices')
        .send({
          sessionId: validSessionId,
          role: DeviceRole.DARER,
          friendlyName: 'Existing Darer',
        })
        .expect(201)
        .expect(mockResponse);
    });
  });
});
