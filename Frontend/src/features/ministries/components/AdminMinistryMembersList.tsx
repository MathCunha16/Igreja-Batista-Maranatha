import React, { useState } from 'react';
import { Table, Button, Group, Title, ActionIcon, Avatar, Text, Paper, Select, Badge, Pagination, Modal } from '@mantine/core';
import { IconTrash, IconPlus, IconArrowLeft } from '@tabler/icons-react';
import { useNavigate } from '@tanstack/react-router';
import { notifications } from '@mantine/notifications';
import { useQuery } from '@tanstack/react-query';
import { useMinistry, useMinistryMembers, useAddMinistryMembers, useRemoveMinistryMembers, useUpdateMinistryMemberRole } from '../hooks/useMinistries';
import { usersApi } from '@/features/users/api/usersApi';
import type { MinistryRole } from '../types';

interface Props {
  ministryId: string;
}

interface MemberRowProps {
  member: { userId: string; fullName: string; profileImageUrl?: string; role: string };
  ministry: { leaderId: string };
  handleRemoveMember: (userId: string) => void;
  handleUpdateRole: (userId: string, role: string) => void;
  removeMutation: { isPending: boolean };
  updateRoleMutation: { isPending: boolean };
}

const MemberRow = ({ member, ministry, handleRemoveMember, handleUpdateRole, removeMutation, updateRoleMutation }: MemberRowProps) => {
  const userId = member.userId;
  const { data: userSummary } = useQuery({
    queryKey: ['user-summary', userId],
    queryFn: () => usersApi.getById(userId),
    enabled: !member.profileImageUrl,
  });

  const photo = member.profileImageUrl || userSummary?.profileImageUrl;

  return (
    <Table.Tr>
      <Table.Td>
        <Group gap="sm">
          <Avatar src={photo} radius="xl" size="sm" />
          <Text fw={500}>{member.fullName}</Text>
        </Group>
      </Table.Td>
      <Table.Td>
        {ministry.leaderId !== userId ? (
          <Select 
            data={[
              { value: 'MINISTRY_MEMBER', label: 'Membro' },
              { value: 'MINISTRY_LEADER', label: 'Líder' }
            ]}
            value={member.role}
            onChange={(v) => {
              if (v) handleUpdateRole(userId, v);
            }}
            size="xs"
            w={120}
            disabled={updateRoleMutation.isPending}
          />
        ) : (
          <Badge color="vibe-purple" variant="light">Líder (Dono)</Badge>
        )}
      </Table.Td>
      <Table.Td ta="right">
        {ministry.leaderId !== userId && (
          <ActionIcon 
            variant="subtle" 
            color="red"
            onClick={() => handleRemoveMember(userId)}
            loading={removeMutation.isPending}
          >
            <IconTrash size={18} />
          </ActionIcon>
        )}
      </Table.Td>
    </Table.Tr>
  );
};

export const AdminMinistryMembersList: React.FC<Props> = ({ ministryId }) => {
  const navigate = useNavigate();
  const [page, setPage] = useState(0);
  const [searchValue, setSearchValue] = useState('');
  const [deleteId, setDeleteId] = useState<string | null>(null);
  
  const { data: ministry } = useMinistry(ministryId);
  const { data: membersData } = useMinistryMembers(ministryId, page, 10);
  const addMutation = useAddMinistryMembers(ministryId);
  const removeMutation = useRemoveMinistryMembers(ministryId);
  const updateRoleMutation = useUpdateMinistryMemberRole(ministryId);

  const [selectedUser, setSelectedUser] = useState<string | null>(null);
  const [selectedRole, setSelectedRole] = useState<MinistryRole>('MINISTRY_MEMBER');

  const { data: usersData } = useQuery({
    queryKey: ['users-search', searchValue],
    queryFn: () => searchValue.length > 2 ? usersApi.search(searchValue, 0, 50) : usersApi.getAll(0, 50),
    placeholderData: (prev) => prev
  });

  const { data: allMembersData } = useMinistryMembers(ministryId, 0, 1000);
  const exclusionList = allMembersData?.content || membersData?.content || [];

  const availableUsers = usersData?.content.filter(
    u => !exclusionList.find((m: { userId: string }) => m.userId === u.id)
  ) || [];

  const renderSelectOption = ({ option }: { option: { value: string; label: string } }) => {
    const user = availableUsers.find(u => u.id === option.value);
    return (
      <Group gap="sm">
        <Avatar src={user?.profileImageUrl} size="sm" radius="xl" />
        <Text size="sm">{option.label}</Text>
      </Group>
    );
  };

  const handleAddMember = () => {
    if (!selectedUser) return;
    
    addMutation.mutate({
      members: [{ userId: selectedUser, role: selectedRole }]
    }, {
      onSuccess: () => {
        notifications.show({ title: 'Sucesso', message: 'Membro adicionado', color: 'green' });
        setSelectedUser(null);
      },
      onError: (err: Error & { payload?: { message?: string } }) => {
        notifications.show({ title: 'Erro', message: err.payload?.message || 'Falha ao adicionar', color: 'red' });
      }
    });
  };

  const confirmRemove = () => {
    if (!deleteId) return;
    removeMutation.mutate({ membersIds: [deleteId] }, {
      onSuccess: () => {
        notifications.show({ title: 'Sucesso', message: 'Membro removido', color: 'green' });
        setDeleteId(null);
      },
      onError: (err: Error & { payload?: { message?: string } }) => {
        notifications.show({ title: 'Erro', message: err.payload?.message || 'Falha ao remover', color: 'red' });
        setDeleteId(null);
      }
    });
  };

  const handleUpdateRole = (userId: string, newRole: string) => {
    updateRoleMutation.mutate({ memberId: userId, role: newRole }, {
      onSuccess: () => {
        notifications.show({ title: 'Sucesso', message: 'Cargo atualizado', color: 'green' });
      },
      onError: (err: Error & { payload?: { message?: string } }) => {
        notifications.show({ title: 'Erro', message: err.payload?.message || 'Falha ao atualizar cargo', color: 'red' });
      }
    });
  };

  return (
    <div>
      <Group mb="lg">
        <ActionIcon variant="default" size="lg" onClick={() => navigate({ to: '/admin/ministerios' })}>
          <IconArrowLeft size={18} />
        </ActionIcon>
        <Title order={2}>Membros: {ministry?.name}</Title>
      </Group>

      <Paper p="md" radius="md" withBorder mb="xl">
        <Group align="flex-end">
          <Select
            label="Adicionar Membro"
            placeholder="Digite para buscar usuários"
            data={availableUsers.map(u => ({ value: u.id, label: u.fullName }))}
            value={selectedUser}
            onChange={setSelectedUser}
            searchable
            searchValue={searchValue}
            onSearchChange={setSearchValue}
            renderOption={renderSelectOption}
            style={{ flex: 1 }}
          />
          <Select
            label="Cargo"
            data={[
              { value: 'MINISTRY_MEMBER', label: 'Membro' },
              { value: 'MINISTRY_LEADER', label: 'Líder' }
            ]}
            value={selectedRole}
            onChange={(v) => setSelectedRole(v as MinistryRole)}
            style={{ width: 150 }}
          />
          <Button 
            leftSection={<IconPlus size={16} />} 
            onClick={handleAddMember}
            disabled={!selectedUser}
            loading={addMutation.isPending}
          >
            Adicionar
          </Button>
        </Group>
      </Paper>

      <Table highlightOnHover verticalSpacing="sm" bg="var(--mantine-color-dark-7)">
        <Table.Thead>
          <Table.Tr>
            <Table.Th>Nome</Table.Th>
            <Table.Th>Cargo</Table.Th>
            <Table.Th ta="right">Ações</Table.Th>
          </Table.Tr>
        </Table.Thead>
        <Table.Tbody>
          {membersData.content.map((member: { userId: string; fullName: string; profileImageUrl?: string; role: string }) => (
            <MemberRow 
              key={member.userId} 
              member={member} 
              ministry={ministry} 
              handleRemoveMember={setDeleteId}
              handleUpdateRole={handleUpdateRole}
              removeMutation={{ isPending: removeMutation.isPending && deleteId === member.userId }}
              updateRoleMutation={updateRoleMutation}
            />
          ))}
          {membersData.content.length === 0 && (
            <Table.Tr>
              <Table.Td colSpan={3} ta="center">
                <Text c="dimmed">Nenhum membro cadastrado.</Text>
              </Table.Td>
            </Table.Tr>
          )}
        </Table.Tbody>
      </Table>
      
      {membersData.page.totalPages > 1 && (
        <Group justify="center" mt="md">
          <Pagination total={membersData.page.totalPages} value={page + 1} onChange={(v) => setPage(v - 1)} color="vibe-purple" />
        </Group>
      )}

      <Modal opened={!!deleteId} onClose={() => setDeleteId(null)} title="Confirmar Remoção" centered>
        <Text size="sm" mb="lg">
          Tem certeza que deseja remover este membro do ministério?
        </Text>
        <Group justify="flex-end">
          <Button variant="default" onClick={() => setDeleteId(null)}>Cancelar</Button>
          <Button color="red" onClick={confirmRemove} loading={removeMutation.isPending}>Remover</Button>
        </Group>
      </Modal>
    </div>
  );
};
