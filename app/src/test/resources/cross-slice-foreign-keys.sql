-- The tests build their schema with Hibernate, not Liquibase. An entity refers to a row of
-- another slice by its id only, so Hibernate makes no foreign key for it: these are the ones the
-- Liquibase changelogs have, with the CV going with its person (changelog 039). The names are
-- quoted, as Hibernate quotes them all (hibernate.globally_quoted_identifiers).
ALTER TABLE "person" ADD CONSTRAINT IF NOT EXISTS "fk_person_user" FOREIGN KEY ("user_id") REFERENCES "user" ("id");
ALTER TABLE "assignment" ADD CONSTRAINT IF NOT EXISTS "fk_assignment_client" FOREIGN KEY ("client_id") REFERENCES "client" ("id");
ALTER TABLE "assignment" ADD CONSTRAINT IF NOT EXISTS "fk_assignment_person" FOREIGN KEY ("person_id") REFERENCES "person" ("id");
ALTER TABLE "contract" ADD CONSTRAINT IF NOT EXISTS "fk_contract_person" FOREIGN KEY ("person_id") REFERENCES "person" ("id");
ALTER TABLE "work_day" ADD CONSTRAINT IF NOT EXISTS "fk_work_day_assignment" FOREIGN KEY ("assignment_id") REFERENCES "assignment" ("id");
ALTER TABLE "sick_day" ADD CONSTRAINT IF NOT EXISTS "fk_sick_day_person" FOREIGN KEY ("person_id") REFERENCES "person" ("id");
ALTER TABLE "unassigned_day" ADD CONSTRAINT IF NOT EXISTS "fk_unassigned_day_person" FOREIGN KEY ("person_id") REFERENCES "person" ("id");
ALTER TABLE "leave_day" ADD CONSTRAINT IF NOT EXISTS "fk_leave_day_person" FOREIGN KEY ("person_id") REFERENCES "person" ("id");
ALTER TABLE "event_day" ADD CONSTRAINT IF NOT EXISTS "fk_event_day_person" FOREIGN KEY ("person_id") REFERENCES "person" ("id");
ALTER TABLE "event_rating" ADD CONSTRAINT IF NOT EXISTS "fk_event_rating_person" FOREIGN KEY ("person_id") REFERENCES "person" ("id");
ALTER TABLE "expense" ADD CONSTRAINT IF NOT EXISTS "fk_expense_person" FOREIGN KEY ("person_id") REFERENCES "person" ("id");
ALTER TABLE "laptop" ADD CONSTRAINT IF NOT EXISTS "fk_laptop_person" FOREIGN KEY ("person_id") REFERENCES "person" ("id");
ALTER TABLE "job" ADD CONSTRAINT IF NOT EXISTS "fk_job_client" FOREIGN KEY ("client_id") REFERENCES "client" ("id") ON DELETE SET NULL;
ALTER TABLE "job" ADD CONSTRAINT IF NOT EXISTS "fk_job_assignment" FOREIGN KEY ("assignment_id") REFERENCES "assignment" ("id") ON DELETE SET NULL;
ALTER TABLE "job" ADD CONSTRAINT IF NOT EXISTS "fk_job_cv" FOREIGN KEY ("cv_id") REFERENCES "cv" ("id") ON DELETE SET NULL;
ALTER TABLE "cv" ADD CONSTRAINT IF NOT EXISTS "fk_cv_person" FOREIGN KEY ("person_id") REFERENCES "person" ("id") ON DELETE CASCADE;
