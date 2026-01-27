CREATE TABLE IF NOT EXISTS "prayer_requests" (
    "id" UUID NOT NULL,
    "user_id" UUID,
    "author_name" VARCHAR(255),
    "request_text" TEXT NOT NULL,
    "is_anonymous" BOOLEAN NOT NULL DEFAULT false,
    "is_private" BOOLEAN NOT NULL DEFAULT true,
    "status" VARCHAR(50) NOT NULL DEFAULT 'RECEIVED',
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY("id")
    );

ALTER TABLE "prayer_requests"
    ADD CONSTRAINT "fk_prayer_requests_user" FOREIGN KEY("user_id") REFERENCES "users"("id")
        ON UPDATE NO ACTION ON DELETE SET NULL;