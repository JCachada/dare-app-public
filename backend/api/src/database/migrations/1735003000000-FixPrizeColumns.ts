// ABOUTME: Migration to fix prize columns to match entity definition
// ABOUTME: Renames title->name, removes description, removes awardedToDeviceId
import { MigrationInterface, QueryRunner } from 'typeorm';

export class FixPrizeColumns1735003000000 implements MigrationInterface {
  name = 'FixPrizeColumns1735003000000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    // Drop foreign key constraint first
    await queryRunner.query(`
      ALTER TABLE "prizes" DROP CONSTRAINT IF EXISTS "FK_prizes_awarded_device"
    `);

    // Remove the awardedToDeviceId column that doesn't exist in entity
    await queryRunner.query(`
      ALTER TABLE "prizes" DROP COLUMN IF EXISTS "awardedToDeviceId"
    `);

    // Rename title to name to match entity
    await queryRunner.query(`
      ALTER TABLE "prizes" RENAME COLUMN "title" TO "name"
    `);

    // Remove description column that doesn't exist in entity
    await queryRunner.query(`
      ALTER TABLE "prizes" DROP COLUMN IF EXISTS "description"
    `);
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    // Add back description column
    await queryRunner.query(`
      ALTER TABLE "prizes" ADD COLUMN "description" text NOT NULL DEFAULT ''
    `);

    // Rename name back to title
    await queryRunner.query(`
      ALTER TABLE "prizes" RENAME COLUMN "name" TO "title"
    `);

    // Add back awardedToDeviceId column
    await queryRunner.query(`
      ALTER TABLE "prizes" ADD COLUMN "awardedToDeviceId" uuid
    `);

    // Add back foreign key constraint
    await queryRunner.query(`
      ALTER TABLE "prizes"
      ADD CONSTRAINT "FK_prizes_awarded_device"
      FOREIGN KEY ("awardedToDeviceId") REFERENCES "devices"("id") ON DELETE SET NULL ON UPDATE NO ACTION
    `);
  }
}
