CREATE TABLE IF NOT EXISTS "photos" (
    "id" UUID NOT NULL,
    "album_id" UUID NOT NULL,
    "url" TEXT NOT NULL,
    "caption" VARCHAR(255),
    "position" INTEGER NOT NULL DEFAULT 0,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY("id")
    );

ALTER TABLE "photos"
    ADD CONSTRAINT "fk_photos_album" FOREIGN KEY("album_id") REFERENCES "albums"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;