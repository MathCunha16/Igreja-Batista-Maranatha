import { createFileRoute } from '@tanstack/react-router';
import { z } from 'zod';

export const Route = createFileRoute('/redefinir-senha')({
  validateSearch: z.object({
    token: z.string().optional().catch(''),
  }),
});
