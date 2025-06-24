// ABOUTME: DTO for creating new dares with validation
// ABOUTME: Validates dare creation input including title, conditions and points
import {
  IsString,
  IsNotEmpty,
  IsInt,
  Min,
  IsOptional,
  IsUUID,
} from 'class-validator';

export class CreateDareDto {
  @IsUUID()
  sessionId: string;

  @IsString()
  @IsNotEmpty()
  title: string;

  @IsString()
  @IsNotEmpty()
  conditions: string;

  @IsInt()
  @Min(1)
  points: number;

  @IsString()
  @IsOptional()
  comments?: string;
}
