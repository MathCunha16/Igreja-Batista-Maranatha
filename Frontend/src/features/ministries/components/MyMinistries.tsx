import React, { useState } from 'react';
import { Title, Text, Pagination, Center, Box, Button } from '@mantine/core';
import { IconBuildingChurch } from '@tabler/icons-react';
import { Link } from '@tanstack/react-router';
import { useMyMinistries } from '../hooks/useMinistries';
import { MinistryCard } from './MinistryCard';
import classes from './MinistriesList.module.css'; // Reusing the same grid layout as the public page

export const MyMinistries: React.FC = () => {
  const [page, setPage] = useState(0);
  const { data } = useMyMinistries(page, 12);

  if (data.content.length === 0 && page === 0) {
    return (
      <Center py={80} style={{ flexDirection: 'column', textAlign: 'center' }}>
        <IconBuildingChurch size={64} color="var(--mantine-color-gray-6)" stroke={1} />
        <Title order={3} mt="md" c="gray.4">Nenhum ministério encontrado</Title>
        <Text c="dimmed" mt="xs" mb="lg" maw={400}>
          Você ainda não faz parte de nenhum ministério na igreja. Explore os ministérios disponíveis e envolva-se!
        </Text>
        <Button component={Link} to="/ministerios" color="vibe-purple" variant="light">
          Ver todos os ministérios
        </Button>
      </Center>
    );
  }

  return (
    <Box>
      <div className={classes.grid}>
        {data.content.map((ministry) => (
          <MinistryCard key={ministry.id} ministry={ministry} />
        ))}
      </div>

      {data.page.totalPages > 1 && (
        <Center mt={40}>
          <Pagination
            total={data.page.totalPages}
            value={page + 1}
            onChange={(p) => setPage(p - 1)}
            color="vibe-purple"
            radius="md"
            withEdges
          />
        </Center>
      )}
    </Box>
  );
};
