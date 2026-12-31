---
name: forme-room-safety
description: Protects Forme's locally stored workout history. Use when adding or changing Room entities, DAOs, migrations, seed data, transactions, backup settings or anything else that could lose, duplicate or corrupt logs across an app update or crash.
---

# Forme Room safety

The phone holds the only copy of the user's history, and there is no backup. Treat losing a log as the worst bug this app can have.

## Rules
- Export the schema for every version and commit the JSON. Never edit an exported schema that has shipped.
- Never use destructive migration, including in release fallbacks.
- Every version increase needs a migration, and a test that opens the old schema with real-looking rows and checks the values afterwards, not just that it opens.
- Test the full path from the oldest released version as well as the latest step.
- Writes that touch a session and its exercise logs go in one transaction.
- A session and its saved prescription are written in the same transaction. After that the prescription is read-only: no date change, seed update or migration may recalculate it.
- Enforce uniqueness with database constraints, not only UI checks.
- Seed exercises and templates by stable text ID, using an upsert. Running the seed twice changes nothing. Never use insert-or-replace on a table that logs refer to: replacing deletes the row first and can cascade into history.
- Do not cascade deletes from exercises or templates into logs.
- Keep Android cloud backup and device transfer rules consistent with the spec's local-only decision. Check the manifest and both extraction-rule formats.

## Export and import
Evaluated in `docs/PLAN.md`; do not build it until the owner approves it there. If approved: use Android's file picker with no permission or new dependency, include a format version, validate the whole file before touching the database, and replace everything in one transaction after confirmation. Test a damaged file, a newer format version, and an export followed by an import that gives identical rows.

## Before calling a schema change done
1. Run the migration tests and read the results.
2. Compare the exported schema with the previous version and explain each difference.
3. Install the previous APK, log a workout, update to the new APK signed with the same key, and confirm the log is still there. If no device is available, report this as not checked.

Check Room 3 APIs against current official documentation. Many examples online are for Room 2 and use different packages.
