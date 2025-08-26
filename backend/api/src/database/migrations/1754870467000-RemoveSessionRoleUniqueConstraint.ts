// ABOUTME: Database migration to remove unique constraint on session+role combination
// ABOUTME: Allows multiple devices to have the same role within a session
import { MigrationInterface, QueryRunner } from 'typeorm';

export class RemoveSessionRoleUniqueConstraint1754870467000 implements MigrationInterface {
  name = 'RemoveSessionRoleUniqueConstraint1754870467000';

  public async up(queryRunner: QueryRunner): Promise<void> {
    // Remove the unique constraint that prevents multiple devices with same role in a session
    const indexExists = await queryRunner.query(`
      SELECT 1 FROM pg_indexes WHERE indexname = 'IDX_session_role_unique'
    `);
    
    if (indexExists.length > 0) {
      await queryRunner.query(`DROP INDEX "IDX_session_role_unique"`);
    }
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    // Recreate the unique constraint if we need to roll back
    // Note: This will fail if there are already multiple devices with same role
    await queryRunner.query(`
      CREATE UNIQUE INDEX "IDX_session_role_unique" ON "devices" ("sessionId", "role")
    `);
  }
}