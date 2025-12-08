import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { Layout } from './components/layout/Layout';

import { Home } from './features/home/Home';
import { CultosList, CultoDetails } from './features/cultos';

// Placeholder components for routes

const Eventos = () => <div className="container mx-auto py-12"><h1>Eventos Page</h1></div>;
const Membros = () => <div className="container mx-auto py-12"><h1>Área do Membro</h1></div>;
const Contato = () => <div className="container mx-auto py-12"><h1>Contato</h1></div>;
const Login = () => <div className="container mx-auto py-12"><h1>Login</h1></div>;

const queryClient = new QueryClient();

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<Layout />}>
            <Route index element={<Home />} />
            <Route path="cultos" element={<CultosList />} />
            <Route path="cultos/:id" element={<CultoDetails />} />
            <Route path="eventos" element={<Eventos />} />
            <Route path="membros" element={<Membros />} />
            <Route path="contato" element={<Contato />} />
            <Route path="login" element={<Login />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </QueryClientProvider>
  );
}

export default App;
