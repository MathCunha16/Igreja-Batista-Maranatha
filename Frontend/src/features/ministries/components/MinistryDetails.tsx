import React from 'react';
import { Container, Title, Text, Avatar, Badge, ActionIcon, Group } from '@mantine/core';
import { useMinistry, useMinistryMembers } from '../hooks/useMinistries';
import { IconArrowLeft } from '@tabler/icons-react';
import { Link } from '@tanstack/react-router';
import classes from './MinistryDetails.module.css';

interface MinistryDetailsProps {
  ministryId: string;
}

import { usersApi } from '@/features/users/api/usersApi';
import { useQuery } from '@tanstack/react-query';

const MemberItem = ({ member }: { member: { userId: string; fullName: string; profileImageUrl?: string; role: string } }) => {
  const userId = member.userId;
  const authStorageStr = typeof window !== 'undefined' ? localStorage.getItem('auth-storage') : null;
  const isAuthenticated = !!(authStorageStr ? JSON.parse(authStorageStr)?.state?.accessToken : null);

  // Try to load user summary if photo is missing AND user is authenticated (users API is protected)
  const { data: userSummary } = useQuery({
    queryKey: ['user-summary', userId],
    queryFn: () => usersApi.getById(userId),
    enabled: !member.profileImageUrl && isAuthenticated,
    retry: false,
  });

  const photo = member.profileImageUrl || userSummary?.profileImageUrl;

  return (
    <div className={classes.memberCard}>
      <Avatar src={photo} radius="xl" size="lg" />
      <div>
        <Text fw={600}>{member.fullName}</Text>
        {member.role === 'MINISTRY_LEADER' && (
          <Badge color="vibe-purple" variant="light" size="sm" mt={4}>
            Líder
          </Badge>
        )}
        {member.role === 'MINISTRY_MEMBER' && (
          <Badge color="gray" variant="light" size="sm" mt={4}>
            Membro
          </Badge>
        )}
      </div>
    </div>
  );
};

export const MinistryDetails: React.FC<MinistryDetailsProps> = ({ ministryId }) => {
  const { data: ministry } = useMinistry(ministryId);
  const { data: membersData } = useMinistryMembers(ministryId, 0, 100);

  return (
    <div className={classes.wrapper}>
      <div className={classes.hero}>
        <div 
          className={classes.heroImage} 
          style={{ backgroundImage: `url(${ministry.imageUrl || '/placeholder-ministry.jpg'})` }}
        />
        <div className={classes.overlay} />
        <Container size="lg" className={classes.content} style={{ width: '100%' }}>
          <Group mb="xl">
            <ActionIcon
              component={Link}
              to="/ministerios"
              variant="white"
              color="dark"
              size="lg"
              radius="xl"
            >
              <IconArrowLeft size={20} />
            </ActionIcon>
          </Group>
          <Text className={classes.label}>MINISTÉRIO</Text>
          <Title className={classes.title}>{ministry.name}</Title>
        </Container>
      </div>

      <Container size="lg">
        <div className={classes.descriptionWrapper}>
          <Text className={classes.description}>
            {ministry.description}
          </Text>
        </div>

        <Title className={classes.sectionTitle}>Membros do Ministério</Title>
        
        <div className={classes.membersGrid}>
          {membersData.content.map((member: { userId: string; fullName: string; profileImageUrl?: string; role: string }) => (
            <MemberItem key={member.userId} member={member} />
          ))}
          {membersData.content.length === 0 && (
            <Text c="dimmed">Nenhum membro listado neste ministério no momento.</Text>
          )}
        </div>
      </Container>
    </div>
  );
};
