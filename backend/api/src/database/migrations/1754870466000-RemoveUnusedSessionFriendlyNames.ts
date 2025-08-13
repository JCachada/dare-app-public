// ABOUTME: Migration to remove unused darerFriendlyName and dareDoerFriendlyName columns
// ABOUTME: These columns are redundant as friendly names are stored per device
import { MigrationInterface, QueryRunner } from 'typeorm';

export class RemoveUnusedSessionFriendlyNames1754870466000
  implements MigrationInterface
{
  name = 'RemoveUnusedSessionFriendlyNames1754870466000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    // Remove the unused friendly name columns from sessions table
    // These are redundant as each device has its own friendlyName
    await queryRunner.query(
      `ALTER TABLE "sessions" DROP COLUMN IF EXISTS "darerFriendlyName"`,
    );
    await queryRunner.query(
      `ALTER TABLE "sessions" DROP COLUMN IF EXISTS "dareDoerFriendlyName"`,
    );
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    // Restore the columns if needed for rollback
    await queryRunner.query(
      `ALTER TABLE "sessions" ADD COLUMN "darerFriendlyName" character varying`,
    );
    await queryRunner.query(
      `ALTER TABLE "sessions" ADD COLUMN "dareDoerFriendlyName" character varying`,
    );
  }
}
