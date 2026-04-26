import { createLazyFileRoute } from '@tanstack/react-router';
import { HeaderMenu } from "@/components/HeaderMenu";
import { Footer } from "@/components/Footer";
import { HeroHeader } from "@/components/HeroHeader";
import { WelcomeGrid } from "@/components/WelcomeGrid";
import { LatestService } from "@/components/LatestService";
import { FeaturedMinistries } from "@/components/FeaturedMinistries";
import { NextEvent } from "@/components/NextEvent";
import { JoinUs } from "@/components/JoinUs";

function Home() {
  return (
    <>
      <HeaderMenu />
      <HeroHeader />
      <WelcomeGrid />
      <LatestService />
      <FeaturedMinistries />
      <NextEvent />
      <JoinUs />
      <Footer />
    </>
  );
}

export const Route = createLazyFileRoute('/')({
  component: Home,
});

