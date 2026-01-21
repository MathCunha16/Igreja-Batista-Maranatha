CREATE TABLE IF NOT EXISTS "users" (
    "id" UUID NOT NULL,
    "full_name" VARCHAR(255) NOT NULL,
    "email" VARCHAR(255) NOT NULL UNIQUE,
    "password_hash" VARCHAR(255) NOT NULL,
    "phone" VARCHAR(20),
    "cpf" VARCHAR(255) UNIQUE,
    "asaas_customer_id" VARCHAR(255) UNIQUE,
    "role" user_role NOT NULL DEFAULT 'MEMBER',
    "profile_image_key" varchar(255),
    "created_at" TIMESTAMP NOT NULL,
    "updated_at" TIMESTAMP,
    PRIMARY KEY("id")
);