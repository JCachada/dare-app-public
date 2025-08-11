// ABOUTME: Integration tests for dares API endpoints
// ABOUTME: Tests full request-response cycle with database interactions
import { Test, TestingModule } from '@nestjs/testing';
import { INestApplication } from '@nestjs/common';
import * as request from 'supertest';
import { AppModule } from '../../src/app.module';
import { Dare, DareState } from '../../src/entities/dare.entity';
import {
  DareAttempt,
  DareAttemptState,
} from '../../src/entities/dare-attempt.entity';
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

  describe('Repeatable Dare Functionality', () => {
    let repeatableDareId: string;

    beforeAll(async () => {
      // Create a repeatable dare for testing
      const response = await request(app.getHttpServer())
        .post('/dares')
        .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
        .send({
          sessionId: '123e4567-e89b-12d3-a456-426614174000',
          title: 'Repeatable Test Dare',
          conditions: 'Do push-ups',
          points: 25,
          isRepeatable: true,
        });
      repeatableDareId = response.body.id;
    });

    describe('/dares (POST) - Creating repeatable dares', () => {
      it('should create repeatable dare when isRepeatable is true', () => {
        return request(app.getHttpServer())
          .post('/dares')
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
          .send({
            sessionId: '123e4567-e89b-12d3-a456-426614174000',
            title: 'Another Repeatable Dare',
            conditions: 'Daily exercise',
            points: 15,
            isRepeatable: true,
          })
          .expect(201)
          .expect((res) => {
            expect(res.body.isRepeatable).toBe(true);
            expect(res.body.state).toBe(DareState.ACTIVE);
          });
      });

      it('should prevent direct completion of repeatable dare', async () => {
        return request(app.getHttpServer())
          .patch(`/dares/${repeatableDareId}`)
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
          .send({ state: DareState.COMPLETED })
          .expect(400)
          .expect((res) => {
            expect(res.body.message).toContain(
              'Repeatable dares cannot be marked as completed directly',
            );
          });
      });
    });

    describe('/dares/attempts (POST) - Creating dare attempts', () => {
      it('should successfully create dare attempt for repeatable dare', () => {
        return request(app.getHttpServer())
          .post('/dares/attempts')
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
          .send({
            dareId: repeatableDareId,
            submissionNotes: 'Completed 20 push-ups with great form!',
          })
          .expect(201)
          .expect((res) => {
            expect(res.body.dareId).toBe(repeatableDareId);
            expect(res.body.state).toBe(DareAttemptState.PENDING);
            expect(res.body.submissionNotes).toBe(
              'Completed 20 push-ups with great form!',
            );
          });
      });

      it('should prevent DARER from creating attempts', () => {
        return request(app.getHttpServer())
          .post('/dares/attempts')
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
          .send({
            dareId: repeatableDareId,
            submissionNotes: 'Testing as darer',
          })
          .expect(403)
          .expect((res) => {
            expect(res.body.message).toContain(
              'Only Dare Doers can submit attempts',
            );
          });
      });

      it('should prevent creating attempt for non-repeatable dare', async () => {
        // Create a non-repeatable dare
        const nonRepeatableResponse = await request(app.getHttpServer())
          .post('/dares')
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
          .send({
            sessionId: '123e4567-e89b-12d3-a456-426614174000',
            title: 'Non-Repeatable Dare',
            conditions: 'One-time task',
            points: 30,
            isRepeatable: false,
          });

        return request(app.getHttpServer())
          .post('/dares/attempts')
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
          .send({
            dareId: nonRepeatableResponse.body.id,
            submissionNotes: 'Should fail',
          })
          .expect(400)
          .expect((res) => {
            expect(res.body.message).toContain('This dare is not repeatable');
          });
      });

      it('should return 404 when device not found', () => {
        return request(app.getHttpServer())
          .post('/dares/attempts')
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174999')
          .send({
            dareId: repeatableDareId,
            submissionNotes: 'With invalid device',
          })
          .expect(404);
      });
    });

    describe('/dares/attempts/:id/review (PATCH) - Reviewing dare attempts', () => {
      let attemptId: string;

      beforeEach(async () => {
        // Create a fresh attempt for each test
        const response = await request(app.getHttpServer())
          .post('/dares/attempts')
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
          .send({
            dareId: repeatableDareId,
            submissionNotes: 'Fresh attempt for review testing',
          });
        attemptId = response.body.id;
      });

      it('should successfully approve dare attempt', () => {
        return request(app.getHttpServer())
          .patch(`/dares/attempts/${attemptId}/review`)
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
          .send({
            state: DareAttemptState.APPROVED,
            reviewNotes: 'Excellent work!',
          })
          .expect(200)
          .expect((res) => {
            expect(res.body.state).toBe(DareAttemptState.APPROVED);
            expect(res.body.reviewNotes).toBe('Excellent work!');
          });
      });

      it('should successfully reject dare attempt', () => {
        return request(app.getHttpServer())
          .patch(`/dares/attempts/${attemptId}/review`)
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
          .send({
            state: DareAttemptState.REJECTED,
            reviewNotes: 'Please improve your form',
          })
          .expect(200)
          .expect((res) => {
            expect(res.body.state).toBe(DareAttemptState.REJECTED);
            expect(res.body.reviewNotes).toBe('Please improve your form');
          });
      });

      it('should prevent DOER from reviewing attempts', () => {
        return request(app.getHttpServer())
          .patch(`/dares/attempts/${attemptId}/review`)
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
          .send({
            state: DareAttemptState.APPROVED,
            reviewNotes: 'Self-approval attempt',
          })
          .expect(403)
          .expect((res) => {
            expect(res.body.message).toContain(
              'Only Darers can review attempts',
            );
          });
      });

      it('should prevent reviewing already reviewed attempt', async () => {
        // First review
        await request(app.getHttpServer())
          .patch(`/dares/attempts/${attemptId}/review`)
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
          .send({
            state: DareAttemptState.APPROVED,
            reviewNotes: 'First review',
          });

        // Attempt second review
        return request(app.getHttpServer())
          .patch(`/dares/attempts/${attemptId}/review`)
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
          .send({
            state: DareAttemptState.REJECTED,
            reviewNotes: 'Second review attempt',
          })
          .expect(400)
          .expect((res) => {
            expect(res.body.message).toContain(
              'Attempt has already been reviewed',
            );
          });
      });

      it('should return 404 when attempt not found', () => {
        return request(app.getHttpServer())
          .patch('/dares/attempts/123e4567-e89b-12d3-a456-426614174999/review')
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
          .send({
            state: DareAttemptState.APPROVED,
            reviewNotes: 'Review for non-existent attempt',
          })
          .expect(404);
      });
    });

    describe('/dares/attempts/session/:sessionId (GET) - Getting attempts by session', () => {
      beforeAll(async () => {
        // Create some attempts with different states
        const attempt1Response = await request(app.getHttpServer())
          .post('/dares/attempts')
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
          .send({
            dareId: repeatableDareId,
            submissionNotes: 'Attempt 1',
          });

        const attempt2Response = await request(app.getHttpServer())
          .post('/dares/attempts')
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174002')
          .send({
            dareId: repeatableDareId,
            submissionNotes: 'Attempt 2',
          });

        // Approve one attempt
        await request(app.getHttpServer())
          .patch(`/dares/attempts/${attempt1Response.body.id}/review`)
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
          .send({
            state: DareAttemptState.APPROVED,
            reviewNotes: 'Good job',
          });

        // Reject another attempt
        await request(app.getHttpServer())
          .patch(`/dares/attempts/${attempt2Response.body.id}/review`)
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
          .send({
            state: DareAttemptState.REJECTED,
            reviewNotes: 'Try again',
          });
      });

      it('should return all attempts for session', () => {
        return request(app.getHttpServer())
          .get('/dares/attempts/session/123e4567-e89b-12d3-a456-426614174000')
          .expect(200)
          .expect((res) => {
            expect(Array.isArray(res.body)).toBe(true);
            expect(res.body.length).toBeGreaterThan(0);
            res.body.forEach((attempt) => {
              expect(attempt.sessionId).toBe(
                '123e4567-e89b-12d3-a456-426614174000',
              );
              expect(attempt).toHaveProperty('dare');
            });
          });
      });

      it('should filter attempts by state', () => {
        return request(app.getHttpServer())
          .get(
            '/dares/attempts/session/123e4567-e89b-12d3-a456-426614174000?state=APPROVED',
          )
          .expect(200)
          .expect((res) => {
            expect(Array.isArray(res.body)).toBe(true);
            res.body.forEach((attempt) => {
              expect(attempt.state).toBe(DareAttemptState.APPROVED);
            });
          });
      });
    });

    describe('/dares/:dareId/attempts (GET) - Getting attempts by dare', () => {
      it('should return all attempts for specific dare', () => {
        return request(app.getHttpServer())
          .get(`/dares/${repeatableDareId}/attempts`)
          .expect(200)
          .expect((res) => {
            expect(Array.isArray(res.body)).toBe(true);
            expect(res.body.length).toBeGreaterThan(0);
            res.body.forEach((attempt) => {
              expect(attempt.dareId).toBe(repeatableDareId);
            });
          });
      });

      it('should return empty array for dare with no attempts', async () => {
        const newDareResponse = await request(app.getHttpServer())
          .post('/dares')
          .set('x-device-id', '123e4567-e89b-12d3-a456-426614174001')
          .send({
            sessionId: '123e4567-e89b-12d3-a456-426614174000',
            title: 'Dare With No Attempts',
            conditions: 'Something new',
            points: 10,
            isRepeatable: true,
          });

        return request(app.getHttpServer())
          .get(`/dares/${newDareResponse.body.id}/attempts`)
          .expect(200)
          .expect((res) => {
            expect(Array.isArray(res.body)).toBe(true);
            expect(res.body.length).toBe(0);
          });
      });
    });
  });
});
