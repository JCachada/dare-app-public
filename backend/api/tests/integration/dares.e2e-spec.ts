// ABOUTME: Integration tests for dares API endpoints
// ABOUTME: Tests full request-response cycle with database interactions
import { Test, TestingModule } from '@nestjs/testing';
import { INestApplication } from '@nestjs/common';
import * as request from 'supertest';
import { TypeOrmModule } from '@nestjs/typeorm';
import { DaresModule } from '../../src/dares/dares.module';
import { Dare, DareState } from '../../src/entities/dare.entity';
import { Device, DeviceRole } from '../../src/entities/device.entity';
import { Session } from '../../src/entities/session.entity';

describe('DaresController (e2e)', () => {
  let app: INestApplication;
  let moduleFixture: TestingModule;

  beforeAll(async () => {
    moduleFixture = await Test.createTestingModule({
      imports: [
        TypeOrmModule.forRoot({
          type: 'postgres',
          host: process.env.DB_HOST || 'localhost',
          port: parseInt(process.env.DB_PORT || '5432'),
          username: process.env.DB_USERNAME || 'postgres',
          password: process.env.DB_PASSWORD || 'postgres',
          database: process.env.DB_NAME || 'dare_app_test',
          entities: [Session, Device, Dare],
          synchronize: true,
          dropSchema: true,
        }),
        DaresModule,
      ],
    }).compile();

    app = moduleFixture.createNestApplication();
    await app.init();

    // Setup test data
    const sessionRepo = moduleFixture.get('SessionRepository');
    const deviceRepo = moduleFixture.get('DeviceRepository');

    const session = await sessionRepo.save({
      id: 'test-session',
      darerFriendlyName: 'Darer',
      dareDoerFriendlyName: 'Doer',
    });

    await deviceRepo.save({
      id: 'darer-device',
      sessionId: session.id,
      role: DeviceRole.DARER,
      friendlyName: 'Darer Device',
    });

    await deviceRepo.save({
      id: 'doer-device',
      sessionId: session.id,
      role: DeviceRole.DOER,
      friendlyName: 'Doer Device',
    });
  });

  afterAll(async () => {
    await app.close();
  });

  describe('/dares (POST)', () => {
    it('should create dare with ACTIVE state for DARER', () => {
      return request(app.getHttpServer())
        .post('/dares')
        .set('x-device-id', 'darer-device')
        .send({
          sessionId: 'test-session',
          title: 'Test Dare',
          conditions: 'Do something fun',
          points: 10,
        })
        .expect(201)
        .expect((res) => {
          expect(res.body.state).toBe(DareState.ACTIVE);
          expect(res.body.title).toBe('Test Dare');
        });
    });

    it('should create dare with PROPOSED state for DOER', () => {
      return request(app.getHttpServer())
        .post('/dares')
        .set('x-device-id', 'doer-device')
        .send({
          sessionId: 'test-session',
          title: 'Proposed Dare',
          conditions: 'Let me do this',
          points: 15,
        })
        .expect(201)
        .expect((res) => {
          expect(res.body.state).toBe(DareState.PROPOSED);
          expect(res.body.proposerDeviceId).toBe('doer-device');
        });
    });

    it('should return 404 when device not found', () => {
      return request(app.getHttpServer())
        .post('/dares')
        .set('x-device-id', 'invalid-device')
        .send({
          sessionId: 'test-session',
          title: 'Test Dare',
          conditions: 'Do something',
          points: 10,
        })
        .expect(404);
    });
  });

  describe('/dares/session/:sessionId (GET)', () => {
    it('should return dares for session', () => {
      return request(app.getHttpServer())
        .get('/dares/session/test-session')
        .expect(200)
        .expect((res) => {
          expect(Array.isArray(res.body)).toBe(true);
          expect(res.body.length).toBeGreaterThan(0);
        });
    });

    it('should filter dares by state', () => {
      return request(app.getHttpServer())
        .get('/dares/session/test-session?state=ACTIVE')
        .expect(200)
        .expect((res) => {
          expect(Array.isArray(res.body)).toBe(true);
          res.body.forEach((dare) => {
            expect(dare.state).toBe(DareState.ACTIVE);
          });
        });
    });
  });

  describe('/dares/:id (PATCH)', () => {
    let proposedDareId: string;

    beforeAll(async () => {
      const response = await request(app.getHttpServer())
        .post('/dares')
        .set('x-device-id', 'doer-device')
        .send({
          sessionId: 'test-session',
          title: 'Dare to Approve',
          conditions: 'Something to approve',
          points: 20,
        });
      proposedDareId = response.body.id;
    });

    it('should allow DARER to approve proposed dare', () => {
      return request(app.getHttpServer())
        .patch(`/dares/${proposedDareId}`)
        .set('x-device-id', 'darer-device')
        .send({ state: DareState.ACTIVE })
        .expect(200)
        .expect((res) => {
          expect(res.body.state).toBe(DareState.ACTIVE);
        });
    });

    it('should allow DOER to complete active dare', () => {
      return request(app.getHttpServer())
        .patch(`/dares/${proposedDareId}`)
        .set('x-device-id', 'doer-device')
        .send({ state: DareState.COMPLETED })
        .expect(200)
        .expect((res) => {
          expect(res.body.state).toBe(DareState.COMPLETED);
        });
    });
  });
});
