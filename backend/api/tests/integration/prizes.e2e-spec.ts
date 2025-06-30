// ABOUTME: Integration tests for prizes API endpoints
// ABOUTME: Tests full request-response cycle with database interactions
import { Test, TestingModule } from '@nestjs/testing';
import { INestApplication } from '@nestjs/common';
import * as request from 'supertest';
import { AppModule } from '../../src/app.module';
import { Prize, PrizeState } from '../../src/entities/prize.entity';
import { Device, DeviceRole } from '../../src/entities/device.entity';
import { Session } from '../../src/entities/session.entity';
import { getRepositoryToken } from '@nestjs/typeorm';

describe('PrizesController (e2e)', () => {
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

  describe('/prizes (POST)', () => {
    it('should create prize with AVAILABLE state for DARER', () => {
      return request(app.getHttpServer())
        .post('/prizes')
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
        .send({
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
          name: 'Test Prize',
          description: 'A valuable prize for testing',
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
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
        .send({
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
          name: 'Proposed Prize',
          description: 'A proposed prize description',
          cost: 75,
          comments: 'I want this reward',
        })
        .expect(201)
        .expect((res) => {
          expect(res.body.state).toBe(PrizeState.PROPOSED);
          expect(res.body.proposerDeviceId).toBe(
            '123e4567-e89b-12d3-a456-426614174002',
          );
        });
    });

    it('should return 404 when device not found', () => {
      return request(app.getHttpServer())
        .post('/prizes')
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174999')
        .send({
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
          name: 'Test Prize',
          description: 'Test prize for 404 case',
          cost: 50,
        })
        .expect(404);
    });
  });

  describe('/prizes/session/:sessionId (GET)', () => {
    it('should return prizes for session', () => {
      return request(app.getHttpServer())
        .get('/prizes/session/123e4567-e89b-12d3-a456-426614174000')
        .expect(200)
        .expect((res) => {
          expect(Array.isArray(res.body)).toBe(true);
          expect(res.body.length).toBeGreaterThan(0);
        });
    });

    it('should filter prizes by state', () => {
      return request(app.getHttpServer())
        .get(
          '/prizes/session/123e4567-e89b-12d3-a456-426614174000?state=AVAILABLE',
        )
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
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
        .send({
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
          name: 'Prize to Approve',
          description: 'A prize pending approval',
          cost: 100,
          comments: 'Please approve this',
        });
      proposedPrizeId = proposedResponse.body.id;

      const availableResponse = await request(app.getHttpServer())
        .post('/prizes')
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
        .send({
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
          name: 'Prize to Redeem',
          description: 'A prize ready for redemption',
          cost: 30,
        });
      availablePrizeId = availableResponse.body.id;
    });

    it('should allow DARER to approve proposed prize', () => {
      return request(app.getHttpServer())
        .patch(`/prizes/${proposedPrizeId}`)
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
        .send({ state: PrizeState.AVAILABLE })
        .expect(200)
        .expect((res) => {
          expect(res.body.state).toBe(PrizeState.AVAILABLE);
        });
    });

    it('should allow DOER to redeem available prize', () => {
      return request(app.getHttpServer())
        .patch(`/prizes/${availablePrizeId}`)
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
        .send({ state: PrizeState.REDEEMED })
        .expect(200)
        .expect((res) => {
          expect(res.body.state).toBe(PrizeState.REDEEMED);
        });
    });
  });
});
