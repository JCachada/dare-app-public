// ABOUTME: DTO for joining existing sessions with device registration
// ABOUTME: Validates input for device creation endpoint
import { IsEnum, IsNotEmpty, IsString, IsUUID } from 'class-validator';
import { DeviceRole } from '../../entities/device.entity';

export class CreateDeviceDto {
  @IsUUID()
  sessionId: string;

  @IsEnum(DeviceRole)
  role: DeviceRole;

  @IsString()
  @IsNotEmpty()
  friendlyName: string;
}
