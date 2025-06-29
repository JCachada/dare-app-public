// ABOUTME: Migration to fix all table column mismatches with entities
// ABOUTME: Adds pointsAwarded to dares, renames title to name in prizes, fixes prize enums
import { MigrationInterface, QueryRunner } from 'typeorm';

export class FixAllTableColumns1735005000000 implements MigrationInterface {
  name = 'FixAllTableColumns1735005000000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    // Add missing pointsAwarded column to dares table
    await queryRunner.query(`
      ALTER TABLE "dares" ADD COLUMN "pointsAwarded" boolean NOT NULL DEFAULT false
    `);

    // Rename title to name in prizes table to match entity
    await queryRunner.query(`
      ALTER TABLE "prizes" RENAME COLUMN "title" TO "name"
    `);

    // Fix prize enum values to match entity
    await queryRunner.query(`
      ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'ACTIVE' TO 'AVAILABLE'
    `);

    await queryRunner.query(`
      ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'AWARDED' TO 'REDEEMED'
    `);
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    // Revert prize enum values
    await queryRunner.query(`
      ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'AVAILABLE' TO 'ACTIVE'
    `);

    await queryRunner.query(`
      ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'REDEEMED' TO 'AWARDED'
    `);

    // Rename name back to title in prizes table
    await queryRunner.query(`
      ALTER TABLE "prizes" RENAME COLUMN "name" TO "title"
    `);

    // Remove pointsAwarded column from dares table
    await queryRunner.query(`
      ALTER TABLE "dares" DROP COLUMN "pointsAwarded"
    `);
  }
}
