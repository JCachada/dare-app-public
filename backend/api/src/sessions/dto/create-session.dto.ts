// ABOUTME: DTO for creating new sessions with role and friendly name
// ABOUTME: Validates input for session creation endpoint
import { IsEnum, IsNotEmpty, IsString } from 'class-validator';
import { DeviceRole } from '../../entities/device.entity';

export class CreateSessionDto {
  @IsEnum(DeviceRole)
  role: DeviceRole;

  @IsString()
  @IsNotEmpty()
  friendlyName: string;
}
