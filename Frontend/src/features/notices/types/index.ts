import type { PageMetadata } from '@/features/cultos/types';

/** Resposta da API para um aviso */
export interface NoticeViewResponse {
  id: string;
  title: string;
  content: string;
  imageUrl?: string;
  highlighted: boolean;
  createdAt: string;
}

/** Payload para criar um aviso (JSON part do multipart) */
export interface CreateNoticeRequest {
  title: string;
  content: string;
  isHighlighted: boolean;
}

/** Payload para atualizar um aviso */
export interface UpdateNoticeRequest {
  title?: string;
  content?: string;
  isHighlighted?: boolean;
}

/** Resposta paginada de avisos */
export interface PagedNoticesResponse {
  content: NoticeViewResponse[];
  page: PageMetadata;
}
