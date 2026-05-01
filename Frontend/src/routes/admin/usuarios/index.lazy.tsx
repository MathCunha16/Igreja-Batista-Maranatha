import { Suspense, useCallback, useDeferredValue, useState } from 'react';
import {
  Avatar, Badge, Group, Pagination, Paper, Stack, Text,
  TextInput, Title, Center, Loader, Table,
} from '@mantine/core';
import { useSuspenseQuery } from '@tanstack/react-query';
import { IconSearch, IconUser, IconUsersGroup, IconChevronRight } from '@tabler/icons-react';
import { createLazyFileRoute, useNavigate } from '@tanstack/react-router';
import { usersApi } from '@/features/users/api/usersApi';
import { roleLabels } from '@/features/users/types';
import type { UserRole } from '@/features/users/types';

export const Route = createLazyFileRoute('/admin/usuarios/')({
  component: AdminUsuariosPage,
});

const PAGE_SIZE = 10;

const roleColors: Record<string, string> = {
  ADMIN: 'vibe-purple',
  MEMBER: 'blue',
  MINISTRY_LEADER: 'green',
  MINISTRY_MEMBER: 'cyan',
};

function UserRow({ user }: { user: { id: string; fullName: string; role: UserRole; profileImageUrl: string | null } }) {
  const navigate = useNavigate();

  const handleClick = useCallback(() => {
    navigate({ to: `/admin/usuarios/${user.id}` });
  }, [navigate, user.id]);

  return (
    <Table.Tr
      onClick={handleClick}
      style={{ cursor: 'pointer' }}
    >
      <Table.Td>
        <Group gap="sm">
          <Avatar src={user.profileImageUrl} size={38} radius="xl" color="vibe-purple">
            <IconUser size={18} />
          </Avatar>
          <Text size="sm" fw={600}>{user.fullName}</Text>
        </Group>
      </Table.Td>
      <Table.Td>
        <Badge color={roleColors[user.role] ?? 'gray'} variant="light" size="sm">
          {roleLabels[user.role] ?? user.role}
        </Badge>
      </Table.Td>
      <Table.Td style={{ width: 40 }}>
        <IconChevronRight size={16} color="var(--mantine-color-dimmed)" />
      </Table.Td>
    </Table.Tr>
  );
}

function UsersTable({ query, page }: { query: string; page: number }) {
  const { data } = useSuspenseQuery({
    queryKey: query.trim()
      ? ['users', 'search', { query, page }]
      : ['users', 'list', { page }],
    queryFn: () =>
      query.trim()
        ? usersApi.search(query.trim(), page - 1, PAGE_SIZE)
        : usersApi.getAll(page - 1, PAGE_SIZE),
  });

  if (data.content.length === 0) {
    return (
      <Center py={60}>
        <Stack align="center" gap="sm">
          <IconUsersGroup size={40} color="var(--mantine-color-dimmed)" />
          <Text c="dimmed">Nenhum usuário encontrado.</Text>
        </Stack>
      </Center>
    );
  }

  return (
    <Table highlightOnHover verticalSpacing="sm">
      <Table.Thead>
        <Table.Tr>
          <Table.Th>Usuário</Table.Th>
          <Table.Th>Papel</Table.Th>
          <Table.Th />
        </Table.Tr>
      </Table.Thead>
      <Table.Tbody>
        {data.content.map((user) => (
          <UserRow key={user.id} user={user} />
        ))}
      </Table.Tbody>
    </Table>
  );
}

function AdminUsuariosPage() {
  const [searchInput, setSearchInput] = useState('');
  const [page, setPage] = useState(1);
  const deferredQuery = useDeferredValue(searchInput);

  const { data: pageData } = useSuspenseQuery({
    queryKey: deferredQuery.trim()
      ? ['users', 'search', { query: deferredQuery, page }]
      : ['users', 'list', { page }],
    queryFn: () =>
      deferredQuery.trim()
        ? usersApi.search(deferredQuery.trim(), page - 1, PAGE_SIZE)
        : usersApi.getAll(page - 1, PAGE_SIZE),
  });

  const handleSearchChange = useCallback((e: React.ChangeEvent<HTMLInputElement>) => {
    setSearchInput(e.currentTarget.value);
    setPage(1);
  }, []);

  const handlePageChange = useCallback((p: number) => setPage(p), []);

  return (
    <>
      <Group justify="space-between" mb="xl">
        <Group gap="sm">
          <IconUsersGroup size={28} color="var(--mantine-color-vibe-purple-4)" />
          <Title order={2} c="white">Usuários</Title>
        </Group>
      </Group>

      <Paper radius="md" withBorder p="lg">
        <Stack gap="md">
          <TextInput
            id="user-search-input"
            placeholder="Buscar por nome ou e-mail..."
            leftSection={<IconSearch size={16} />}
            value={searchInput}
            onChange={handleSearchChange}
            style={{ maxWidth: 420 }}
          />

          <Suspense fallback={<Center py="xl"><Loader color="vibe-purple" size="sm" /></Center>}>
            <UsersTable query={deferredQuery} page={page} />
          </Suspense>

          {pageData.page.totalPages > 1 && (
            <Group justify="center" mt="sm">
              <Pagination
                total={pageData.page.totalPages}
                value={page}
                onChange={handlePageChange}
                color="vibe-purple"
                radius="md"
                size="sm"
              />
            </Group>
          )}
        </Stack>
      </Paper>
    </>
  );
}
