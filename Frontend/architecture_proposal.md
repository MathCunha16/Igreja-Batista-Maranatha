# Proposta de Arquitetura Frontend - Igreja Batista Maranatha

Esta proposta detalha a estrutura de pastas e a modelagem de dados para o frontend do projeto, visando escalabilidade, manutenção e alinhamento com o backend Java.

## 1. Estrutura de Pastas (Feature-Based)

A estrutura segue o padrão "Feature-Based", onde o código é organizado por funcionalidades de negócio, mantendo arquivos relacionados próximos.

```
src/
├── assets/                 # Imagens, fontes, ícones estáticos
├── components/             # Componentes UI compartilhados (Botões, Inputs, Cards genéricos)
│   ├── ui/                 # Componentes do Shadcn/UI (Button, Dialog, etc.)
│   └── layout/             # Componentes de layout (Header, Footer, Sidebar)
├── config/                 # Configurações globais (variáveis de ambiente, constantes)
├── features/               # Módulos de funcionalidades (O CORAÇÃO DO SISTEMA)
│   ├── auth/               # Autenticação e Usuário
│   │   ├── components/     # Componentes específicos de Auth (LoginForm, RegisterForm)
│   │   ├── hooks/          # Hooks específicos (useAuth, useLogin)
│   │   ├── services/       # Chamadas API de Auth
│   │   └── types/          # Tipos específicos de Auth
│   ├── cultos/             # Funcionalidade de Cultos (Acervo)
│   │   ├── components/     # (CultoCard, VideoPlayer, Setlist)
│   │   ├── hooks/          # (useCultos, useCultoDetail)
│   │   ├── services/       # (getCultos, getCultoById)
│   │   └── types/          # (Culto, Musica)
│   ├── eventos/            # Funcionalidade de Eventos
│   │   ├── components/     # (EventoCard, InscricaoModal)
│   │   ...
│   └── institucional/      # Páginas estáticas (Sobre, Contato)
├── hooks/                  # Hooks globais compartilhados (ex: useDebounce, useTheme)
├── lib/                    # Configurações de bibliotecas (axios, react-query client, utils gerais)
├── routes/                 # Definição das rotas da aplicação
├── services/               # Serviços globais ou base (api client)
│   └── api.mock.ts         # Mock dos dados para desenvolvimento sem backend
├── types/                  # Tipos globais compartilhados (API Response wrapper, UserRole)
├── App.tsx                 # Componente raiz
└── main.tsx                # Ponto de entrada
```

## 2. Modelagem de Dados (TypeScript Interfaces)

Estas interfaces servirão de contrato para o Backend Java.

### Entidades Principais

#### 1. Usuário (`Usuario`)
Representa um membro ou administrador do sistema.

```typescript
// src/features/auth/types/index.ts

export type UserRole = 'MEMBER' | 'ADMIN';

export interface Usuario {
  id: number;
  nome: string;
  email: string;
  telefone?: string;
  dataNascimento?: string; // ISO Date string (YYYY-MM-DD)
  role: UserRole;
  avatarUrl?: string;
  createdAt: string; // ISO DateTime
}

export interface AuthResponse {
  token: string;
  user: Usuario;
}
```

#### 2. Música (`Musica`)
Representa um louvor que pode ser tocado em cultos.

```typescript
// src/features/cultos/types/index.ts

export interface Musica {
  id: number;
  titulo: string;
  artista: string; // Cantor ou Banda original
  tom?: string; // Ex: "G", "Cm" (Útil para músicos, opcional para membros)
  linkSpotify?: string;
  linkYoutube?: string;
}
```

#### 3. Culto (`Culto`)
Representa um serviço religioso gravado.

```typescript
// src/features/cultos/types/index.ts

export interface Culto {
  id: number;
  data: string; // ISO DateTime (ex: "2023-10-29T19:00:00")
  titulo: string; // Ex: "Culto de Domingo - A Fé que Move Montanhas"
  descricao?: string;
  pregador: string; // Nome do pastor ou convidado
  youtubeVideoId: string; // ID do vídeo no YouTube (ex: "dQw4w9WgXcQ")
  thumbnailUrl: string; // Capa do vídeo
  
  // Lista de músicas tocadas neste culto específico
  setlist: CultoMusica[]; 
}

// Relacionamento Culto <-> Música (pode ter ordem específica no culto)
export interface CultoMusica {
  musica: Musica;
  ordem: number; // 1, 2, 3...
  minutoInicio?: string; // Opcional: "00:15:30" para linkar direto no vídeo
}
```

#### 4. Evento (`Evento`)
Eventos futuros da igreja.

```typescript
// src/features/eventos/types/index.ts

export interface Evento {
  id: number;
  titulo: string;
  descricao: string;
  dataInicio: string; // ISO DateTime
  dataFim?: string;   // ISO DateTime
  local: string;      // Ex: "Templo Principal", "Salão de Festas"
  imagemUrl?: string;
  capacidadeMaxima?: number;
  totalInscritos: number;
  permiteInscricao: boolean;
}

export interface Inscricao {
  id: number;
  eventoId: number;
  usuarioId: number;
  dataInscricao: string;
  status: 'CONFIRMADO' | 'CANCELADO' | 'FILA_ESPERA';
}
```

## 3. Próximos Passos

1.  **Aprovação:** Aguardo seu "De acordo" para esta estrutura.
2.  **Setup:** Inicializarei o projeto com Vite, Tailwind e as bibliotecas necessárias.
3.  **Mock:** Criarei o `api.mock.ts` com dados fictícios baseados nessas interfaces para começar o desenvolvimento visual.
