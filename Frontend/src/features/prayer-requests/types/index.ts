import type { PageMetadata } from '@/features/cultos/types';

/** Status possíveis de um pedido de oração */
export type PrayerRequestStatus = 'RECEIVED' | 'PRAYED';

/** Resposta da API para um pedido de oração no feed */
export interface PrayerFeedResponse {
  id: string;
  text: string;
  /** 'Anônimo' se o pedido for anônimo */
  authorName: string;
  createdAt: string;
  /** Presente apenas para admins e no endpoint /mine */
  status?: PrayerRequestStatus;
}

/** Payload para criar um novo pedido de oração */
export interface CreatePrayerRequestDTO {
  text: string;
  isAnonymous: boolean;
  isPrivate: boolean;
  /** Nome do visitante não autenticado. Ignorado se autenticado. */
  guestName?: string;
}

/** Payload para o admin atualizar o status de um pedido */
export interface UpdatePrayerRequestStatusDTO {
  status: PrayerRequestStatus;
}

/** Resposta paginada genérica dos pedidos */
export interface PagedPrayerResponse {
  content: PrayerFeedResponse[];
  page: PageMetadata;
}
