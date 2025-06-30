// ABOUTME: Migration to add missing columns that failed in previous migration
// ABOUTME: Handles column additions safely with IF NOT EXISTS checks
import { MigrationInterface, QueryRunner } from 'typeorm';

export class FixMissingColumns1735007000000 implements MigrationInterface {
  name = 'FixMissingColumns1735007000000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    // Add missing pointsAwarded column to dares table if it doesn't exist
    await queryRunner.query(`
      DO $$
      BEGIN
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'dares' AND column_name = 'pointsAwarded') THEN
          ALTER TABLE "dares" ADD COLUMN "pointsAwarded" boolean NOT NULL DEFAULT false;
        END IF;
      END $$;
    `);

    // Rename title to name in prizes table if title exists and name doesn't
    await queryRunner.query(`
      DO $$
      BEGIN
        IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'prizes' AND column_name = 'title')
        AND NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'prizes' AND column_name = 'name') THEN
          ALTER TABLE "prizes" RENAME COLUMN "title" TO "name";
        END IF;
      END $$;
    `);

    // Fix prize enum values safely
    await queryRunner.query(`
      DO $$
      BEGIN
        -- Check if ACTIVE exists and AVAILABLE doesn't
        IF EXISTS (SELECT 1 FROM pg_enum e JOIN pg_type t ON e.enumtypid = t.oid WHERE t.typname = 'prizes_state_enum' AND e.enumlabel = 'ACTIVE')
        AND NOT EXISTS (SELECT 1 FROM pg_enum e JOIN pg_type t ON e.enumtypid = t.oid WHERE t.typname = 'prizes_state_enum' AND e.enumlabel = 'AVAILABLE') THEN
          ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'ACTIVE' TO 'AVAILABLE';
        END IF;

        -- Check if AWARDED exists and REDEEMED doesn't
        IF EXISTS (SELECT 1 FROM pg_enum e JOIN pg_type t ON e.enumtypid = t.oid WHERE t.typname = 'prizes_state_enum' AND e.enumlabel = 'AWARDED')
        AND NOT EXISTS (SELECT 1 FROM pg_enum e JOIN pg_type t ON e.enumtypid = t.oid WHERE t.typname = 'prizes_state_enum' AND e.enumlabel = 'REDEEMED') THEN
          ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'AWARDED' TO 'REDEEMED';
        END IF;
      END $$;
    `);
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    // Revert enum changes
    await queryRunner.query(`
      DO $$
      BEGIN
        IF EXISTS (SELECT 1 FROM pg_enum e JOIN pg_type t ON e.enumtypid = t.oid WHERE t.typname = 'prizes_state_enum' AND e.enumlabel = 'AVAILABLE') THEN
          ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'AVAILABLE' TO 'ACTIVE';
        END IF;
        IF EXISTS (SELECT 1 FROM pg_enum e JOIN pg_type t ON e.enumtypid = t.oid WHERE t.typname = 'prizes_state_enum' AND e.enumlabel = 'REDEEMED') THEN
          ALTER TYPE "public"."prizes_state_enum" RENAME VALUE 'REDEEMED' TO 'AWARDED';
        END IF;
      END $$;
    `);

    // Revert column rename
    await queryRunner.query(`
      DO $$
      BEGIN
        IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'prizes' AND column_name = 'name') THEN
          ALTER TABLE "prizes" RENAME COLUMN "name" TO "title";
        END IF;
      END $$;
    `);

    // Remove pointsAwarded column
    await queryRunner.query(`
      DO $$
      BEGIN
        IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'dares' AND column_name = 'pointsAwarded') THEN
          ALTER TABLE "dares" DROP COLUMN "pointsAwarded";
        END IF;
      END $$;
    `);
  }
}
