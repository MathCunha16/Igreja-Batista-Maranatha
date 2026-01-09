CREATE TABLE IF NOT EXISTS "payments" (
    "id" UUID NOT NULL,
    "registration_id" UUID NOT NULL UNIQUE,
    "external_transaction_id" VARCHAR(255) NOT NULL,
    "method" payment_method NOT NULL DEFAULT 'PIX',
    "qr_code_payload" TEXT NOT NULL,
    "invoice_url" TEXT NOT NULL,
    "amount" DECIMAL(10,2) NOT NULL,
    "status" payment_status NOT NULL DEFAULT 'PENDING',
    "payment_date" TIMESTAMP,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY("id")
    );

ALTER TABLE "payments"
    ADD CONSTRAINT "fk_payments_registration" FOREIGN KEY("registration_id") REFERENCES "registrations"("id")
        ON UPDATE NO ACTION ON DELETE NO ACTION;