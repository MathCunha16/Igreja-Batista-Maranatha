CREATE TABLE IF NOT EXISTS "ministry_members" (
    "ministry_id" UUID NOT NULL,
    "user_id" UUID NOT NULL,
    "role" VARCHAR(50) NOT NULL DEFAULT 'MINISTRY_MEMBER',
    "joined_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP,
    PRIMARY KEY("ministry_id", "user_id")
    );

ALTER TABLE "ministry_members"
    ADD CONSTRAINT "fk_members_ministry" FOREIGN KEY("ministry_id") REFERENCES "ministries"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE "ministry_members"
    ADD CONSTRAINT "fk_members_user" FOREIGN KEY("user_id") REFERENCES "users"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;