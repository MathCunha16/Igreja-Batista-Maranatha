CREATE TABLE IF NOT EXISTS "cultos" (
    "id" UUID NOT NULL,
    "title" VARCHAR(255) NOT NULL,
    "date_time" TIMESTAMP NOT NULL,
    "description" TEXT,
    "preacher_name" VARCHAR(255) NOT NULL,
    "document_url" TEXT,
    "youtube_video_id" VARCHAR(50),
    "thumbnail_url" TEXT NOT NULL,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY("id")
    );