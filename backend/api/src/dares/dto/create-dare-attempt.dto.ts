// ABOUTME: DTO for creating new dare attempts with validation
// ABOUTME: Validates dare attempt submission including dare ID and optional notes
import { IsString, IsUUID, IsOptional } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';

export class CreateDareAttemptDto {
  @ApiProperty({
    description: 'Dare this attempt belongs to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @IsUUID()
  dareId: string;

  @ApiProperty({
    description: 'Notes provided by the dare doer when submitting the attempt',
    example: 'I completed all 10 push-ups with proper form',
    required: false,
  })
  @IsString()
  @IsOptional()
  submissionNotes?: string;
}
