CREATE TABLE IF NOT EXISTS "event_tickets" (
    "id" UUID NOT NULL,
    "event_id" UUID NOT NULL,
    "title" VARCHAR(100) NOT NULL,
    "description" VARCHAR(255),
    "price" DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    "quantity_total" INTEGER NOT NULL,
    "quantity_sold" INTEGER DEFAULT 0,
    "requires_access_code" BOOLEAN NOT NULL DEFAULT false,
    "access_code" VARCHAR(50),
    "is_active" BOOLEAN NOT NULL DEFAULT true,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP,
    PRIMARY KEY("id")
    );

ALTER TABLE "event_tickets"
    ADD CONSTRAINT "fk_tickets_event" FOREIGN KEY("event_id") REFERENCES "events"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE "event_tickets"
    ADD CONSTRAINT "ck_event_tickets_quantity_sold_range"
        CHECK ("quantity_sold" >= 0 AND "quantity_sold" <= "quantity_total");