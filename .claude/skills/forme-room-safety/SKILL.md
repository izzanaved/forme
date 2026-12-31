---
name: forme-room-safety
description: Protects Forme's locally stored workout history. Use when adding or changing Room entities, DAOs, migrations, seed data, transactions, export and import, backup settings or anything else that could lose, duplicate or corrupt logs across an app update or crash.
---

# Forme Room safety

The phone holds the only copy of the user's history, and the only backup is a file the user exports by hand. Treat losing a log as the worst bug this app can have.

## Rules
- Export the schema for every version and commit the JSON. Never edit an exported schema that has shipped.
- Never use destructive migration, including in release fallbacks.
- Every version increase needs a migration, and a test that opens the old schema with real-looking rows and checks the values afterwards, not just that it opens.
- Test the full path from the oldest released version as well as the latest step.
- Writes that touch a session and its exercise logs go in one transaction.
- A session and its saved prescription are written in the same transaction. After that the prescription is read-only: no date change, new programme, seed update or migration may recalculate it.
- Programmes and pauses are rows, not settings. Starting a new programme adds rows and never overwrites old ones.
- Enforce uniqueness with database constraints, not only UI checks.
- Exercises and workouts are code, in `Catalogue`. Their IDs are stored with history: never change or remove one, even if an exercise is retired.
- For every new version, add a test to `SchemaTest` that starts from each released schema. CI fails if the committed schemas don't match the code.
- Keep Android cloud backup and device transfer rules consistent with the spec's local-only decision. Check the manifest and both extraction-rule formats.

## Export and import
- Use Android's file picker, with no permission or new dependency.
- Write a format version. Refuse a newer one with a clear message, and keep reading every older released one.
- Check the whole file before touching the database: structure, dates, known exercise and template IDs, references between rows, duplicates and weight values.
- Show what the file contains and what will be replaced, and get explicit confirmation. Then replace everything in one transaction. Never merge.
- Test first: an empty, cut-off, non-JSON and hand-edited file, a newer version, cancelling, a failure halfway through, and an export then import that gives identical rows.

## Before calling a schema change done
1. Run the migration tests and read the results.
2. Compare the exported schema with the previous version and explain each difference.
3. Install the previous APK, log a workout, update to the new APK signed with the same key, and confirm the log is still there. If no device is available, report this as not checked.

Check Room 3 APIs against current official documentation. Many examples online are for Room 2 and use different packages.
