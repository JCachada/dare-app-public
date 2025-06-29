// ABOUTME: Migration to create dares table with state management
// ABOUTME: Defines dare lifecycle from proposed to completed/rejected
import { MigrationInterface, QueryRunner } from 'typeorm';

export class CreateDares1734998000000 implements MigrationInterface {
  name = 'CreateDares1734998000000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    await queryRunner.query(`
      CREATE TYPE "public"."dares_state_enum" AS ENUM('PROPOSED', 'ACTIVE', 'COMPLETED', 'REJECTED')
    `);

    await queryRunner.query(`
      CREATE TABLE "dares" (
        "id" uuid NOT NULL DEFAULT uuid_generate_v4(),
        "sessionId" uuid NOT NULL,
        "title" character varying NOT NULL,
        "conditions" text NOT NULL,
        "points" integer NOT NULL,
        "comments" text,
        "state" "public"."dares_state_enum" NOT NULL DEFAULT 'PROPOSED',
        "proposerDeviceId" uuid,
        "createdAt" TIMESTAMP NOT NULL DEFAULT now(),
        "updatedAt" TIMESTAMP NOT NULL DEFAULT now(),
        CONSTRAINT "PK_dares" PRIMARY KEY ("id")
      )
    `);

    await queryRunner.query(`
      ALTER TABLE "dares"
      ADD CONSTRAINT "FK_dares_sessions"
      FOREIGN KEY ("sessionId") REFERENCES "sessions"("id") ON DELETE CASCADE ON UPDATE NO ACTION
    `);

    await queryRunner.query(`
      ALTER TABLE "dares"
      ADD CONSTRAINT "FK_dares_proposer_device"
      FOREIGN KEY ("proposerDeviceId") REFERENCES "devices"("id") ON DELETE SET NULL ON UPDATE NO ACTION
    `);

    await queryRunner.query(`
      CREATE INDEX "IDX_dares_session" ON "dares" ("sessionId")
    `);

    await queryRunner.query(`
      CREATE INDEX "IDX_dares_state" ON "dares" ("state")
    `);
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    await queryRunner.query(`DROP INDEX "IDX_dares_state"`);
    await queryRunner.query(`DROP INDEX "IDX_dares_session"`);
    await queryRunner.query(
      `ALTER TABLE "dares" DROP CONSTRAINT "FK_dares_proposer_device"`,
    );
    await queryRunner.query(
      `ALTER TABLE "dares" DROP CONSTRAINT "FK_dares_sessions"`,
    );
    await queryRunner.query(`DROP TABLE "dares"`);
    await queryRunner.query(`DROP TYPE "public"."dares_state_enum"`);
  }
}
