export type BillingStatus =
  | 'PENDING'
  | 'PAID'
  | 'FAILED'
  | 'REFUND_REQUESTED'
  | 'PROCESSING_REFUND'
  | 'REFUNDED'
  | 'CANCELED';

export interface BillingViewResponse {
  id: string;
  registrationId: string;
  billingMethod: 'PIX';
  amount: number;
  status: BillingStatus;
  dueDate: string;
  paidAt: string | null;
  createdAt: string;
}

export interface PixViewResponse {
  encodedImage: string; // base64 PNG do QR Code
  payload: string;      // copia e cola PIX
  expirationDate: string;
}

export const billingStatusLabel: Record<BillingStatus, string> = {
  PENDING: 'Aguardando Pagamento',
  PAID: 'Pago',
  FAILED: 'Falhou',
  REFUND_REQUESTED: 'Reembolso Solicitado',
  PROCESSING_REFUND: 'Processando Reembolso',
  REFUNDED: 'Reembolsado',
  CANCELED: 'Cancelado',
};
