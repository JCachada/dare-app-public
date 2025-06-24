// ABOUTME: DTO for awarding points to a session for completing a dare
// ABOUTME: Validates that points are positive and within reasonable bounds
import { IsUUID, IsInt, Min, Max, IsOptional, IsString } from 'class-validator';

export class AwardPointsDto {
  @IsUUID()
  sessionId: string;

  @IsUUID()
  dareId: string;

  @IsInt()
  @Min(1)
  @Max(1000)
  points: number;

  @IsOptional()
  @IsString()
  description?: string;
}
