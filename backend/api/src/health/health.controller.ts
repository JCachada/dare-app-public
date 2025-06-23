// ABOUTME: Health check controller for monitoring and readiness probes
// ABOUTME: Returns simple OK status to verify API is running
import { Controller, Get } from '@nestjs/common';

@Controller('health')
export class HealthController {
  @Get()
  getHealth() {
    return { ok: true };
  }
}
