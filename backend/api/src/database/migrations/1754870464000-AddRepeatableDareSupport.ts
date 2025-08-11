// ABOUTME: Migration to add repeatable dare functionality
// ABOUTME: Adds isRepeatable field to dares and creates dare_attempts table
import { MigrationInterface, QueryRunner } from 'typeorm';

export class AddRepeatableDareSupport1754870464000
  implements MigrationInterface
{
  name = 'AddRepeatableDareSupport1754870464000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    // Add isRepeatable column to dares table (check if it doesn't already exist)
    const result = await queryRunner.query(`
      SELECT column_name
      FROM information_schema.columns
      WHERE table_name='dares' AND column_name='isRepeatable'
    `);

    if (result.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "dares"
        ADD COLUMN "isRepeatable" boolean NOT NULL DEFAULT false
      `);
    }

    // Check if dare_attempts table exists before creating
    const dareAttemptsExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.tables WHERE table_name = 'dare_attempts'
    `);

    if (dareAttemptsExists.length === 0) {
      await queryRunner.query(`
        CREATE TABLE "dare_attempts" (
          "id" uuid NOT NULL DEFAULT uuid_generate_v4(),
          "dareId" uuid NOT NULL,
          "sessionId" uuid NOT NULL,
          "deviceId" uuid NOT NULL,
          "state" character varying NOT NULL DEFAULT 'PENDING',
          "submissionNotes" text,
          "reviewNotes" text,
          "createdAt" TIMESTAMP NOT NULL DEFAULT now(),
          "updatedAt" TIMESTAMP NOT NULL DEFAULT now(),
          CONSTRAINT "PK_dare_attempts" PRIMARY KEY ("id")
        )
      `);
    }

    // Add foreign key constraints with existence checks
    const dareFkExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.table_constraints
      WHERE constraint_name = 'FK_dare_attempts_dare'
    `);

    if (dareFkExists.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "dare_attempts"
        ADD CONSTRAINT "FK_dare_attempts_dare"
        FOREIGN KEY ("dareId") REFERENCES "dares"("id") ON DELETE CASCADE
      `);
    }

    const sessionFkExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.table_constraints
      WHERE constraint_name = 'FK_dare_attempts_session'
    `);

    if (sessionFkExists.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "dare_attempts"
        ADD CONSTRAINT "FK_dare_attempts_session"
        FOREIGN KEY ("sessionId") REFERENCES "sessions"("id") ON DELETE CASCADE
      `);
    }

    // Create indexes for performance with existence checks
    const dareIndexExists = await queryRunner.query(`
      SELECT 1 FROM pg_indexes WHERE indexname = 'IDX_dare_attempts_dare_id'
    `);

    if (dareIndexExists.length === 0) {
      await queryRunner.query(`
        CREATE INDEX "IDX_dare_attempts_dare_id" ON "dare_attempts" ("dareId")
      `);
    }

    const sessionIndexExists = await queryRunner.query(`
      SELECT 1 FROM pg_indexes WHERE indexname = 'IDX_dare_attempts_session_id'
    `);

    if (sessionIndexExists.length === 0) {
      await queryRunner.query(`
        CREATE INDEX "IDX_dare_attempts_session_id" ON "dare_attempts" ("sessionId")
      `);
    }

    const deviceIndexExists = await queryRunner.query(`
      SELECT 1 FROM pg_indexes WHERE indexname = 'IDX_dare_attempts_device_id'
    `);

    if (deviceIndexExists.length === 0) {
      await queryRunner.query(`
        CREATE INDEX "IDX_dare_attempts_device_id" ON "dare_attempts" ("deviceId")
      `);
    }
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    // Drop indexes
    await queryRunner.query(`DROP INDEX "IDX_dare_attempts_device_id"`);
    await queryRunner.query(`DROP INDEX "IDX_dare_attempts_session_id"`);
    await queryRunner.query(`DROP INDEX "IDX_dare_attempts_dare_id"`);

    // Drop foreign key constraints
    await queryRunner.query(`
      ALTER TABLE "dare_attempts"
      DROP CONSTRAINT "FK_dare_attempts_session"
    `);

    await queryRunner.query(`
      ALTER TABLE "dare_attempts"
      DROP CONSTRAINT "FK_dare_attempts_dare"
    `);

    // Drop dare_attempts table
    await queryRunner.query(`DROP TABLE "dare_attempts"`);

    // Remove isRepeatable column from dares
    await queryRunner.query(`ALTER TABLE "dares" DROP COLUMN "isRepeatable"`);
  }
}
