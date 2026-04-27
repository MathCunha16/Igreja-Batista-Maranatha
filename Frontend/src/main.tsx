import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { MantineProvider, createTheme } from "@mantine/core";
import { Notifications } from "@mantine/notifications";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";

import "@fontsource/inter/400.css";
import "@fontsource/inter/500.css";
import "@fontsource/inter/600.css";
import "@fontsource/inter/700.css";
import "@fontsource/plus-jakarta-sans/600.css";
import "@fontsource/plus-jakarta-sans/700.css";
import "@fontsource/plus-jakarta-sans/800.css";

import "@mantine/core/styles.css";
import "@mantine/notifications/styles.css";
import "./global.css";

import { RouterProvider, createRouter } from '@tanstack/react-router'

// Import the generated route tree
import { routeTree } from './routeTree.gen'
import { NotFoundPage } from './components/NotFoundPage'

// Create a new router instance
const router = createRouter({ 
  routeTree,
  defaultNotFoundComponent: NotFoundPage,
})

// Register the router instance for type safety
declare module '@tanstack/react-router' {
  interface Register {
    router: typeof router
  }
}

const queryClient = new QueryClient();

const theme = createTheme({
  fontFamily: "Inter, sans-serif",
  headings: {
    fontFamily: "Plus Jakarta Sans, sans-serif",
  },

  primaryColor: "vibe-purple",
  primaryShade: 4,

  colors: {
    "vibe-purple": [
      "#F4E6FC",
      "#E3BFF7",
      "#D198F3",
      "#C072EE",
      "#AC58E9",
      "#9840D7",
      "#812CBF",
      "#6A1AA5",
      "#540B8C",
      "#410074",
    ],

    dark: [
      "#C1C2C5",
      "#A6A7AB",
      "#909296",
      "#5C5F66",
      "#373A40",
      "#2C2E33",
      "#1A1A1A",
      "#0A0A0A",
      "#000000",
      "#000000",
    ],
  },

  shadows: {
    glow: "0 0 25px rgba(172, 88, 233, 0.4)",
    "header-glow": "0 4px 30px rgba(0, 0, 0, 0.4)",
    "card-glow": "0 0 0 1px #2C2E4E, 0 4px 12px rgba(0,0,0,0.3)",
  },
});


createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <QueryClientProvider client={queryClient}>
      <MantineProvider
        theme={theme}
        forceColorScheme="dark"
        withGlobalClasses
        withCssVariables
      >
        <Notifications />
        <RouterProvider router={router} />
      </MantineProvider>
    </QueryClientProvider>
  </StrictMode>,
);

