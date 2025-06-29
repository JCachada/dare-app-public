// ABOUTME: DTO for creating new prizes with validation
// ABOUTME: Validates prize creation input including name, cost and optional comments
import {
  IsString,
  IsNotEmpty,
  IsInt,
  Min,
  IsOptional,
  IsUUID,
} from 'class-validator';

export class CreatePrizeDto {
  @IsUUID()
  sessionId: string;

  @IsString()
  @IsNotEmpty()
  name: string;

  @IsString()
  @IsNotEmpty()
  description: string;

  @IsInt()
  @Min(1)
  cost: number;

  @IsString()
  @IsOptional()
  comments?: string;
}
