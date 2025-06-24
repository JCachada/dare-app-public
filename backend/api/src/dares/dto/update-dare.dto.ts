// ABOUTME: DTO for updating dare state and content
// ABOUTME: Allows state transitions and content modifications with validation
import { IsEnum, IsOptional, IsString, IsInt, Min } from 'class-validator';
import { DareState } from '../../entities/dare.entity';

export class UpdateDareDto {
  @IsOptional()
  @IsString()
  title?: string;

  @IsOptional()
  @IsString()
  conditions?: string;

  @IsOptional()
  @IsInt()
  @Min(1)
  points?: number;

  @IsOptional()
  @IsEnum(DareState)
  state?: DareState;

  @IsOptional()
  @IsString()
  comments?: string;
}
