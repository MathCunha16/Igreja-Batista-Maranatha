CREATE TABLE IF NOT EXISTS "notices" (
    "id" UUID NOT NULL,
    "title" VARCHAR(200) NOT NULL,
    "content" TEXT NOT NULL,
    "image_url" TEXT,
    "is_highlighted" BOOLEAN NOT NULL DEFAULT false,
    "published_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "created_by" UUID NOT NULL,
    "created_at" TIMESTAMP NOT NULL,
    "updated_at" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY("id")
    );

ALTER TABLE "notices"
    ADD CONSTRAINT "fk_notices_creator" FOREIGN KEY("created_by") REFERENCES "users"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;