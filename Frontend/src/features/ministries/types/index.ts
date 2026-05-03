import type { PageMetadata } from '@/features/cultos/types';

export interface MinistryViewResponse {
  id: string;
  name: string;
  description: string;
  leaderId: string;
  imageUrl?: string;
  createdAt: string;
}

export interface CreateMinistryRequest {
  name: string;
  description: string;
  leaderId: string;
}

export interface UpdateMinistryRequest {
  name?: string;
  description?: string;
  leaderId?: string;
}

export interface PagedMinistryResponse {
  content: MinistryViewResponse[];
  page: PageMetadata;
}

export type MinistryRole = 'MINISTRY_LEADER' | 'MINISTRY_MEMBER';

export interface MinistryMemberView {
  userId: string;
  fullName: string;
  profileImageUrl?: string;
  role: MinistryRole;
  joinedAt?: string;
}

export interface PagedMinistryMembersResponse {
  content: MinistryMemberView[];
  page: PageMetadata;
}

export interface MemberRequestItem {
  userId: string;
  role: MinistryRole;
}

export interface AddMembersRequest {
  members: MemberRequestItem[];
}

export interface RemoveMembersRequest {
  membersIds: string[];
}
