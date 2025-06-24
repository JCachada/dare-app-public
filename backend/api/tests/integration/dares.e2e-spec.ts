// ABOUTME: Integration tests for dares API endpoints
// ABOUTME: Tests full request-response cycle with database interactions
import { Test, TestingModule } from '@nestjs/testing';
import { INestApplication } from '@nestjs/common';
import * as request from 'supertest';
import { AppModule } from '../../src/app.module';
import { Dare, DareState } from '../../src/entities/dare.entity';
import { Device, DeviceRole } from '../../src/entities/device.entity';
import { Session } from '../../src/entities/session.entity';
import { getRepositoryToken } from '@nestjs/typeorm';

describe('DaresController (e2e)', () => {
  let app: INestApplication;
  let moduleFixture: TestingModule;

  beforeAll(async () => {
    moduleFixture = await Test.createTestingModule({
      imports: [AppModule],
    }).compile();

    app = moduleFixture.createNestApplication();
    await app.init();

    // Setup test data
    const sessionRepo = moduleFixture.get(getRepositoryToken(Session));
    const deviceRepo = moduleFixture.get(getRepositoryToken(Device));

    const session = await sessionRepo.save({
      id: '123e4567-e89b-12d3-a456-426614174000',
      darerFriendlyName: 'Darer',
      dareDoerFriendlyName: 'Doer',
      createdByDeviceId: '123e4567-e89b-12d3-a456-426614174001',
    });

    await deviceRepo.save({
      id: '123e4567-e89b-12d3-a456-426614174001',
      sessionId: session.id,
      role: DeviceRole.DARER,
      friendlyName: 'Darer Device',
    });

    await deviceRepo.save({
      id: '123e4567-e89b-12d3-a456-426614174002',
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
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
        .send({
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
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
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
        .send({
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
          title: 'Proposed Dare',
          conditions: 'Let me do this',
          points: 15,
        })
        .expect(201)
        .expect((res) => {
          expect(res.body.state).toBe(DareState.PROPOSED);
          expect(res.body.proposerDeviceId).toBe(
            '123e4567-e89b-12d3-a456-426614174002',
          );
        });
    });

    it('should return 404 when device not found', () => {
      return request(app.getHttpServer())
        .post('/dares')
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174999')
        .send({
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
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
        .get('/dares/session/123e4567-e89b-12d3-a456-426614174000')
        .expect(200)
        .expect((res) => {
          expect(Array.isArray(res.body)).toBe(true);
          expect(res.body.length).toBeGreaterThan(0);
        });
    });

    it('should filter dares by state', () => {
      return request(app.getHttpServer())
        .get('/dares/session/123e4567-e89b-12d3-a456-426614174000?state=ACTIVE')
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
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
        .send({
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
          title: 'Dare to Approve',
          conditions: 'Something to approve',
          points: 20,
        });
      proposedDareId = response.body.id;
    });

    it('should allow DARER to approve proposed dare', () => {
      return request(app.getHttpServer())
        .patch(`/dares/${proposedDareId}`)
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
        .send({ state: DareState.ACTIVE })
        .expect(200)
        .expect((res) => {
          expect(res.body.state).toBe(DareState.ACTIVE);
        });
    });

    it('should allow DOER to complete active dare', () => {
      return request(app.getHttpServer())
        .patch(`/dares/${proposedDareId}`)
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
        .send({ state: DareState.COMPLETED })
        .expect(200)
        .expect((res) => {
          expect(res.body.state).toBe(DareState.COMPLETED);
        });
    });
  });
});
