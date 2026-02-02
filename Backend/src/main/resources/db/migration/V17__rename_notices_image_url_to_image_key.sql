-- Rename image_url column to image_key in notices table for consistency with User model's profileImageKey
ALTER TABLE "notices" RENAME COLUMN "image_url" TO "image_key";
