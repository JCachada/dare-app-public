// ABOUTME: Migration to add IN_REVIEW state to existing dare state enum
// ABOUTME: Enables submitted dares to be marked as awaiting review before completion
import { MigrationInterface, QueryRunner } from 'typeorm';

export class AddInReviewDareState1754870465000 implements MigrationInterface {
  name = 'AddInReviewDareState1754870465000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    // Add IN_REVIEW to the existing enum
    await queryRunner.query(`
      ALTER TYPE "public"."dares_state_enum" ADD VALUE 'IN_REVIEW'
    `);
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    // Note: PostgreSQL doesn't support removing enum values directly
    // This would require more complex operations in a real rollback scenario
    // For development, we'll recreate the enum without IN_REVIEW
    await queryRunner.query(`
      ALTER TABLE "dares" ALTER COLUMN "state" TYPE text
    `);
    await queryRunner.query(`
      DROP TYPE "public"."dares_state_enum"
    `);
    await queryRunner.query(`
      CREATE TYPE "public"."dares_state_enum" AS ENUM('PROPOSED', 'ACTIVE', 'COMPLETED', 'REJECTED')
    `);
    await queryRunner.query(`
      ALTER TABLE "dares" ALTER COLUMN "state" TYPE "public"."dares_state_enum" USING "state"::"public"."dares_state_enum"
    `);
  }
}
