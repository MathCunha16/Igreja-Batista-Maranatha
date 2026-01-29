# ⛪ Sistema de Gerenciamento - Igreja Batista Maranatha

<div align="center">

![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![React](https://img.shields.io/badge/React-18+-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-5+-3178C6?style=for-the-badge&logo=typescript&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-316192?style=for-the-badge&logo=postgresql&logoColor=white)

**Sistema completo para gerenciamento de membros, eventos, cultos, pagamentos e comunicação da igreja.**

[📘 Documentação Backend](./Backend/README.md)

</div>

---

## 📋 Sobre o Projeto

O **Sistema Igreja Batista Maranatha** é uma plataforma completa desenvolvida para modernizar e facilitar a gestão administrativa e comunicação da igreja. O sistema integra funcionalidades essenciais para membros, líderes e administradores, centralizando informações e automatizando processos.

### 🎯 Objetivos

- **Gerenciar membros e usuários** com autenticação segura e controle de acesso
- **Organizar ministérios** e suas lideranças
- **Catalogar cultos** com vídeos, setlists e mensagens
- **Administrar eventos** com sistema de inscrições e venda de ingressos
- **Processar pagamentos** via PIX (integração Asaas)
- **Facilitar comunicação** através de avisos, notícias e pedidos de oração
- **Preservar memórias** com álbuns de fotos e galeria

---

## 🛠 Tecnologias

### Backend _(em desenvolvimento)_
- **Java 17** com **Spring Boot 3.x**
- **PostgreSQL** (banco de dados)
- **MinIO** (armazenamento de arquivos S3-compatible)
- **JWT com RSA** (autenticação)
- **Flyway** (migrations)
- **Testcontainers** (testes de integração)
- **Arquitetura Hexagonal** (Ports & Adapters)

### Frontend _(início em breve)_
- **React 18** com **TypeScript**
- **Tailwind CSS** (estilização)
- **React Router** (navegação)
- **TanStack Query** (gerenciamento de estado)
- **Vite** (build tool)

---

## 🗂 Estrutura do Projeto

```
Igreja-Batista-Maranatha/
├── Backend/              # API REST (Spring Boot) - Em desenvolvimento
│   ├── src/
│   ├── docker-compose.yml
│   └── README.md         # 📘 Documentação completa do backend
│
├── Frontend/             # Interface Web (React) - Início em breve
│   ├── src/
│   └── README.md
│
└── README.md             # Este arquivo
```

---

## 🚀 Funcionalidades

### ✅ Já Implementadas

#### 👤 Autenticação e Usuários
- Registro de novos usuários
- Login com JWT (Access Token + Refresh Token)
- Logout seguro
- Upload de foto de perfil
- Controle de acesso por roles (ADMIN, MEMBER)

#### 📁 Armazenamento
- Upload de arquivos via MinIO
- Geração automática de URLs públicas
- Imagens de perfil padrão

---

### 🔨 Em Desenvolvimento

#### ⛪ Ministérios
- Cadastro e gerenciamento de ministérios
- Atribuição de líderes
- Listagem de membros por ministério

#### 🎤 Cultos e Acervo
- Cadastro de cultos com vídeos (YouTube)
- Setlist de músicas tocadas
- Informações sobre pregadores e temas
- Catálogo de músicas (artista, tom, links)

#### 📅 Eventos
- Criação e gerenciamento de eventos
- Sistema de ingressos (gratuitos ou pagos)
- Inscrições online
- Controle de vagas e listas de espera

#### 💳 Pagamentos
- Integração com **Asaas** (gateway de pagamento)
- Pagamento via **PIX** com QR Code
- Controle de status de pagamento

#### 📰 Comunicação
- Avisos e notícias da igreja
- Destaques na página inicial
- Pedidos de oração (públicos ou anônimos)

#### 📸 Galeria
- Criação de álbuns de fotos
- Upload de múltiplas fotos
- Legendas e ordenação

---

## 🗄 Modelo de Dados

O sistema gerencia as seguintes entidades principais:

| Entidade | Descrição |
|----------|-----------|
| **Users** | Membros, líderes e administradores |
| **Ministries** | Ministérios da igreja (louvor, crianças, etc.) |
| **Cultos** | Registros de cultos com vídeos |
| **Songs** | Catálogo de músicas |
| **Events** | Eventos e conferências |
| **Event Tickets** | Ingressos para eventos |
| **Registrations** | Inscrições em eventos |
| **Payments** | Transações financeiras (PIX via Asaas) |
| **Notices** | Avisos e notícias |
| **Prayer Requests** | Pedidos de oração |
| **Albums** | Álbuns de fotos |
| **Photos** | Fotos individuais |

> 📊 O schema completo está disponível nas migrations em `Backend/src/main/resources/db/migration/`

---

## 🔐 Segurança

- ✅ **Senhas criptografadas** com BCrypt
- ✅ **JWT com assinatura RSA-256**
- ✅ **Refresh tokens** com hash SHA-256
- ✅ **Arquitetura Stateless**
- ✅ **Controle de acesso** baseado em roles
- ✅ **Validação de entrada** em todos os endpoints

---

## 🧪 Testes

O backend possui cobertura de testes com:
- **Testes unitários** (casos de uso)
- **Testes de integração** (controllers, repositories)
- **Testcontainers** (PostgreSQL e MinIO reais)

---

## 📚 Documentação da API

A API possui documentação interativa via **Swagger**:

- **URL**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **Endpoints**: `/api/v1/auth`, `/api/v1/users`, etc.

> 📘 Para instruções de como executar o projeto e configuração completa, consulte o [README do Backend](./Backend/README.md)

---

## 📞 Suporte

Para dúvidas ou problemas, entre em contato:
- **Email**: matheuscunhaprado@proton.me
- **Issues**: [GitHub Issues](https://github.com/MathCunha16/Igreja-Batista-Maranatha/issues)

---

## 👥 Equipe de Desenvolvimento

Desenvolvido com ❤️ pela equipe de tecnologia da **Igreja Batista Maranatha**.

---

<div align="center">

**[⬆ Voltar ao topo](#-sistema-de-gerenciamento---igreja-batista-maranatha)**

</div>
