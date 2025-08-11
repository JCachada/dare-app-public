// ABOUTME: Migration to create prizes table with approval workflow
// ABOUTME: Supports prize suggestion, approval, and awarding system
import { MigrationInterface, QueryRunner } from 'typeorm';

export class CreatePrizes1735000000000 implements MigrationInterface {
  name = 'CreatePrizes1735000000000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    // Check if enum already exists before creating
    const enumExists = await queryRunner.query(`
      SELECT 1 FROM pg_type WHERE typname = 'prizes_state_enum'
    `);

    if (enumExists.length === 0) {
      await queryRunner.query(`
        CREATE TYPE "public"."prizes_state_enum" AS ENUM('PROPOSED', 'ACTIVE', 'AWARDED', 'REJECTED')
      `);
    }

    // Check if prizes table exists before creating
    const prizesExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.tables WHERE table_name = 'prizes'
    `);

    if (prizesExists.length === 0) {
      await queryRunner.query(`
        CREATE TABLE "prizes" (
        "id" uuid NOT NULL DEFAULT uuid_generate_v4(),
        "sessionId" uuid NOT NULL,
        "title" character varying NOT NULL,
        "description" text NOT NULL,
        "cost" integer NOT NULL,
        "comments" text,
        "state" "public"."prizes_state_enum" NOT NULL DEFAULT 'PROPOSED',
        "proposerDeviceId" uuid,
        "awardedToDeviceId" uuid,
        "createdAt" TIMESTAMP NOT NULL DEFAULT now(),
        "updatedAt" TIMESTAMP NOT NULL DEFAULT now(),
        CONSTRAINT "PK_prizes" PRIMARY KEY ("id")
      )
      `);
    }

    // Add foreign key constraints with existence checks
    const sessionsFkExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.table_constraints
      WHERE constraint_name = 'FK_prizes_sessions'
    `);

    if (sessionsFkExists.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "prizes"
        ADD CONSTRAINT "FK_prizes_sessions"
        FOREIGN KEY ("sessionId") REFERENCES "sessions"("id") ON DELETE CASCADE ON UPDATE NO ACTION
      `);
    }

    const proposerFkExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.table_constraints
      WHERE constraint_name = 'FK_prizes_proposer_device'
    `);

    if (proposerFkExists.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "prizes"
        ADD CONSTRAINT "FK_prizes_proposer_device"
        FOREIGN KEY ("proposerDeviceId") REFERENCES "devices"("id") ON DELETE SET NULL ON UPDATE NO ACTION
      `);
    }

    const awardedFkExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.table_constraints
      WHERE constraint_name = 'FK_prizes_awarded_device'
    `);

    if (awardedFkExists.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "prizes"
        ADD CONSTRAINT "FK_prizes_awarded_device"
        FOREIGN KEY ("awardedToDeviceId") REFERENCES "devices"("id") ON DELETE SET NULL ON UPDATE NO ACTION
      `);
    }

    // Add indexes with existence checks
    const sessionIndexExists = await queryRunner.query(`
      SELECT 1 FROM pg_indexes WHERE indexname = 'IDX_prizes_session'
    `);

    if (sessionIndexExists.length === 0) {
      await queryRunner.query(`
        CREATE INDEX "IDX_prizes_session" ON "prizes" ("sessionId")
      `);
    }

    const stateIndexExists = await queryRunner.query(`
      SELECT 1 FROM pg_indexes WHERE indexname = 'IDX_prizes_state'
    `);

    if (stateIndexExists.length === 0) {
      await queryRunner.query(`
        CREATE INDEX "IDX_prizes_state" ON "prizes" ("state")
      `);
    }
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    await queryRunner.query(`DROP INDEX "IDX_prizes_state"`);
    await queryRunner.query(`DROP INDEX "IDX_prizes_session"`);
    await queryRunner.query(
      `ALTER TABLE "prizes" DROP CONSTRAINT "FK_prizes_awarded_device"`,
    );
    await queryRunner.query(
      `ALTER TABLE "prizes" DROP CONSTRAINT "FK_prizes_proposer_device"`,
    );
    await queryRunner.query(
      `ALTER TABLE "prizes" DROP CONSTRAINT "FK_prizes_sessions"`,
    );
    await queryRunner.query(`DROP TABLE "prizes"`);
    await queryRunner.query(`DROP TYPE "public"."prizes_state_enum"`);
  }
}
