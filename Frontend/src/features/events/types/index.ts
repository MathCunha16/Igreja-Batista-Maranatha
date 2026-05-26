import type { PageMetadata } from '@/features/cultos/types';

export interface EventViewResponse {
  id: string;
  title: string;
  slug: string;
  description: string;
  location: string;
  startDate: string;
  endDate: string;
  bannerUrl?: string;
  active: boolean;
  hasRegistrations: boolean;
  createdAt: string;
  linkedAlbumId?: string;
}

export interface CreateEventRequest {
  title: string;
  description: string;
  location: string;
  startDate: string;
  endDate: string;
}

export interface UpdateEventRequest {
  title?: string;
  description?: string;
  location?: string;
  startDate?: string;
  endDate?: string;
}

export interface PagedEventResponse {
  content: EventViewResponse[];
  page: PageMetadata;
}

export interface CreateEventTicketRequest {
  title: string;
  description?: string;
  price: number;
  quantityTotal?: number;
  requiresAccessCode?: boolean;
  accessCode?: string;
}

export interface UpdateEventTicketRequest {
  title?: string;
  description?: string;
  price?: number;
  quantityTotal?: number;
  requiresAccessCode?: boolean;
  accessCode?: string;
}

export interface EventTicketViewResponse {
  id: string;
  eventId: string;
  title: string;
  description?: string;
  price: number;
  quantityTotal?: number;
  quantitySold: number;
  requiresAccessCode: boolean;
  active: boolean;
}

export interface PagedTicketResponse {
  content: EventTicketViewResponse[];
  page: PageMetadata;
}
