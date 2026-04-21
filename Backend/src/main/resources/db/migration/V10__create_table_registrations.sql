CREATE TABLE IF NOT EXISTS "registrations" (
    "id" UUID NOT NULL,
    "event_id" UUID NOT NULL,
    "ticket_id" UUID NOT NULL,
    "user_id" UUID NOT NULL,
    "price_paid" DECIMAL(10,2) NOT NULL,
    "status" billing_status NOT NULL DEFAULT 'PENDING',
    "check_in_time" TIMESTAMP,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY("id")
    );

ALTER TABLE "registrations"
    ADD CONSTRAINT "fk_registrations_event" FOREIGN KEY("event_id") REFERENCES "events"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE "registrations"
    ADD CONSTRAINT "fk_registrations_ticket" FOREIGN KEY("ticket_id") REFERENCES "event_tickets"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE "registrations"
    ADD CONSTRAINT "fk_registrations_user" FOREIGN KEY("user_id") REFERENCES "users"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE "registrations"
    ADD CONSTRAINT "uk_registrations_user_event" UNIQUE ("user_id", "event_id");