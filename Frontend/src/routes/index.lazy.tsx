import { createLazyFileRoute } from '@tanstack/react-router';
import React, { Suspense } from 'react';
import { HeaderMenu } from "@/components/HeaderMenu";
import { Footer } from "@/components/Footer";
import { HeroHeader } from "@/components/HeroHeader";
import { WelcomeGrid } from "@/components/WelcomeGrid";

const LatestService = React.lazy(() => import("@/components/LatestService").then(m => ({ default: m.LatestService })));
const FeaturedMinistries = React.lazy(() => import("@/components/FeaturedMinistries").then(m => ({ default: m.FeaturedMinistries })));
const NextEvent = React.lazy(() => import("@/components/NextEvent").then(m => ({ default: m.NextEvent })));
const JoinUs = React.lazy(() => import("@/components/JoinUs").then(m => ({ default: m.JoinUs })));

function Home() {
  return (
    <>
      <HeaderMenu />
      <HeroHeader />
      <WelcomeGrid />
      <Suspense fallback={<div style={{ minHeight: '100vh' }} />}>
        <LatestService />
        <FeaturedMinistries />
        <NextEvent />
        <JoinUs />
        <Footer />
      </Suspense>
    </>
  );
}

export const Route = createLazyFileRoute('/')({
  component: Home,
});

