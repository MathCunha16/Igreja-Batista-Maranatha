CREATE TABLE IF NOT EXISTS "songs" (
    "id" UUID NOT NULL,
    "title" VARCHAR(255) NOT NULL,
    "artist" VARCHAR(255),
    "created_at" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP,
    PRIMARY KEY("id")
    );