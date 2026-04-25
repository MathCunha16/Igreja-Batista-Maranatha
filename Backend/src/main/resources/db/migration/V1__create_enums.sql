CREATE TYPE "user_role" AS ENUM (
    'ADMIN',
    'MEMBER'
);

CREATE TYPE "billing_status" AS ENUM (
    'PENDING',
    'PAID',
    'FAILED',
    'REFUND_REQUESTED',
    'PROCESSING_REFUND',
    'REFUNDED',
    'CANCELED'
);

CREATE TYPE "billing_method" AS ENUM (
    'PIX',
    'CREDIT_CARD',
    'BOLT',
    'FREE'
);