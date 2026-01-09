CREATE TABLE IF NOT EXISTS "ministries" (
    "id" UUID NOT NULL,
    "name" VARCHAR(100) NOT NULL UNIQUE,
    "description" TEXT,
    "leader_id" UUID,
    "image_url" TEXT,
    "created_at" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY("id")
    );

ALTER TABLE "ministries"
    ADD CONSTRAINT "fk_ministries_leader" FOREIGN KEY("leader_id") REFERENCES "users"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;