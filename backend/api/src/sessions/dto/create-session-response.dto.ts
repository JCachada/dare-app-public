// ABOUTME: Response DTO for session creation endpoint
// ABOUTME: Defines the shape of the response when creating a new session
import { ApiProperty } from '@nestjs/swagger';
import { DeviceRole } from '../../entities/device.entity';

export class CreateSessionResponseDto {
  @ApiProperty({
    description: 'Unique identifier for the created session',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  sessionId: string;

  @ApiProperty({
    description: 'Unique identifier for the device that created the session',
    example: 'a1b2c3d4-5678-9abc-def0-123456789abc',
    format: 'uuid',
  })
  deviceId: string;

  @ApiProperty({
    description: 'Role of the device that created the session',
    enum: DeviceRole,
    example: DeviceRole.DARER,
  })
  role: DeviceRole;
}
