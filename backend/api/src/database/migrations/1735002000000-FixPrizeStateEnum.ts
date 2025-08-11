// ABOUTME: Migration to fix PrizeState enum values to match code
// ABOUTME: Renames ACTIVE->AVAILABLE and AWARDED->REDEEMED to match entity enum
import { MigrationInterface, QueryRunner } from 'typeorm';

export class FixPrizeStateEnum1735002000000 implements MigrationInterface {
  name = 'FixPrizeStateEnum1735002000000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    // Check if enum exists and has the expected values before renaming
    const enumValues = await queryRunner.query(`
      SELECT unnest(enum_range(NULL::"public"."prizes_state_enum")) as enum_value
    `);

    const currentValues = enumValues.map((row) => row.enum_value);

    // Only rename if the old values exist and new values don't
    if (
      currentValues.includes('ACTIVE') &&
      !currentValues.includes('AVAILABLE')
    ) {
      await queryRunner.query(`
        ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'ACTIVE' TO 'AVAILABLE'
      `);
    }

    if (
      currentValues.includes('AWARDED') &&
      !currentValues.includes('REDEEMED')
    ) {
      await queryRunner.query(`
        ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'AWARDED' TO 'REDEEMED'
      `);
    }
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
