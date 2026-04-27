import { useState } from "react";
import { SimpleGrid, Container, Title, Text, Pagination, Group, Center } from "@mantine/core";
import { CultoCard } from "./CultoCard";
import { useCultos } from "../hooks/useCultos";

export function CultosGrid() {
  const [activePage, setPage] = useState(1);
  const size = 9; // 9 items per page (3x3 grid)

  // API pages are 0-indexed, so we pass activePage - 1
  const { data } = useCultos(activePage - 1, size);

  if (!data || data.content.length === 0) {
    return (
      <Center py="xl" style={{ minHeight: "300px" }}>
        <Text c="dimmed" size="lg">Nenhum culto encontrado.</Text>
      </Center>
    );
  }

  return (
    <Container size="xl" py="xl">
      <div style={{ marginBottom: "var(--mantine-spacing-xl)" }}>
        <Title order={2} ta="center" style={{ color: "var(--mantine-color-white)" }}>
          Nossos Cultos
        </Title>
        <Text c="dimmed" ta="center" mt="sm" maw={600} mx="auto">
          Acompanhe nossas mensagens e momentos de adoração. Você pode assistir às gravações de onde estiver.
        </Text>
      </div>

      <SimpleGrid
        cols={{ base: 1, sm: 2, md: 3 }}
        spacing="lg"
        verticalSpacing="xl"
      >
        {data.content.map((culto) => (
          <CultoCard key={culto.id} culto={culto} />
        ))}
      </SimpleGrid>

      {data.page.totalPages > 1 && (
        <Group justify="center" mt="xl" pt="xl">
          <Pagination
            total={data.page.totalPages}
            value={activePage}
            onChange={setPage}
            color="vibe-purple"
            radius="md"
            withEdges
          />
        </Group>
      )}
    </Container>
  );
}
