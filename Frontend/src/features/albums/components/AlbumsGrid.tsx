import { useState } from "react";
import {
  SimpleGrid,
  Container,
  Title,
  Text,
  Pagination,
  Group,
  Center,
  Loader,
} from "@mantine/core";
import { AlbumCard } from "./AlbumCard";
import { useAlbums } from "../hooks/useAlbums";
import classes from "./AlbumsGrid.module.css";

function AlbumsGridInner() {
  const [activePage, setPage] = useState(1);
  const size = 12;

  const { data, isLoading, isFetching } = useAlbums(activePage - 1, size);

  if (isLoading && !data) {
    return (
      <Center py={100} style={{ minHeight: "300px" }}>
        <Loader color="vibe-purple" type="bars" />
      </Center>
    );
  }

  return (
    <section>
      <div className={classes.pageHero}>
        <div className={classes.heroGlow} />
        <Container size="md" style={{ position: "relative", zIndex: 1 }}>
          <Title className={classes.title}>
            Nossa <span className={classes.highlight}>Galeria</span>
          </Title>
          <Text className={classes.subtitle}>
            Registros visuais dos cultos, eventos e momentos que marcam a vida da nossa comunidade.
          </Text>
        </Container>
        <div className={classes.heroDivider} />
      </div>

      <Container size="xl" py="xl">
        {!data || data.content.length === 0 ? (
          <Center py="xl" style={{ minHeight: "300px" }}>
            <Text c="dimmed" size="lg">
              Nenhum álbum publicado ainda.
            </Text>
          </Center>
        ) : (
          <>
            <SimpleGrid
              cols={{ base: 1, sm: 2, md: 3 }}
              spacing="lg"
              verticalSpacing="xl"
              style={{
                opacity: isFetching ? 0.6 : 1,
                transition: "opacity 0.2s ease",
              }}
            >
              {data.content.map((album) => (
                <AlbumCard key={album.id} album={album} />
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

export function AlbumsGrid() {
  return <AlbumsGridInner />;
}
