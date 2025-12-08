# Frontend - Igreja Batista Maranatha

Este repositório contém o código-fonte do frontend da aplicação web da Igreja Batista Maranatha. O projeto foi desenvolvido utilizando tecnologias modernas para garantir performance, responsividade e uma experiência de usuário premium.

## 🚧 Status do Projeto

Atualmente, o projeto foca exclusivamente na interface do usuário (Frontend). **O backend ainda não foi implementado.**

> [!NOTE]
> **Sobre os Dados (Mocks):**
> Como não há um backend real conectado no momento, todas as funcionalidades utilizam dados fictícios (mocks) para simular o comportamento da API. Isso permite visualizar exatamente como a aplicação ficará quando estiver integrada ao servidor real.
>
> Os dados simulados podem ser encontrados em: `src/services/api.mock.ts`

## 🚀 Tecnologias Utilizadas

- **[React](https://react.dev/)**: Biblioteca principal para construção da interface.
- **[TypeScript](https://www.typescriptlang.org/)**: Superset do JavaScript que adiciona tipagem estática, garantindo maior segurança e escalabilidade ao código.
- **[Vite](https://vitejs.dev/)**: Build tool que proporciona um ambiente de desenvolvimento extremamente rápido.
- **[Tailwind CSS](https://tailwindcss.com/)**: Framework de CSS utility-first para estilização ágil e consistente.
- **[React Router](https://reactrouter.com/)**: Gerenciamento de rotas e navegação da aplicação.
- **[Lucide React](https://lucide.dev/)**: Biblioteca de ícones moderna e leve.

## ✨ Funcionalidades Implementadas

Até o momento, as seguintes seções foram desenvolvidas:

### 1. Home (`/`)
- Página inicial com design moderno e acolhedor.
- Apresentação visual da identidade da igreja.

### 2. Cultos (`/cultos`)
- **Listagem de Cultos**: Visualização em grid dos cultos passados e futuros.
- **Detalhes do Culto**: Página dedicada para cada culto (`/cultos/:id`), contendo:
  - Player de vídeo (integração simulada com YouTube).
  - Informações sobre o pregador e tema.
  - **Setlist**: Lista das músicas tocadas no culto, com minutagem.

### 3. Eventos (`/eventos`)
- Visualização dos próximos eventos da igreja.

### 4. Institucional (`/sobre`)
- Informações sobre a igreja, história e liderança.

### 5. Autenticação
- Interface de Login simulada.

## 🛠️ Como Rodar o Projeto

Siga os passos abaixo para executar o projeto em sua máquina local:

1. **Clone o repositório:**
   ```bash
   git clone <URL_DO_SEU_REPOSITORIO>
   cd Frontend
   ```

2. **Instale as dependências:**
   ```bash
   npm install
   ```

3. **Inicie o servidor de desenvolvimento:**
   ```bash
   npm run dev
   ```

4. **Acesse a aplicação:**
   Abra seu navegador e acesse `http://localhost:5173` (ou a porta indicada no terminal).

## 📂 Estrutura de Pastas

```
src/
├── assets/         # Imagens e recursos estáticos
├── components/     # Componentes reutilizáveis (Botões, Cards, etc.)
├── features/       # Funcionalidades divididas por domínio (Auth, Cultos, Home, etc.)
├── hooks/          # Custom Hooks do React
├── lib/            # Configurações de bibliotecas (ex: utils do Tailwind)
├── routes/         # Configuração das rotas da aplicação
├── services/       # Serviços de API (incluindo api.mock.ts)
└── types/          # Definições de tipos TypeScript
```

## 🔒 Segurança e Deploy

- Este repositório contém apenas código de frontend.
- **Nenhuma chave de API sensível ou credencial real está exposta no código.**
- O arquivo `.gitignore` está configurado para excluir arquivos de sistema e dependências (`node_modules`, `.env`, etc.).

---

Desenvolvido com 💙 para a Igreja Batista Maranatha.
