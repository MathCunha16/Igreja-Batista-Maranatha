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
  /** Obrigatório se perfil incompleto */
  cpf?: string;
  /** Obrigatório se perfil incompleto */
  phone?: string;
  /** Obrigatório para ingressos pagos */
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
