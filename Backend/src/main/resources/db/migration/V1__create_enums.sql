CREATE TYPE "user_role" AS ENUM (
    'ADMIN',
    'MEMBER'
);

CREATE TYPE "payment_status" AS ENUM (
    'PENDING',
    'PAID',
    'FAILED',
    'REFUNDED',
    'CANCELED'
);

CREATE TYPE "payment_method" AS ENUM (
    'PIX',
    'CREDIT_CARD',
    'BOLT',
    'FREE'
);