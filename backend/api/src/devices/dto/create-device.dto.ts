// ABOUTME: DTO for joining existing sessions with device registration
// ABOUTME: Validates input for device creation endpoint
import { IsEnum, IsNotEmpty, IsString, IsUUID } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';
import { DeviceRole } from '../../entities/device.entity';

export class CreateDeviceDto {
  @ApiProperty({
    description: 'Session to join',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @IsUUID()
  sessionId: string;

  @ApiProperty({
    description: 'Role of the device in the session',
    enum: DeviceRole,
    example: DeviceRole.DOER,
    enumName: 'DeviceRole',
  })
  @IsEnum(DeviceRole)
  role: DeviceRole;

  @ApiProperty({
    description: 'Human-readable name for the device',
    example: 'Johns iPhone',
    maxLength: 255,
  })
  @IsString()
  @IsNotEmpty()
  friendlyName: string;
}
