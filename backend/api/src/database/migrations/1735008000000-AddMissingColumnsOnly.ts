// ABOUTME: Migration to add only the missing columns without touching enums
// ABOUTME: Focuses on just the missing pointsAwarded and name columns
import { MigrationInterface, QueryRunner } from 'typeorm';

export class AddMissingColumnsOnly1735008000000 implements MigrationInterface {
  name = 'AddMissingColumnsOnly1735008000000';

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
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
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
