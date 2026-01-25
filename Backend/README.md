# 📘 Backend - API Igreja Batista Maranatha

## 📑 Índice

1. [Visão Geral](#-visão-geral)
2. [Tecnologias Utilizadas](#-tecnologias-utilizadas)
3. [Arquitetura do Projeto](#-arquitetura-do-projeto)
4. [Pré-requisitos](#-pré-requisitos)
5. [Configuração do Ambiente](#-configuração-do-ambiente)
   - [5.1. Clonar o Repositório](#51-clonar-o-repositório)
   - [5.2. Configurar PostgreSQL e MinIO](#52-configurar-postgresql-e-minio)
   - [5.3. Gerar Chaves RSA (PEM)](#53-gerar-chaves-rsa-pem)
   - [5.4. Configurar Variáveis de Ambiente](#54-configurar-variáveis-de-ambiente)
6. [Como Executar o Projeto](#-como-executar-o-projeto)
7. [Executar Testes](#-executar-testes)
8. [Estrutura de Pastas](#-estrutura-de-pastas)
9. [Endpoints Principais da API](#-endpoints-principais-da-api)
10. [Documentação Swagger](#-documentação-swagger)
11. [Migrações de Banco de Dados (Flyway)](#-migrações-de-banco-de-dados-flyway)
12. [Armazenamento de Arquivos (MinIO)](#-armazenamento-de-arquivos-minio)
13. [Boas Práticas e Padrões](#-boas-práticas-e-padrões)

---

## 🌟 Visão Geral

Esta é a API REST do sistema de gerenciamento da **Igreja Batista Maranatha**, desenvolvida com **Spring Boot** seguindo os princípios da **Arquitetura Hexagonal (Ports & Adapters)**. 

A API oferece funcionalidades para:
- ✅ **Autenticação e Autorização** com JWT (Access Token + Refresh Token)
- ✅ **Gerenciamento de Usuários** (criação, consulta, upload de foto de perfil)
- ✅ **Armazenamento de Arquivos** via MinIO
- ✅ **Controle de Acesso** baseado em Roles (ADMIN, MEMBER)
- ✅ **Documentação Automática** via Swagger/OpenAPI
- ✅ **Testes de Integração** com Testcontainers

---

## 🛠 Tecnologias Utilizadas

| Tecnologia | Versão | Descrição |
|-----------|--------|-----------|
| **Java** | 17+ | Linguagem de programação |
| **Spring Boot** | 3.x | Framework principal |
| **Spring Security** | 6.x | Autenticação e autorização |
| **Spring Data JPA** | 3.x | Persistência de dados |
| **PostgreSQL** | 17 | Banco de dados relacional |
| **Flyway** | - | Versionamento de schema do banco |
| **MinIO** | - | Object Storage (S3-compatible) |
| **JWT (Nimbus JOSE)** | - | Geração e validação de tokens JWT com RSA |
| **Gradle** | 8.x | Build tool |
| **Testcontainers** | - | Testes de integração com containers Docker |
| **Swagger/OpenAPI** | 3.x | Documentação interativa da API |
| **MapStruct** | - | Mapeamento de DTOs |
| **BCrypt** | - | Hash de senhas |

---

## 🏗 Arquitetura do Projeto

O projeto segue a **Arquitetura Hexagonal (Ports & Adapters)**, que separa a lógica de negócio das dependências externas:

```
Backend/
├── src/main/java/br/com/maranatha/
│   ├── domain/                    # Camada de Domínio (Entidades de Negócio)
│   │   ├── model/                 # User, RefreshToken, etc.
│   │   └── model/enums/           # UserRole, etc.
│   │
│   ├── application/               # Camada de Aplicação (Casos de Uso)
│   │   ├── port/in/               # Portas de Entrada (Interfaces dos Use Cases)
│   │   ├── port/out/              # Portas de Saída (Interfaces de Repositórios, etc.)
│   │   └── impl/                  # Implementação dos Use Cases
│   │
│   ├── adapter/                   # Camada de Adaptadores
│   │   ├── in/web/                # Adaptadores de Entrada (Controllers REST)
│   │   │   ├── auth/              # AuthController, DTOs
│   │   │   └── user/              # UserController, DTOs
│   │   └── out/                   # Adaptadores de Saída
│   │       ├── persistence/       # Adaptadores JPA (Entities, Repositories)
│   │       └── security/          # JwtAdapter, PasswordEncoder
│   │
│   └── infrastructure/            # Camada de Infraestrutura
│       ├── configuration/         # Configurações do Spring (Beans, Security)
│       ├── security/              # Handlers customizados de segurança
│       └── persistence/           # Seeders, inicializadores
│
└── src/main/resources/
    ├── application.yaml           # Configuração principal
    ├── application-dev.yml        # Configuração de desenvolvimento
    ├── application-prod.yml       # Configuração de produção
    ├── db/migration/              # Scripts Flyway
    └── keys/                      # Chaves RSA (público e privado)
        ├── public_key.pem
        └── private_key.pem
```

### Explicação das Camadas:

- **Domain**: Contém as entidades de negócio puras (sem dependências externas)
- **Application**: Lógica de aplicação (casos de uso), orquestra o domínio
- **Adapter**: Adaptadores que conectam o mundo externo ao domínio
  - **in/web**: Controllers REST que recebem requisições HTTP
  - **out**: Implementações de repositórios, integrações externas
- **Infrastructure**: Configurações do framework (Spring, Security, etc.)

---

## ✅ Pré-requisitos

Antes de começar, certifique-se de ter instalado:

- ☑️ **Java 17+** ([Download](https://adoptium.net/))
- ☑️ **Gradle 8.x** (ou use o wrapper `./gradlew`)
- ☑️ **Docker & Docker Compose** ([Download](https://www.docker.com/))
- ☑️ **OpenSSL** (para gerar chaves RSA)

---

## ⚙️ Configuração do Ambiente

### 5.1. Clonar o Repositório

```bash
git clone https://github.com/MathCunha16/Igreja-Batista-Maranatha.git
cd Igreja-Batista-Maranatha/Backend
```

### 5.2. Configurar PostgreSQL e MinIO

O projeto já possui um arquivo `docker-compose.yml` configurado com **PostgreSQL** e **MinIO**.

#### Subir os containers:

```bash
docker-compose up -d
```

Isso iniciará:
- **PostgreSQL** na porta `5432`
- **MinIO** nas portas `9000` (API) e `9001` (Console)

#### Configurar o bucket no MinIO:

1. Acesse o console do MinIO: [http://localhost:9001](http://localhost:9001)
2. Faça login com as credenciais:
   - **Usuário**: `admin`
   - **Senha**: `password123`
3. Crie um bucket chamado `maranatha-storage`
4. (Opcional) Configure o bucket como público se quiser acesso direto às imagens

#### Verificar se os containers estão rodando:

```bash
docker-compose ps
```

#### Parar os containers:

```bash
docker-compose down
```

#### Parar e remover volumes (CUIDADO - apaga os dados):

```bash
docker-compose down -v
```

### 5.3. Gerar Chaves RSA (PEM)

O projeto utiliza **chaves RSA no formato PEM** para assinar e validar tokens JWT. Você precisa gerar um par de chaves (pública e privada).

#### Passos para gerar as chaves:

1. **Navegue até a pasta de resources**:

```bash
cd src/main/resources
mkdir -p keys
cd keys
```

2. **Gere a chave privada RSA (2048 bits)**:

```bash
openssl genrsa -out private_key.pem 2048
```

3. **Extraia a chave pública correspondente**:

```bash
openssl rsa -in private_key.pem -pubout -out public_key.pem
```

4. **Verifique os arquivos criados**:

```bash
ls -lh
# Você deve ver:
# private_key.pem (chave privada)
# public_key.pem (chave pública)
```

⚠️ **IMPORTANTE**: 
- **NUNCA** commite a chave privada (`private_key.pem`) no Git!
- Adicione `src/main/resources/keys/*.pem` ao `.gitignore`
- Em produção, use variáveis de ambiente ou um gerenciador de segredos (AWS Secrets Manager, Vault, etc.)

#### Exemplo de `.gitignore` para as chaves:

```gitignore
# Chaves RSA (NÃO COMMITTAR)
src/main/resources/keys/*.pem
```

### 5.4. Configurar Variáveis de Ambiente

O projeto usa variáveis de ambiente para configurações sensíveis. Crie um arquivo `.env` na raiz do Backend (ou configure no sistema):

```bash
# Profile do Spring
SPRING_PROFILES_ACTIVE=dev

# Banco de Dados (PostgreSQL)
DB_HOST=localhost
DB_PORT=5432
DB_NAME=maranatha_db
DB_USERNAME=postgres
DB_PASSWORD=postgres

# MinIO (Object Storage)
MINIO_URL=http://localhost:9000
MINIO_ACCESS_KEY=admin
MINIO_SECRET_KEY=password123
MINIO_BUCKET_NAME=maranatha-storage
STORAGE_PUBLIC_URL=http://localhost:9000/maranatha-storage

# JWT (Chaves RSA)
JWT_PUBLIC_KEY_PATH=classpath:keys/public_key.pem
JWT_PRIVATE_KEY_PATH=classpath:keys/private_key.pem

# SonarQube (Análise de Código - Opcional)
SONAR_TOKEN=seu_token_sonarqube
SONAR_PORT=9000
```

Ou exporte as variáveis diretamente no terminal:

```bash
export SPRING_PROFILES_ACTIVE=dev
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=maranatha_db
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export MINIO_URL=http://localhost:9000
export MINIO_ACCESS_KEY=admin
export MINIO_SECRET_KEY=password123
export MINIO_BUCKET_NAME=maranatha-storage
export STORAGE_PUBLIC_URL=http://localhost:9000/maranatha-storage
```

---

## 🚀 Como Executar o Projeto

### Opção 1: Usando Gradle Wrapper (Recomendado)

```bash
# Compilar e executar
./gradlew bootRun
```

### Opção 2: Usando Gradle instalado

```bash
gradle bootRun
```

### Opção 3: Gerar JAR e executar

```bash
# Gerar o JAR
./gradlew clean build -x test

# Executar o JAR
java -jar build/libs/api-igreja-batista-maranatha-0.0.1-SNAPSHOT.jar
```

A aplicação estará disponível em:

- **API**: `http://localhost:8080`
- **Swagger**: `http://localhost:8080/swagger-ui.html`

---

## 🧪 Executar Testes

O projeto possui **testes unitários e de integração** usando **Testcontainers** (PostgreSQL e MinIO rodando em containers Docker durante os testes).

### Executar todos os testes:

```bash
./gradlew test
```

### Executar com relatório de cobertura (JaCoCo):

```bash
./gradlew test jacocoTestReport
```

O relatório estará disponível em `build/reports/jacoco/test/html/index.html`.

### Executar apenas testes de integração:

```bash
./gradlew test --tests "*IT"
```

### Exemplos de testes no projeto:

- **AuthControllerIT**: Testa login, refresh token, logout
- **UserControllerIT**: Testa criação de usuário, upload de foto
- **SecurityConfigIT**: Testa acesso não autorizado
- **InfrastructureHealthIT**: Verifica se Postgres e MinIO estão rodando

---

## 📂 Estrutura de Pastas

```
Backend/
├── src/
│   ├── main/
│   │   ├── java/br/com/maranatha/
│   │   │   ├── adapter/
│   │   │   │   ├── in/web/             # Controllers REST
│   │   │   │   │   ├── auth/           # AuthController, AuthApi
│   │   │   │   │   ├── user/           # UserController, UserApi
│   │   │   │   │   └── exception/      # GlobalExceptionHandler
│   │   │   │   └── out/
│   │   │   │       ├── persistence/    # JPA Repositories, Entities
│   │   │   │       │   ├── user/       # UserEntity, UserRepository
│   │   │   │       │   └── refreshtoken/
│   │   │   │       └── security/       # JwtAdapter, PasswordEncoderAdapter
│   │   │   ├── application/
│   │   │   │   ├── impl/               # Implementação dos Use Cases
│   │   │   │   │   ├── auth/           # LoginImpl, RefreshTokenImpl
│   │   │   │   │   └── user/           # CreateUserImpl, GetUserSummaryImpl
│   │   │   │   ├── port/in/            # Interfaces dos Use Cases
│   │   │   │   └── port/out/           # Interfaces de Repositórios
│   │   │   ├── domain/
│   │   │   │   └── model/              # User, RefreshToken (Entidades de Domínio)
│   │   │   └── infrastructure/
│   │   │       ├── configuration/      # Beans, SecurityConfig, OpenApiConfig
│   │   │       ├── security/           # CustomAuthenticationEntryPoint
│   │   │       └── persistence/        # StorageSeeder
│   │   └── resources/
│   │       ├── application.yaml        # Configuração principal
│   │       ├── application-dev.yml     # Profile de desenvolvimento
│   │       ├── application-prod.yml    # Profile de produção
│   │       ├── application-test.yml    # Profile de testes (gerado dinamicamente)
│   │       ├── db/migration/           # Scripts Flyway (V1__create_users.sql, etc.)
│   │       ├── keys/                   # Chaves RSA (PEM)
│   │       │   ├── public_key.pem
│   │       │   └── private_key.pem
│   │       └── assets/                 # Imagens padrão (default-avatar.png)
│   └── test/
│       └── java/br/com/maranatha/
│           ├── adapter/in/web/         # Testes de Controllers (IT)
│           ├── application/impl/       # Testes de Use Cases
│           └── infrastructure/         # BaseIntegrationTest, InfrastructureHealthIT
├── build.gradle                        # Configuração do Gradle
├── settings.gradle
├── docker-compose.yml                  # Docker Compose para Postgres e MinIO
└── README.md                           # Este arquivo
```

---

## 🔗 Endpoints Principais da API

### 📌 Autenticação (`/api/v1/auth`)

| Método | Endpoint | Descrição | Autenticação |
|--------|----------|-----------|--------------|
| `POST` | `/api/v1/auth/login` | Realiza login e retorna tokens (accessToken + refreshToken) | ❌ Pública |
| `POST` | `/api/v1/auth/refresh-token` | Gera um novo accessToken usando um refreshToken válido | ❌ Pública |
| `POST` | `/api/v1/auth/logout` | Invalida o refreshToken (logout) | ✅ Requer JWT |

#### Exemplo de Login:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@exemplo.com",
    "password": "senha123"
  }'
```

**Resposta:**

```json
{
  "accessToken": "eyJhbGciOiJSUzI1NiJ9...",
  "expiresIn": 900,
  "refreshToken": "f47ac10b-58cc-4372-a567-0e02b2c3d479"
}
```

### 📌 Usuários (`/api/v1/users`)

| Método | Endpoint | Descrição | Autenticação |
|--------|----------|-----------|--------------|
| `POST` | `/api/v1/users` | Cria um novo usuário (cadastro) | ❌ Pública |
| `GET` | `/api/v1/users/me` | Retorna informações do usuário autenticado | ✅ Requer JWT |
| `PATCH` | `/api/v1/users/{userId}/photo` | Faz upload da foto de perfil | ✅ Requer JWT |

#### Exemplo de Criação de Usuário:

```bash
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "João Silva",
    "email": "joao@exemplo.com",
    "password": "senha123"
  }'
```

**Resposta:**

```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "profileImageKey": "defaults/user-avatar.png"
}
```

#### Exemplo de Upload de Foto de Perfil:

```bash
curl -X PATCH http://localhost:8080/api/v1/users/{userId}/photo \
  -H "Authorization: Bearer {seu-access-token}" \
  -F "file=@/caminho/para/foto.jpg"
```

**Resposta:**

```json
{
  "profileImageUrl": "http://localhost:9000/maranatha-storage/users/{userId}/foto.jpg"
}
```

---

## 📖 Documentação Swagger

A documentação interativa da API está disponível via **Swagger UI**:

- **URL**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### Como testar endpoints no Swagger:

1. Acesse o Swagger UI
2. Faça login via endpoint `/api/v1/auth/login`
3. Copie o `accessToken` retornado
4. Clique em **Authorize** no topo da página
5. Cole o token no formato: `Bearer {seu-token}`
6. Teste os endpoints protegidos

⚠️ **Em produção**, o Swagger é **desabilitado** (veja `application-prod.yml`).

---

## 🗄 Migrações de Banco de Dados (Flyway)

O projeto usa **Flyway** para versionamento do schema do banco de dados.

### Scripts de migração:

Os scripts estão em `src/main/resources/db/migration/` e seguem o padrão:

```
V{versao}__{descricao}.sql
```

Exemplos:

- `V1__create_users_table.sql`
- `V2__create_refresh_tokens_table.sql`
- `V3__add_profile_image_column.sql`

### Executar migrações manualmente:

```bash
./gradlew flywayMigrate
```

### Verificar status das migrações:

```bash
./gradlew flywayInfo
```

### Limpar banco (CUIDADO - apenas em dev):

```bash
./gradlew flywayClean
```

---

## 💾 Armazenamento de Arquivos (MinIO)

O projeto usa **MinIO** como serviço de armazenamento de objetos (compatível com S3).

### Configuração:

- **Bucket**: `maranatha-storage`
- **Imagem padrão**: `defaults/user-avatar.png` (criada automaticamente pelo `StorageSeeder`)

### Como funciona:

1. **StorageSeeder**: Na inicialização, verifica se o bucket existe e cria a imagem padrão
2. **Upload de foto de perfil**: Salva em `users/{userId}/{filename}`
3. **URL pública**: `http://localhost:9000/maranatha-storage/users/{userId}/foto.jpg`

### Acessar console do MinIO:

- **URL**: [http://localhost:9001](http://localhost:9001)
- **Usuário**: `admin`
- **Senha**: `password123`

---

## 🎯 Boas Práticas e Padrões

### ✅ Arquitetura Hexagonal

- **Domínio isolado**: Sem dependências de frameworks
- **Portas e Adaptadores**: Interfaces definem contratos
- **Inversão de Dependência**: Aplicação não conhece infraestrutura

### ✅ Segurança

- **JWT com RSA-256**: Tokens assinados com chaves assimétricas
- **Refresh Token**: Armazenado no banco com hash SHA-256
- **BCrypt**: Senhas são hasheadas antes de salvar
- **Stateless**: Sessões não são armazenadas no servidor

### ✅ Testes

- **Testcontainers**: Testes de integração com Postgres e MinIO reais
- **MockMvc**: Testes de Controllers
- **@SpringBootTest**: Testes com contexto completo do Spring

### ✅ Documentação

- **Swagger/OpenAPI**: Documentação automática
- **DTOs separados**: Request/Response desacoplados do domínio
- **Javadoc**: Comentários em classes críticas

### ✅ Versionamento

- **Flyway**: Migrations versionadas
- **API versionada**: `/api/v1/...`

---

## 📞 Suporte

Para dúvidas ou problemas, entre em contato:
- **Email**: matheuscunhaprado@proton.me
- **Issues**: [GitHub Issues](https://github.com/MathCunha16/Igreja-Batista-Maranatha/issues)

---

**Desenvolvido com ❤️ pela equipe de tecnologia da Igreja Batista Maranatha**
