import {
  MigrationInterface,
  QueryRunner,
  Table,
  TableForeignKey,
} from 'typeorm';

export class CreatePointsTable1735010000000 implements MigrationInterface {
  public async up(queryRunner: QueryRunner): Promise<void> {
    // Check if points table exists before creating
    const pointsExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.tables WHERE table_name = 'points'
    `);

    if (pointsExists.length === 0) {
      await queryRunner.query(`
        CREATE TABLE "points" (
          "id" uuid NOT NULL DEFAULT uuid_generate_v4(),
          "sessionId" uuid NOT NULL UNIQUE,
          "currentTotal" integer NOT NULL DEFAULT 0,
          "createdAt" TIMESTAMP NOT NULL DEFAULT now(),
          "updatedAt" TIMESTAMP NOT NULL DEFAULT now(),
          CONSTRAINT "PK_points" PRIMARY KEY ("id")
        )
      `);
    }

    // Add foreign key with existence check
    const fkExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.table_constraints
      WHERE constraint_name = 'FK_points_sessions'
    `);

    if (fkExists.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "points"
        ADD CONSTRAINT "FK_points_sessions"
        FOREIGN KEY ("sessionId") REFERENCES "sessions"("id") ON DELETE CASCADE
      `);
    }
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    await queryRunner.dropTable('points');
  }
}
