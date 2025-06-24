// ABOUTME: Integration tests for points endpoints testing full award flow
// ABOUTME: Tests E2E flow from dare completion to points awarding with database
import { Test, TestingModule } from '@nestjs/testing';
import { INestApplication } from '@nestjs/common';
import * as request from 'supertest';
import { getRepositoryToken } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { AppModule } from '../../src/app.module';
import { Session } from '../../src/entities/session.entity';
import { Device, DeviceRole } from '../../src/entities/device.entity';
import { Dare, DareState } from '../../src/entities/dare.entity';
import { Prize } from '../../src/entities/prize.entity';
import { Points } from '../../src/entities/points.entity';
import { AuditLog, AuditAction } from '../../src/entities/audit-log.entity';

describe('Points (e2e)', () => {
  let app: INestApplication;
  let sessionRepository: Repository<Session>;
  let deviceRepository: Repository<Device>;
  let dareRepository: Repository<Dare>;
  let prizeRepository: Repository<Prize>;
  let pointsRepository: Repository<Points>;
  let auditLogRepository: Repository<AuditLog>;

  beforeEach(async () => {
    const moduleFixture: TestingModule = await Test.createTestingModule({
      imports: [AppModule],
    }).compile();

    app = moduleFixture.createNestApplication();
    await app.init();

    sessionRepository = moduleFixture.get<Repository<Session>>(
      getRepositoryToken(Session),
    );
    deviceRepository = moduleFixture.get<Repository<Device>>(
      getRepositoryToken(Device),
    );
    dareRepository = moduleFixture.get<Repository<Dare>>(
      getRepositoryToken(Dare),
    );
    prizeRepository = moduleFixture.get<Repository<Prize>>(
      getRepositoryToken(Prize),
    );
    pointsRepository = moduleFixture.get<Repository<Points>>(
      getRepositoryToken(Points),
    );
    auditLogRepository = moduleFixture.get<Repository<AuditLog>>(
      getRepositoryToken(AuditLog),
    );

    // Clean up - clear all data
    await auditLogRepository.query('DELETE FROM audit_log');
    await pointsRepository.query('DELETE FROM points');
    await dareRepository.query('DELETE FROM dares');
    await prizeRepository.query('DELETE FROM prizes');
    await deviceRepository.query('DELETE FROM devices');
    await sessionRepository.query('DELETE FROM sessions');
  });

  afterAll(async () => {
    await app.close();
  });

  describe('/api/v1/points (POST)', () => {
    it('should award points for completed dare', async () => {
      // Setup session and devices
      const session = await sessionRepository.save({
        darerFriendlyName: 'Alice',
        dareDoerFriendlyName: 'Bob',
        createdByDeviceId: 'device-1',
      });

      const darerDevice = await deviceRepository.save({
        sessionId: session.id,
        role: DeviceRole.DARER,
        friendlyName: 'Alice Device',
      });

      const doerDevice = await deviceRepository.save({
        sessionId: session.id,
        role: DeviceRole.DOER,
        friendlyName: 'Bob Device',
      });

      // Create completed dare
      const dare = await dareRepository.save({
        sessionId: session.id,
        title: 'Test Dare',
        conditions: 'Do something fun',
        points: 50,
        state: DareState.COMPLETED,
        pointsAwarded: false,
      });

      const awardPointsDto = {
        sessionId: session.id,
        dareId: dare.id,
        points: 50,
        description: 'Great job!',
      };

      const response = await request(app.getHttpServer())
        .post('/api/v1/points/award')
        .set('x-device-id', darerDevice.id)
        .send(awardPointsDto)
        .expect(201);

      expect(response.body.currentTotal).toBe(50);

      // Verify dare is marked as points awarded
      const updatedDare = await dareRepository.findOne({
        where: { id: dare.id },
      });
      expect(updatedDare?.pointsAwarded).toBe(true);

      // Verify audit log entry was created
      const auditEntries = await auditLogRepository.find({
        where: { sessionId: session.id },
      });
      expect(auditEntries).toHaveLength(1);
      expect(auditEntries[0].action).toBe('AWARD_POINTS');
    });

    it('should reject award from DOER device', async () => {
      const session = await sessionRepository.save({
        darerFriendlyName: 'Alice',
        dareDoerFriendlyName: 'Bob',
        createdByDeviceId: 'device-1',
      });

      const doerDevice = await deviceRepository.save({
        sessionId: session.id,
        role: DeviceRole.DOER,
        friendlyName: 'Bob Device',
      });

      const dare = await dareRepository.save({
        sessionId: session.id,
        title: 'Test Dare',
        conditions: 'Do something fun',
        points: 50,
        state: DareState.COMPLETED,
        pointsAwarded: false,
      });

      const awardPointsDto = {
        sessionId: session.id,
        dareId: dare.id,
        points: 50,
      };

      await request(app.getHttpServer())
        .post('/api/v1/points/award')
        .set('x-device-id', doerDevice.id)
        .send(awardPointsDto)
        .expect(400);
    });

    it('should reject awarding points for non-completed dare', async () => {
      const session = await sessionRepository.save({
        darerFriendlyName: 'Alice',
        dareDoerFriendlyName: 'Bob',
        createdByDeviceId: 'device-1',
      });

      const darerDevice = await deviceRepository.save({
        sessionId: session.id,
        role: DeviceRole.DARER,
        friendlyName: 'Alice Device',
      });

      const dare = await dareRepository.save({
        sessionId: session.id,
        title: 'Test Dare',
        conditions: 'Do something fun',
        points: 50,
        state: DareState.ACTIVE,
        pointsAwarded: false,
      });

      const awardPointsDto = {
        sessionId: session.id,
        dareId: dare.id,
        points: 50,
      };

      await request(app.getHttpServer())
        .post('/api/v1/points/award')
        .set('x-device-id', darerDevice.id)
        .send(awardPointsDto)
        .expect(400);
    });

    it('should reject double awarding points', async () => {
      const session = await sessionRepository.save({
        darerFriendlyName: 'Alice',
        dareDoerFriendlyName: 'Bob',
        createdByDeviceId: 'device-1',
      });

      const darerDevice = await deviceRepository.save({
        sessionId: session.id,
        role: DeviceRole.DARER,
        friendlyName: 'Alice Device',
      });

      const dare = await dareRepository.save({
        sessionId: session.id,
        title: 'Test Dare',
        conditions: 'Do something fun',
        points: 50,
        state: DareState.COMPLETED,
        pointsAwarded: true,
      });

      const awardPointsDto = {
        sessionId: session.id,
        dareId: dare.id,
        points: 50,
      };

      await request(app.getHttpServer())
        .post('/api/v1/points/award')
        .set('x-device-id', darerDevice.id)
        .send(awardPointsDto)
        .expect(400);
    });

    it('should accumulate points across multiple awards', async () => {
      const session = await sessionRepository.save({
        darerFriendlyName: 'Alice',
        dareDoerFriendlyName: 'Bob',
        createdByDeviceId: 'device-1',
      });

      const darerDevice = await deviceRepository.save({
        sessionId: session.id,
        role: DeviceRole.DARER,
        friendlyName: 'Alice Device',
      });

      // Create initial points
      await pointsRepository.save({
        sessionId: session.id,
        currentTotal: 100,
      });

      const dare = await dareRepository.save({
        sessionId: session.id,
        title: 'Test Dare',
        conditions: 'Do something fun',
        points: 50,
        state: DareState.COMPLETED,
        pointsAwarded: false,
      });

      const awardPointsDto = {
        sessionId: session.id,
        dareId: dare.id,
        points: 50,
      };

      const response = await request(app.getHttpServer())
        .post('/api/v1/points/award')
        .set('x-device-id', darerDevice.id)
        .send(awardPointsDto)
        .expect(201);

      expect(response.body.currentTotal).toBe(150);
    });
  });

  describe('/api/v1/points/:sessionId (GET)', () => {
    it('should return current points for session', async () => {
      const session = await sessionRepository.save({
        darerFriendlyName: 'Alice',
        dareDoerFriendlyName: 'Bob',
        createdByDeviceId: 'device-1',
      });

      await pointsRepository.save({
        sessionId: session.id,
        currentTotal: 150,
      });

      const response = await request(app.getHttpServer())
        .get(`/api/v1/points/${session.id}`)
        .expect(200);

      expect(response.body.currentTotal).toBe(150);
    });

    it('should create and return zero points if none exist', async () => {
      const session = await sessionRepository.save({
        darerFriendlyName: 'Alice',
        dareDoerFriendlyName: 'Bob',
        createdByDeviceId: 'device-1',
      });

      const response = await request(app.getHttpServer())
        .get(`/api/v1/points/${session.id}`)
        .expect(200);

      expect(response.body.currentTotal).toBe(0);

      // Verify points record was created
      const points = await pointsRepository.findOne({
        where: { sessionId: session.id },
      });
      expect(points).toBeTruthy();
      expect(points?.currentTotal).toBe(0);
    });
  });

  describe('/api/v1/points/:sessionId/audit (GET)', () => {
    it('should return audit log for session', async () => {
      const session = await sessionRepository.save({
        darerFriendlyName: 'Alice',
        dareDoerFriendlyName: 'Bob',
        createdByDeviceId: 'device-1',
      });

      await auditLogRepository.save({
        sessionId: session.id,
        entityType: 'Points',
        action: AuditAction.AWARD_POINTS,
        description: 'Test audit entry',
      });

      const response = await request(app.getHttpServer())
        .get(`/api/v1/points/${session.id}/audit`)
        .expect(200);

      expect(response.body).toHaveLength(1);
      expect(response.body[0].entityType).toBe('Points');
      expect(response.body[0].action).toBe('AWARD_POINTS');
    });
  });
});
