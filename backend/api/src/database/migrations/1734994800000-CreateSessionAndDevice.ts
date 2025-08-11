// ABOUTME: Initial migration to create sessions and devices tables
// ABOUTME: Sets up the core entities for session management and device pairing
import { MigrationInterface, QueryRunner } from 'typeorm';

export class CreateSessionAndDevice1734994800000 implements MigrationInterface {
  name = 'CreateSessionAndDevice1734994800000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    // Ensure UUID extension is available
    await queryRunner.query(`CREATE EXTENSION IF NOT EXISTS "uuid-ossp"`);

    // Check if enum already exists before creating
    const enumExists = await queryRunner.query(`
      SELECT 1 FROM pg_type WHERE typname = 'devices_role_enum'
    `);

    if (enumExists.length === 0) {
      await queryRunner.query(`
        CREATE TYPE "public"."devices_role_enum" AS ENUM('DARER', 'DOER')
      `);
    }

    // Check if sessions table exists before creating
    const sessionsExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.tables WHERE table_name = 'sessions'
    `);

    if (sessionsExists.length === 0) {
      await queryRunner.query(`
        CREATE TABLE "sessions" (
          "id" uuid NOT NULL DEFAULT uuid_generate_v4(),
          "createdAt" TIMESTAMP NOT NULL DEFAULT now(),
          "darerFriendlyName" character varying,
          "dareDoerFriendlyName" character varying,
          "createdByDeviceId" character varying NOT NULL,
          CONSTRAINT "PK_3238ef96f18b355b671619111bc" PRIMARY KEY ("id")
        )
      `);
    }

    // Check if devices table exists before creating
    const devicesExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.tables WHERE table_name = 'devices'
    `);

    if (devicesExists.length === 0) {
      await queryRunner.query(`
        CREATE TABLE "devices" (
          "id" uuid NOT NULL DEFAULT uuid_generate_v4(),
          "sessionId" uuid NOT NULL,
          "role" "public"."devices_role_enum" NOT NULL,
          "friendlyName" character varying NOT NULL,
          "lastSeenAt" TIMESTAMP NOT NULL DEFAULT now(),
          CONSTRAINT "PK_b1514758245c12daf43486dd1f0" PRIMARY KEY ("id")
        )
      `);
    }

    // Check if foreign key constraint exists before creating
    const fkExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.table_constraints
      WHERE constraint_name = 'FK_sessions_devices'
    `);

    if (fkExists.length === 0 && devicesExists.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "devices"
        ADD CONSTRAINT "FK_sessions_devices"
        FOREIGN KEY ("sessionId") REFERENCES "sessions"("id") ON DELETE NO ACTION ON UPDATE NO ACTION
      `);
    }

    // Check if index exists before creating
    const indexExists = await queryRunner.query(`
      SELECT 1 FROM pg_indexes WHERE indexname = 'IDX_session_role_unique'
    `);

    if (indexExists.length === 0 && devicesExists.length === 0) {
      await queryRunner.query(`
        CREATE UNIQUE INDEX "IDX_session_role_unique" ON "devices" ("sessionId", "role")
      `);
    }
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    await queryRunner.query(`DROP INDEX "IDX_session_role_unique"`);
    await queryRunner.query(
      `ALTER TABLE "devices" DROP CONSTRAINT "FK_sessions_devices"`,
    );
    await queryRunner.query(`DROP TABLE "devices"`);
    await queryRunner.query(`DROP TABLE "sessions"`);
    await queryRunner.query(`DROP TYPE "public"."devices_role_enum"`);
  }
}
