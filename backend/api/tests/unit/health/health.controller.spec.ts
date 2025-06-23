// ABOUTME: Unit tests for health controller
// ABOUTME: Ensures health endpoint returns correct response
import { Test, TestingModule } from '@nestjs/testing';
import { HealthController } from '../../../src/health/health.controller';

describe('HealthController', () => {
  let controller: HealthController;

  beforeEach(async () => {
    const module: TestingModule = await Test.createTestingModule({
      controllers: [HealthController],
    }).compile();

    controller = module.get<HealthController>(HealthController);
  });

  it('should be defined', () => {
    expect(controller).toBeDefined();
  });

  it('should return health status', () => {
    const result = controller.getHealth();
    expect(result).toEqual({ ok: true });
  });
});
