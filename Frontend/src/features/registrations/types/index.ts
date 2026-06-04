import type { PageMetadata } from '@/features/cultos/types';

export type RegistrationStatus =
  | 'PENDING'
  | 'PAID'
  | 'FAILED'
  | 'REFUND_REQUESTED'
  | 'PROCESSING_REFUND'
  | 'REFUNDED'
  | 'CANCELED';

export interface RegistrationViewResponse {
  id: string;
  eventId: string;
  ticketId: string;
  userId: string;
  pricePaid: number;
  status: RegistrationStatus;
  checkInTime: string | null;
  createdAt: string;
  billingId: string | null;
  fullName?: string;
  profileImageUrl?: string;
}

export interface CreateRegistrationRequest {
  ticketId: string;
  accessCode?: string;
  /** Required if profile is incomplete */
  cpf?: string;
  /** Required if profile is incomplete */
  phone?: string;
  /** Required for paid tickets */
  billingMethod?: 'PIX';
}

/**
 * Payload for the POST /events/{eventId}/registrations/guest endpoint.
 * Used by both unlogged users and logged users with incomplete profiles.
 * The `password` field is only sent when the user is unlogged (account creation).
 */
export interface CreateGuestRegistrationRequest {
  ticketId: string;
  fullName: string;
  email: string;
  password: string;
  cpf?: string;
  phone?: string;
  accessCode?: string;
  billingMethod?: 'PIX';
}

export interface PagedRegistrationResponse {
  content: RegistrationViewResponse[];
  page: PageMetadata;
}

export const registrationStatusLabel: Record<RegistrationStatus, string> = {
  PENDING: 'Pendente',
  PAID: 'Pago',
  FAILED: 'Falhou',
  REFUND_REQUESTED: 'Reembolso Solicitado',
  PROCESSING_REFUND: 'Processando Reembolso',
  REFUNDED: 'Reembolsado',
  CANCELED: 'Cancelado',
};

export const registrationStatusColor: Record<RegistrationStatus, string> = {
  PENDING: 'yellow',
  PAID: 'green',
  FAILED: 'red',
  REFUND_REQUESTED: 'orange',
  PROCESSING_REFUND: 'orange',
  REFUNDED: 'gray',
  CANCELED: 'gray',
};
