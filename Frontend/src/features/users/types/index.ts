import type { PageMetadata } from '@/features/cultos/types';

export type UserRole = 'ADMIN' | 'MEMBER' | 'MINISTRY_LEADER' | 'MINISTRY_MEMBER';

/** Resumo público do usuário */
export interface UserSummaryResponse {
  id: string;
  fullName: string;
  role: UserRole;
  profileImageUrl: string | null;
  isProfileComplete: boolean;
}

/** Detalhes completos (próprio usuário ou admin) */
export interface UserDetailResponse {
  id: string;
  fullName: string;
  email: string;
  phone: string | null;
  cpf: string | null;
  role: UserRole;
  profileImageUrl: string | null;
  createdAt: string;
  isProfileComplete: boolean;
}

/** Payload para atualizar perfil */
export interface UpdateUserRequest {
  fullName?: string;
  email?: string;
  password?: string;
  phone?: string;
  /** CPF só pode ser definido uma vez */
  cpf?: string;
}

/** Resposta do upload de foto */
export interface UploadPhotoResponse {
  profilePictureUrl: string;
}

/** Resposta paginada de usuários */
export interface PagedUsersResponse {
  content: UserSummaryResponse[];
  page: PageMetadata;
}

/** Indica se o perfil está completo para participar de eventos */
export function isProfileComplete(user: UserDetailResponse): boolean {
  return !!user.phone && !!user.cpf;
}

export const roleLabels: Record<UserRole, string> = {
  ADMIN: 'Administrador',
  MEMBER: 'Membro',
  MINISTRY_LEADER: 'Líder de Ministério',
  MINISTRY_MEMBER: 'Membro de Ministério',
};

