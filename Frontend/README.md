# Igreja Batista Maranatha - Frontend

Este repositório contém o código-fonte do front-end da plataforma da Igreja Batista Maranatha. O projeto foi projetado com foco em alta performance, arquitetura baseada em domínios (features), consumo seguro de APIs e uma interface de usuário moderna sob o paradigma *Suspense-first*.

## Sumário

1. [Visão Geral](#visão-geral)
2. [Stack Tecnológica](#stack-tecnológica)
3. [Arquitetura e Organização de Diretórios](#arquitetura-e-organização-de-diretórios)
4. [Mapeamento de Domínios (Features)](#mapeamento-de-domínios-features)
5. [Decisões Técnicas e Arquiteturais](#decisões-técnicas-e-arquiteturais)
    - [Integração de API e Cliente HTTP](#integração-de-api-e-cliente-http)
    - [Fluxo Concorrente de Atualização de Token (Refresh Token)](#fluxo-concorrente-de-atualização-de-token-refresh-token)
    - [Arquitetura de Consumo de Eventos em Tempo Real (SSE)](#arquitetura-de-consumo-de-eventos-em-tempo-real-sse)
    - [Gerenciamento de Estado de Pagamento PIX e Polling](#gerenciamento-de-estado-de-pagamento-pix-e-polling)
    - [Redirecionamento Inteligente de Limitação e Erros Globais](#redirecionamento-inteligente-de-limitação-e-erros-globais)
6. [Regras de Negócio Aplicadas no Frontend](#regras-de-negócio-aplicadas-no-frontend)
    - [Restrição de Cadastro Completo para Inscrições](#restrição-de-cadastro-completo-para-inscrições)
    - [Fluxo Híbrido de Inscrição (Membro vs Visitante/Guest)](#fluxo-híbrido-de-inscrição-membro-vs-visitante-guest)
    - [Proteção de Dados Pessoais (PII) e Máscaras](#proteção-de-dados-pessoais-pii-e-máscaras)
7. [Sistema de Design e Interface de Usuário](#sistema-de-design-e-interface-de-usuário)
8. [Configuração do Ambiente e Execução Local](#configuração-do-ambiente-e-execução-local)

---

## Visão Geral

O objetivo principal desta aplicação é descentralizar e automatizar os fluxos administrativos e pastorais da igreja, facilitando a interação dos membros com eventos, cultos e ministérios, além de fornecer aos administradores ferramentas integradas de moderação, uploads complexos de mídia e controle de acesso via leitura de códigos QR.

---

## Stack Tecnológica

A stack do projeto é composta pelas seguintes ferramentas:

*   **Core**: React 19 (com suporte a concorrência e Suspense nativos) e TypeScript (tipagem estática estrita).
*   **Ferramenta de Build**: Vite 7 (Hot Module Replacement extremamente rápido e otimização de bundles).
*   **Gerenciamento de Rotas**: TanStack Router 1.x (roteamento baseado em arquivos com tipagem estática ponta a ponta para caminhos e query parameters).
*   **Gerenciamento de Estado Assíncrono (Data Fetching)**: TanStack Query (React Query) v5 (estratégia de caching e sincronização focada em *Suspense-first*).
*   **Gerenciamento de Estado Global**: Zustand 5 (armazena estados leves e persistentes, como dados de sessão do usuário).
*   **Biblioteca de UI**: Mantine v8 (componentes acessíveis com temas escuros forçados nativos e controle extensivo de propriedades CSS).
*   **Estilização**: CSS Modules (arquivos `.module.css` dedicados por componente, evitando colisões de classes globais).
*   **Manipulação de Mídia**: React Easy Crop (módulo para corte dinâmico de thumbnails e imagens de perfil).
*   **Leitura de QR Codes**: Yudiel React QR Scanner (captura por câmera para validação de ingressos).
*   **Arrastar e Soltar**: Hello-Pangea DnD (fork ativamente mantido do react-beautiful-dnd, utilizado no reordenamento do setlist de músicas).

---

## Arquitetura e Organização de Diretórios

A base de código segue um padrão arquitetural orientado a domínios de negócio (*Feature-based structure*). Toda a lógica específica de um domínio reside em subpastas isoladas, reduzindo o acoplamento temporal e estrutural do projeto.

```
src/
├── api/                       # Cliente HTTP base e interceptors globais
├── assets/                    # Imagens, fontes e recursos estáticos do frontend
├── components/                # Componentes globais e reutilizáveis (Header, Footer, SuspenseLoader)
├── features/                  # Módulos de domínio de negócio isolados
│   ├── {feature-name}/
│   │   ├── api/               # Chamadas à API isoladas por feature
│   │   ├── components/        # Componentes visuais acoplados exclusivamente àquela feature
│   │   ├── hooks/             # Custom hooks para encapsular buscas e mutações
│   │   └── types/             # Interfaces e tipos de dados do domínio
│   │   └── index.ts           # Ponto de exportação pública da feature
├── routes/                    # Definições de rotas físicas com TanStack Router
├── store/                     # Stores globais do Zustand
├── utils/                     # Funções utilitárias e máscaras de inputs
├── global.css                 # Estilos globais e variáveis de design
└── main.tsx                   # Ponto de entrada do React
```

### Apelidos de Importação (Aliases)

O projeto obriga o uso de aliases definidos no `tsconfig.json` para evitar caminhos relativos complexos (`../../`):
*   `@/*` mapeia para `src/*`
*   `~types/*` mapeia para `src/types/*`
*   `~components/*` mapeia para `src/components/*`
*   `~features/*` mapeia para `src/features/*`

---

## Mapeamento de Domínios (Features)

A plataforma é subdividida em 12 submódulos funcionais dentro de `src/features/`:

1.  **admin**: Componentes e layouts específicos do painel do administrador (ex: painel lateral de navegação e layouts restritos).
2.  **albums**: Galeria de fotos da igreja. Permite aos administradores criar álbuns de fotos e realizar uploads sequenciais assíncronos. Integra com uma API de importação do Google Photos via Server-Sent Events.
3.  **auth**: Controla o fluxo de autenticação, login, recuperação de senhas, validação de e-mails e redefinição de credenciais de acesso.
4.  **billing**: Gerencia a geração de faturas e cobranças. É responsável pela interface de pagamento via PIX, exibindo QR Codes e gerenciando o tempo limite de pagamento.
5.  **cultos**: Cadastro e exibição das reuniões públicas (cultos). Contém a descrição dos preletores, links das transmissões ao vivo gravadas no YouTube, arquivos anexados de esboços de sermões e a gestão do setlist de cânticos executados na data.
6.  **events**: Gerenciamento de eventos locais da igreja, datas, locais, imagens de divulgação e configuração dos lotes de ingressos disponíveis.
7.  **ministries**: Divisão interna de ministérios (ex: louvor, mídia, infantil, jovens). Exibe os membros de cada ministério e permite que líderes designem papéis e atualizem permissões.
8.  **notices**: Mural de avisos digitais com upload de banners informativos, datas de expiração do aviso e formatação textual.
9.  **prayer-requests**: Central de pedidos de oração. Possibilita que membros criem pedidos (públicos ou restritos à liderança) e permite que a administração os modere e aprove antes da exibição no mural comunitário.
10. **registrations**: Gerenciamento de inscrições de usuários em eventos da igreja. Controla se o ingresso é gratuito ou pago, código de acesso e geração do bilhete.
11. **songs**: Cadastro de músicas, letras, cifras e artistas. Utilizado para alimentar a setlist dos cultos.
12. **users**: Perfil do usuário logado, upload de foto de perfil e listagem administrativa de usuários ativos e seus papéis no sistema.

---

## Decisões Técnicas e Arquiteturais

### Integração de API e Cliente HTTP

Toda a comunicação com o servidor backend é centralizada no cliente Axios instanciado em [client.ts](file:///home/cunha/Documentos/Programacao/Igreja-Batista-Maranatha/Frontend/src/api/client.ts). As chamadas nunca são feitas diretamente de dentro dos componentes visuais. Em vez disso, seguem o seguinte fluxo de abstração:

$$\text{Componente Visou} \rightarrow \text{Custom Hook (React Query)} \rightarrow \text{API Layer (Feature)} \rightarrow \text{Client HTTP}$$

Os erros são normalizados no interceptor de resposta do Axios utilizando a classe customizada `ApiError`:

```typescript
export class ApiError extends Error {
  status: number;
  payload: unknown;

  constructor(message: string, status: number, payload: unknown = null) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.payload = payload;
  }
}
```

### Fluxo Concorrente de Atualização de Token (Refresh Token)

Para garantir uma experiência de uso ininterrupta, o front-end implementa um controle de concorrência e enfileiramento de requisições bloqueadas por expiração de token (erro HTTP `401 Unauthorized`).

Se várias requisições paralelas falham simultaneamente com erro `401`, apenas **uma** requisição de atualização (POST `/auth/refresh-token`) é despachada ao servidor. Enquanto essa chamada está pendente, o cliente ativa um semáforo visual (`isRefreshing = true`) e coloca as demais requisições na fila de espera `failedQueue`.

*   **Se a atualização for bem-sucedida**: Os novos tokens de acesso (`accessToken`) e atualização (`refreshToken`) são persistidos no armazenamento local e sincronizados dinamicamente na store Zustand do usuário (evitando dependências circulares com importações sob demanda). Em seguida, todas as chamadas enfileiradas na `failedQueue` são refeitas com o novo cabeçalho de autorização.
*   **Se a atualização falhar** (ex: token de refresh expirado): A sessão local é invalidada, o armazenamento local é limpo e um evento nativo do navegador (`auth-expired`) é disparado para que a aplicação force o redirecionamento ao `/login`.

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Page as Componente React
    participant API as Cliente Axios (client.ts)
    participant Server as Servidor Backend

    Page->>API: Chamadas Paralelas (Req A, Req B)
    API->>Server: Envia requisições com Token Antigo
    Server-->>API: Retorna 401 Unauthorized (Ambos)
    
    Note over API: Identifica primeiro erro 401. <br/>Define isRefreshing = true.<br/>Enfileira Req B na failedQueue.
    
    API->>Server: POST /auth/refresh-token (Apenas 1 vez)
    Server-->>API: Retorna novos tokens (Access & Refresh)
    
    Note over API: Atualiza Zustand Store & LocalStorage.<br/>Processa failedQueue.
    
    API->>Server: Reenvia Req A com Novo Token
    API->>Server: Reenvia Req B (enfileirada) com Novo Token
    Server-->>API: Retorna Sucesso (200 OK)
    API-->>Page: Entrega dados atualizados para a UI
```

### Arquitetura de Consumo de Eventos em Tempo Real (SSE)

O recurso de importação automatizada de fotos do Google Photos para um álbum da galeria é assíncrono no servidor devido ao volume de dados. Para exibir o progresso e o status da importação em tempo real no painel administrativo sem recorrer a consultas contínuas (polling), o front-end consome eventos SSE (Server-Sent Events) através do endpoint `/notifications/photo-importer/subscribe`.

Como o objeto nativo `EventSource` dos navegadores não permite o envio de cabeçalhos de autenticação personalizados (como `Authorization: Bearer <token>`), o projeto implementa uma conexão customizada por meio do método nativo `fetch`. O hook [usePhotoImportSse.ts](file:///home/cunha/Documentos/Programacao/Igreja-Batista-Maranatha/Frontend/src/features/albums/hooks/usePhotoImportSse.ts) faz uma requisição HTTP tradicional habilitando o cabeçalho `Accept: text/event-stream` e realiza a leitura incremental da resposta usando a API de streams do navegador:

```typescript
const response = await fetch(url, { headers, method: "GET" });
const reader = response.body?.getReader();
const decoder = new TextDecoder();
let buffer = "";

while (true) {
  const { value, done } = await reader.read();
  if (done) break;

  buffer += decoder.decode(value, { stream: true });
  const lines = buffer.split("\n");
  buffer = lines.pop() || "";

  for (const line of lines) {
    const trimmed = line.trim();
    if (trimmed.startsWith("data:")) {
      const dataContent = trimmed.slice(5).trim();
      if (dataContent === "connected") continue;
      
      const eventData = JSON.parse(dataContent);
      if (eventData.albumId === albumId) {
        onImportFinished(eventData.status, eventData.errorMessage);
      }
    }
  }
}
```

Esta abordagem une os benefícios de tempo real do SSE à segurança exigida pela aplicação ao validar a sessão do administrador na origem da assinatura do fluxo de dados.

### Gerenciamento de Estado de Pagamento PIX e Polling

Ao finalizar uma inscrição paga para um evento, o usuário é direcionado para a tela de pagamento em [PixPaymentPage.tsx](file:///home/cunha/Documentos/Programacao/Igreja-Batista-Maranatha/Frontend/src/features/billing/components/PixPaymentPage.tsx). Esta página gerencia dois comportamentos assíncronos cruciais para a estabilidade do sistema:

1.  **Countdown de Expiração**: Um cronômetro local baseado no hook `useCountdown` calcula a diferença de milissegundos entre o tempo atual do cliente e a data limite de expiração retornada pela API do PIX (`expirationDate`). Quando chega a zero, o componente invalida o QR Code visualmente, bloqueia a cópia do código e orienta o usuário a refazer o pedido.
2.  **Polling Inteligente e Condicional**: Em vez de fazer atualizações globais ou sobrecarregar o servidor com consultas eternas, o hook `useBillingStatus` realiza requisições a cada 5 segundos buscando o status atual da cobrança. O polling é ativado e mantido **apenas se** o status atual for igual a `'PENDING'`. Assim que o backend confirma o recebimento (`PAID`) ou expiração do título (`FAILED`), a função do intervalo retorna `false`, interrompendo o ciclo de requisições em segundo plano imediatamente:

```typescript
export function useBillingStatus(billingId: string, isGuest = false) {
  return useQuery({
    queryKey: ['billing', billingId, 'status', isGuest],
    queryFn: () => isGuest ? billingApi.getGuestById(billingId) : billingApi.getById(billingId),
    refetchInterval: (query) => {
      const status = query.state.data?.status;
      if (status === 'PENDING') return 5000; // Mantém o polling a cada 5s
      return false; // Desativa o polling assim que muda de pendente
    },
    staleTime: 0,
  });
}
```

### Redirecionamento Inteligente de Limitação e Erros Globais

Para proteger a integridade do sistema contra ataques distribuídos ou indisponibilidade temporária de infraestrutura, o front-end conta com uma camada global de tratamento no interceptor de resposta do Axios. 

*   Caso o servidor retorne o código `429 Too Many Requests`, a requisição é abortada e a janela do usuário é redirecionada de forma imperativa para a rota física `/429` (exibindo uma tela customizada de limite excedido).
*   Se ocorrer uma falha total de conexão de rede (`ERR_NETWORK`) ou o código HTTP `503 Service Unavailable` em uma requisição que **não seja** de login, o interceptor redireciona o fluxo globalmente para `/503` (Página de manutenção/indisponibilidade temporária).
*   Se essas mesmas falhas de rede ocorrerem especificamente em uma tentativa de autenticação na rota `/auth/login`, o sistema interpreta que o usuário pode ter sido limitado temporariamente pela rede Cloudflare durante a entrada de credenciais, direcionando-o preventivamente para `/429` para resguardar as rotas da API de autenticação.

---

## Regras de Negócio Aplicadas no Frontend

### Restrição de Cadastro Completo para Inscrições

Para se inscrever em qualquer evento promovido pela igreja, as regras de conformidade exigem que o usuário tenha um perfil completo, contendo necessariamente **Telefone** e **CPF** válidos. O front-end valida essa regra por meio da função utilitária `isProfileComplete`:

```typescript
export function isProfileComplete(user: UserDetailResponse): boolean {
  return !!user.phone && !!user.cpf;
}
```

*   Se o usuário estiver autenticado e possuir perfil completo, a inscrição é aberta em um modal simplificado na mesma tela, garantindo a sua vaga instantaneamente.
*   Se o perfil estiver incompleto, a aplicação detecta o estado e redireciona o usuário para o fluxo de checkout externo em `/ingresso/$eventId/$ticketId`.

### Fluxo Híbrido de Inscrição (Membro vs Visitante/Guest)

O checkout implementado em [GuestCheckoutPage.tsx](file:///home/cunha/Documentos/Programacao/Igreja-Batista-Maranatha/Frontend/src/features/registrations/components/GuestCheckoutPage.tsx) suporta de forma transparente duas personas:

*   **Modo Incompleto (`incomplete-profile`)**: Destinado a usuários que já têm conta no sistema (logados), mas não possuem telefone ou CPF. O formulário pula a etapa de credenciais e exibe diretamente a tela de preenchimento dos dados complementares. Os dados digitados são sincronizados automaticamente no cadastro permanente do usuário ao confirmar a inscrição.
*   **Modo Visitante (`guest`)**: Destinado a pessoas sem cadastro. O formulário é dividido em duas etapas consecutivas:
    1.  **Criação de Conta**: Nome completo, e-mail e uma nova senha.
    2.  **Dados Fiscais e de Contato**: CPF, telefone de contato e código de acesso (se exigido pelo lote).
    
    Após submeter o formulário de visitante com sucesso, o front-end executa a função de início de sessão automática (`autoLoginAfterGuest`), autenticando o usuário recém-criado em segundo plano. Essa ação é necessária para que o usuário possa acessar o endpoint autenticado de pagamentos (`/billings/{id}`) e ver seu QR Code do PIX imediatamente, sem precisar preencher a tela de login manualmente no meio da transação.

### Proteção de Dados Pessoais (PII) e Máscaras

Para resguardar dados de identificação pessoal (PII) e evitar vazamento de CPF ou números de telefone na tela, o utilitário [masks.ts](file:///home/cunha/Documentos/Programacao/Igreja-Batista-Maranatha/Frontend/src/utils/masks.ts) implementa máscaras reativas de digitação. 

O formatador de CPF foi projetado para conviver com a política de privacidade do backend, que oculta parte dos caracteres em requisições de consulta (exibindo dados no formato `***.***.141-**`). A máscara do front-end identifica a presença de asteriscos e desabilita a formatação ou limpeza forçada de dígitos que quebraria o input:

```typescript
export function formatCpf(value: string): string {
  if (value.includes('*')) return value; // Preserva o mascaramento vindo do servidor
  
  const digits = value.replace(/\D/g, '').slice(0, 11);
  if (digits.length <= 3) return digits;
  if (digits.length <= 6) return `${digits.slice(0, 3)}.${digits.slice(3)}`;
  if (digits.length <= 9) return `${digits.slice(0, 3)}.${digits.slice(3, 6)}.${digits.slice(6)}`;
  return `${digits.slice(0, 3)}.${digits.slice(3, 6)}.${digits.slice(6, 9)}-${digits.slice(9)}`;
}
```

---

## Sistema de Design e Interface de Usuário

O projeto segue um guia de estilo focado em interfaces elegantes e escuras por padrão (*Dark mode by default*), evitando cores genéricas. As diretrizes visuais incluem:

*   **Paleta de Cores baseada em HSL**:
    *   Foco em tons de roxo vibrante (`vibe-purple`) com gradações de lilás luminoso até roxo profundo.
    *   Tons de cinza escuros e pretos absolutos para fundos, minimizando a fadiga ocular.
*   **Efeitos Visuais Premium**:
    *   **Glassmorphism**: Aplicação de painéis translúcidos com desfoque de fundo (`backdrop-filter: blur(12px)`) e bordas finas com baixa opacidade para simular profundidade de camadas física.
    *   **Neumorphism e Glows**: Utilização de sombras decorativas e brilho de neon roxo em cartões de destaque e botões de ação primários (`box-shadow: 0 0 25px rgba(172, 88, 233, 0.4)`).
*   **Tipografia**:
    *   Uso de fontes importadas via `@fontsource`. A família **Plus Jakarta Sans** é aplicada exclusivamente a títulos e chamadas principais devido ao seu aspecto limpo e moderno. A família **Inter** é encarregada de exibir textos corridos, dados, formulários e descrições, garantindo legibilidade otimizada em telas de baixa resolução.

---

## Configuração do Ambiente e Execução Local

### Pré-requisitos

Certifique-se de possuir instalado em sua máquina local:
*   [Node.js](https://nodejs.org/) (versão LTS 20 ou superior recomendada)
*   Gerenciador de pacotes npm (nativo do Node.js) ou yarn

### Variáveis de Ambiente

Crie um arquivo `.env` na raiz do diretório do front-end com a seguinte chave de configuração:

```env
VITE_API_URL=http://localhost:8080/api/v1
```

*(Substitua o endereço acima pelo IP ou domínio do servidor de desenvolvimento correspondente).*

### Instalação de Dependências

Instale os módulos do projeto executando o comando no terminal:

```bash
npm install
```

### Inicialização do Servidor de Desenvolvimento

Execute a aplicação localmente utilizando o servidor interno do Vite:

```bash
npm run dev
```

Após o início do serviço, o terminal exibirá a porta local ativa (normalmente [http://localhost:5173](http://localhost:5173)) para visualização no navegador.

### Geração de Build para Produção

Para validar a tipagem estática e gerar os arquivos estáticos otimizados na pasta `dist/`:

```bash
npm run build
```
