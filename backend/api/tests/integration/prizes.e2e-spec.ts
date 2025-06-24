// ABOUTME: Integration tests for prizes API endpoints
// ABOUTME: Tests full request-response cycle with database interactions
import { Test, TestingModule } from '@nestjs/testing';
import { INestApplication } from '@nestjs/common';
import * as request from 'supertest';
import { TypeOrmModule } from '@nestjs/typeorm';
import { PrizesModule } from '../../src/prizes/prizes.module';
import { Prize, PrizeState } from '../../src/entities/prize.entity';
import { Device, DeviceRole } from '../../src/entities/device.entity';
import { Session } from '../../src/entities/session.entity';

describe('PrizesController (e2e)', () => {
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
          entities: [Session, Device, Prize],
          synchronize: true,
          dropSchema: true,
        }),
        PrizesModule,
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

  describe('/prizes (POST)', () => {
    it('should create prize with AVAILABLE state for DARER', () => {
      return request(app.getHttpServer())
        .post('/prizes')
        .set('x-device-id', 'darer-device')
        .send({
          sessionId: 'test-session',
          name: 'Test Prize',
          cost: 50,
          comments: 'A nice reward',
        })
        .expect(201)
        .expect((res) => {
          expect(res.body.state).toBe(PrizeState.AVAILABLE);
          expect(res.body.name).toBe('Test Prize');
        });
    });

    it('should create prize with PROPOSED state for DOER', () => {
      return request(app.getHttpServer())
        .post('/prizes')
        .set('x-device-id', 'doer-device')
        .send({
          sessionId: 'test-session',
          name: 'Proposed Prize',
          cost: 75,
          comments: 'I want this reward',
        })
        .expect(201)
        .expect((res) => {
          expect(res.body.state).toBe(PrizeState.PROPOSED);
          expect(res.body.proposerDeviceId).toBe('doer-device');
        });
    });

    it('should return 404 when device not found', () => {
      return request(app.getHttpServer())
        .post('/prizes')
        .set('x-device-id', 'invalid-device')
        .send({
          sessionId: 'test-session',
          name: 'Test Prize',
          cost: 50,
        })
        .expect(404);
    });
  });

  describe('/prizes/session/:sessionId (GET)', () => {
    it('should return prizes for session', () => {
      return request(app.getHttpServer())
        .get('/prizes/session/test-session')
        .expect(200)
        .expect((res) => {
          expect(Array.isArray(res.body)).toBe(true);
          expect(res.body.length).toBeGreaterThan(0);
        });
    });

    it('should filter prizes by state', () => {
      return request(app.getHttpServer())
        .get('/prizes/session/test-session?state=AVAILABLE')
        .expect(200)
        .expect((res) => {
          expect(Array.isArray(res.body)).toBe(true);
          res.body.forEach((prize) => {
            expect(prize.state).toBe(PrizeState.AVAILABLE);
          });
        });
    });
  });

  describe('/prizes/:id (PATCH)', () => {
    let proposedPrizeId: string;
    let availablePrizeId: string;

    beforeAll(async () => {
      const proposedResponse = await request(app.getHttpServer())
        .post('/prizes')
        .set('x-device-id', 'doer-device')
        .send({
          sessionId: 'test-session',
          name: 'Prize to Approve',
          cost: 100,
          comments: 'Please approve this',
        });
      proposedPrizeId = proposedResponse.body.id;

      const availableResponse = await request(app.getHttpServer())
        .post('/prizes')
        .set('x-device-id', 'darer-device')
        .send({
          sessionId: 'test-session',
          name: 'Prize to Redeem',
          cost: 30,
        });
      availablePrizeId = availableResponse.body.id;
    });

    it('should allow DARER to approve proposed prize', () => {
      return request(app.getHttpServer())
        .patch(`/prizes/${proposedPrizeId}`)
        .set('x-device-id', 'darer-device')
        .send({ state: PrizeState.AVAILABLE })
        .expect(200)
        .expect((res) => {
          expect(res.body.state).toBe(PrizeState.AVAILABLE);
        });
    });

    it('should allow DOER to redeem available prize', () => {
      return request(app.getHttpServer())
        .patch(`/prizes/${availablePrizeId}`)
        .set('x-device-id', 'doer-device')
        .send({ state: PrizeState.REDEEMED })
        .expect(200)
        .expect((res) => {
          expect(res.body.state).toBe(PrizeState.REDEEMED);
        });
    });
  });
});
