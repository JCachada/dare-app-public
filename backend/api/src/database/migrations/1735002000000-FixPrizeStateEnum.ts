// ABOUTME: Migration to fix PrizeState enum values to match code
// ABOUTME: Renames ACTIVE->AVAILABLE and AWARDED->REDEEMED to match entity enum
import { MigrationInterface, QueryRunner } from 'typeorm';

export class FixPrizeStateEnum1735002000000 implements MigrationInterface {
  name = 'FixPrizeStateEnum1735002000000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    // Update existing enum values to match the code
    await queryRunner.query(`
      ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'ACTIVE' TO 'AVAILABLE'
    `);

    await queryRunner.query(`
      ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'AWARDED' TO 'REDEEMED'
    `);
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    // Revert the enum values
    await queryRunner.query(`
      ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'AVAILABLE' TO 'ACTIVE'
    `);

    await queryRunner.query(`
      ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'REDEEMED' TO 'AWARDED'
    `);
  }
}
