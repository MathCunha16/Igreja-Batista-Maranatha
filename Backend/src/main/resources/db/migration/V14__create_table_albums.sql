CREATE TABLE IF NOT EXISTS "albums" (
    "id" UUID NOT NULL,
    "title" VARCHAR(200) NOT NULL,
    "description" TEXT,
    "cover_photo_url" TEXT,
    "culto_id" UUID,
    "event_id" UUID,
    "external_link_url" TEXT,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY("id")
    );

ALTER TABLE "albums"
    ADD CONSTRAINT "fk_albums_culto" FOREIGN KEY("culto_id") REFERENCES "cultos"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE "albums"
    ADD CONSTRAINT "fk_albums_event" FOREIGN KEY("event_id") REFERENCES "events"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;