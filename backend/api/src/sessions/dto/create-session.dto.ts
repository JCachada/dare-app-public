// ABOUTME: DTO for creating new sessions with role and friendly name
// ABOUTME: Validates input for session creation endpoint
import { IsEnum, IsNotEmpty, IsString } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';
import { DeviceRole } from '../../entities/device.entity';

export class CreateSessionDto {
  @ApiProperty({
    description: 'Role of the device creating the session',
    enum: DeviceRole,
    example: DeviceRole.DARER,
    enumName: 'DeviceRole',
  })
  @IsEnum(DeviceRole)
  role: DeviceRole;

  @ApiProperty({
    description: 'Friendly name for the device creating the session',
    example: 'Mom',
    maxLength: 255,
  })
  @IsString()
  @IsNotEmpty()
  friendlyName: string;
}
