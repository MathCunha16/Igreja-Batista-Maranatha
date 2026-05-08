import { createLazyFileRoute } from "@tanstack/react-router";
import { lazy, Suspense } from "react";
import { HeaderMenu } from "@/components/HeaderMenu";
import { Footer } from "@/components/Footer";
import { Center, Loader } from "@mantine/core";

const AlbumsGrid = lazy(() =>
  import("@/features/albums/components/AlbumsGrid").then((m) => ({
    default: m.AlbumsGrid,
  })),
);

function GaleriaPage() {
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
          <AlbumsGrid />
        </Suspense>
      </main>

      <Footer />
    </>
  );
}

export const Route = createLazyFileRoute("/galeria/")(
  { component: GaleriaPage },
);
