DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uk_registrations_user_event'
    ) THEN
        ALTER TABLE "registrations"
            ADD CONSTRAINT "uk_registrations_user_event" UNIQUE ("user_id", "event_id");
    END IF;
END
$$;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'ck_event_tickets_quantity_sold_range'
    ) THEN
        ALTER TABLE "event_tickets"
            ADD CONSTRAINT "ck_event_tickets_quantity_sold_range"
                CHECK ("quantity_sold" >= 0 AND "quantity_sold" <= "quantity_total");
    END IF;
END
$$;
