// ABOUTME: Migration to create audit_log table for tracking all state mutations
// ABOUTME: Creates comprehensive audit trail table with proper indexes
import { MigrationInterface, QueryRunner } from 'typeorm';

export class CreateAuditLogTable1735020000000 implements MigrationInterface {
  name = 'CreateAuditLogTable1735020000000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    // Check if table already exists
    const tableExists = await queryRunner.hasTable('audit_log');
    if (!tableExists) {
      // Create audit action enum if it doesn't exist
      await queryRunner.query(`
        DO $$ BEGIN
          CREATE TYPE audit_action_enum AS ENUM ('CREATE', 'UPDATE', 'DELETE', 'AWARD_POINTS', 'STATE_CHANGE');
        EXCEPTION
          WHEN duplicate_object THEN null;
        END $$;
      `);

      // Create audit_log table
      await queryRunner.query(`
        CREATE TABLE "audit_log" (
          "id" uuid NOT NULL DEFAULT uuid_generate_v4(),
          "sessionId" uuid NOT NULL,
          "deviceId" uuid,
          "entityType" character varying(50) NOT NULL,
          "entityId" uuid,
          "action" audit_action_enum NOT NULL,
          "oldValues" jsonb,
          "newValues" jsonb,
          "description" text,
          "userAgent" character varying(255),
          "ipAddress" inet,
          "createdAt" TIMESTAMP NOT NULL DEFAULT now(),
          CONSTRAINT "PK_audit_log" PRIMARY KEY ("id")
        )
      `);

      // Create indexes for better query performance
      await queryRunner.query(
        `CREATE INDEX "IDX_audit_log_sessionId" ON "audit_log" ("sessionId")`,
      );
      await queryRunner.query(
        `CREATE INDEX "IDX_audit_log_entityType" ON "audit_log" ("entityType")`,
      );
      await queryRunner.query(
        `CREATE INDEX "IDX_audit_log_createdAt" ON "audit_log" ("createdAt")`,
      );
    }
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    // Drop indexes
    await queryRunner.query(`DROP INDEX IF EXISTS "IDX_audit_log_createdAt"`);
    await queryRunner.query(`DROP INDEX IF EXISTS "IDX_audit_log_entityType"`);
    await queryRunner.query(`DROP INDEX IF EXISTS "IDX_audit_log_sessionId"`);

    // Drop table
    await queryRunner.query(`DROP TABLE IF EXISTS "audit_log"`);

    // Drop enum (only if no other tables use it)
    await queryRunner.query(`DROP TYPE IF EXISTS audit_action_enum`);
  }
}
