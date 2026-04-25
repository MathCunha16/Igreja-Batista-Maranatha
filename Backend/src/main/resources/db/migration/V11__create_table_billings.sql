CREATE TABLE IF NOT EXISTS "billings" (
    "id" UUID NOT NULL,
    "registration_id" UUID NOT NULL,
    "external_transaction_id" VARCHAR(255) NOT NULL,
    "billing_method" billing_method NOT NULL DEFAULT 'PIX',
    "payment_receipt_url" TEXT,
    "amount" DECIMAL(10,2) NOT NULL,
    "status" billing_status NOT NULL DEFAULT 'PENDING',
    "due_date" DATE NOT NULL,
    "paid_at" TIMESTAMP,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY("id")
    );

ALTER TABLE "billings"
    ADD CONSTRAINT "fk_billings_registration" FOREIGN KEY("registration_id") REFERENCES "registrations"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;