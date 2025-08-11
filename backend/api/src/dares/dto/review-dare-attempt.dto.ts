// ABOUTME: DTO for reviewing dare attempts (approve/reject)
// ABOUTME: Validates darer's review decision and optional notes
import { IsEnum, IsString, IsOptional } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';
import { DareAttemptState } from '../../entities/dare-attempt.entity';

export class ReviewDareAttemptDto {
  @ApiProperty({
    description: 'New state for the dare attempt',
    enum: [DareAttemptState.APPROVED, DareAttemptState.REJECTED],
    example: DareAttemptState.APPROVED,
  })
  @IsEnum([DareAttemptState.APPROVED, DareAttemptState.REJECTED])
  state: DareAttemptState.APPROVED | DareAttemptState.REJECTED;

  @ApiProperty({
    description: 'Review notes provided by the darer',
    example: 'Great job! Form looked perfect.',
    required: false,
  })
  @IsString()
  @IsOptional()
  reviewNotes?: string;
}
