import { useState } from "react";
import { SimpleGrid, Container, Title, Text, Pagination, Group, Center, TextInput, Loader } from "@mantine/core";
import { IconSearch } from "@tabler/icons-react";
import { useDebouncedValue } from "@mantine/hooks";
import { CultoCard } from "./CultoCard";
import { useCultos } from "../hooks/useCultos";
import heroClasses from "@/components/PageHero.module.css";

export function CultosGrid() {
  const [searchQuery, setSearchQuery] = useState("");
  const [debouncedQuery] = useDebouncedValue(searchQuery, 300);
  const [activePage, setPage] = useState(1);
  const size = 9; // 9 items per page (3x3 grid)

  const [prevQuery, setPrevQuery] = useState(debouncedQuery);

  if (debouncedQuery !== prevQuery) {
    setPrevQuery(debouncedQuery);
    setPage(1);
  }

  // API pages are 0-indexed, so we pass activePage - 1
  const { data, isLoading, isFetching } = useCultos(activePage - 1, size, debouncedQuery);

  if (isLoading && !data) {
    return (
      <Center py={100} style={{ minHeight: "300px" }}>
        <Loader color="vibe-purple" type="bars" />
      </Center>
    );
  }

  return (
    <section>
      <div className={heroClasses.pageHero}>
        <div className={heroClasses.heroGlow} />
        <Container size="md" style={{ position: "relative", zIndex: 1 }}>
          <Title className={heroClasses.title}>
            Nossos <span className={heroClasses.highlight}>Cultos</span>
          </Title>
          <Text className={heroClasses.subtitle}>
            Acompanhe nossas mensagens e momentos de adoração. Você pode assistir às gravações de onde estiver.
          </Text>
        </Container>
        <div className={heroClasses.heroDivider} />
      </div>

      <Container size="xl" py="xl">
      <Center maw={400} mx="auto" mb="xl">
        <TextInput
          placeholder="Buscar cultos por título, preletor ou descrição..."
          leftSection={<IconSearch size={16} />}
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.currentTarget.value)}
          w="100%"
          radius="md"
          size="md"
        />
      </Center>

      {!data || data.content.length === 0 ? (
        <Center py="xl" style={{ minHeight: "300px" }}>
          <Text c="dimmed" size="lg">Nenhum culto encontrado.</Text>
        </Center>
      ) : (
        <>
          <SimpleGrid
            cols={{ base: 1, sm: 2, md: 3 }}
            spacing="lg"
            verticalSpacing="xl"
            style={{ opacity: isFetching ? 0.6 : 1, transition: 'opacity 0.2s ease' }}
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
        </>
      )}
      </Container>
    </section>
  );
}
