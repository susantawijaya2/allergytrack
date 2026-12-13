package com.example.allergytrack.data

/** Shared by the Room migration and its real SQLite JVM test. */
internal val MIGRATION_1_2_SQL = listOf(
    "ALTER TABLE allergy_records ADD COLUMN cloudId TEXT NOT NULL DEFAULT ''",
    "ALTER TABLE allergy_records ADD COLUMN mutationId TEXT NOT NULL DEFAULT ''",
    "ALTER TABLE allergy_records ADD COLUMN remoteRevision INTEGER NOT NULL DEFAULT 0",
    "ALTER TABLE allergy_records ADD COLUMN dirty INTEGER NOT NULL DEFAULT 1",
    "ALTER TABLE allergy_records ADD COLUMN deleted INTEGER NOT NULL DEFAULT 0",
    "UPDATE allergy_records SET cloudId = lower(hex(randomblob(16))), mutationId = lower(hex(randomblob(16)))",
    "CREATE UNIQUE INDEX index_allergy_records_cloudId ON allergy_records(cloudId)"
)
