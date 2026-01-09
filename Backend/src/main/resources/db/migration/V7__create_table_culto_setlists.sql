CREATE TABLE IF NOT EXISTS "culto_setlists" (
    "culto_id" UUID NOT NULL,
    "song_id" UUID NOT NULL,
    "position" INTEGER NOT NULL,
    PRIMARY KEY("culto_id", "song_id")
    );

ALTER TABLE "culto_setlists"
    ADD CONSTRAINT "fk_setlists_culto" FOREIGN KEY("culto_id") REFERENCES "cultos"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE "culto_setlists"
    ADD CONSTRAINT "fk_setlists_song" FOREIGN KEY("song_id") REFERENCES "songs"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;