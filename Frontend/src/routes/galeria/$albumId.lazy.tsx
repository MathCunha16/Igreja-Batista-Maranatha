import { createLazyFileRoute } from "@tanstack/react-router";
import { lazy, Suspense } from "react";
import { HeaderMenu } from "@/components/HeaderMenu";
import { Footer } from "@/components/Footer";
import { Center, Loader } from "@mantine/core";

const AlbumDetail = lazy(() =>
  import("@/features/albums/components/AlbumDetail").then((m) => ({
    default: m.AlbumDetail,
  })),
);

function AlbumDetailPage() {
  const { albumId } = Route.useParams();

  return (
    <>
      <HeaderMenu />

      <main style={{ minHeight: "calc(100vh - 300px)" }}>
        <Suspense
          fallback={
            <Center py={100}>
              <Loader color="vibe-purple" type="bars" />
            </Center>
          }
        >
          <AlbumDetail albumId={albumId} />
        </Suspense>
      </main>

      <Footer />
    </>
  );
}

export const Route = createLazyFileRoute("/galeria/$albumId")(
  { component: AlbumDetailPage },
);
