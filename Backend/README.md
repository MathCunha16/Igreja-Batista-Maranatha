# Igreja Batista Maranatha - Backend API

Este repositório contém o código-fonte do backend da plataforma da Igreja Batista Maranatha. O projeto foi projetado seguindo a **Arquitetura Hexagonal (Ports & Adapters)** com **Spring Boot 4.0.1** e **Java 21**, entregando uma API REST robusta, segura, resiliente e altamente integrada a gateways de pagamento e automações.

## Sumário

1. [Visão Geral](#visão-geral)
2. [Stack Tecnológica](#stack-tecnológica)
3. [Arquitetura Hexagonal (Ports & Adapters)](#arquitetura-hexagonal-ports--adapters)
4. [Estrutura do Projeto](#estrutura-do-projeto)
5. [Segurança e Criptografia](#segurança-e-criptografia)
    - [Autenticação JWT com Chaves RSA Assimétricas](#autenticação-jwt-com-chaves-rsa-assimétricas)
    - [Assinatura e Prevenção de Ataques de Tempo em QR Codes](#assinatura-e-prevenção-de-ataques-de-tempo-em-qr-codes)
6. [Integrações e Adaptadores Externos](#integrações-e-adaptadores-externos)
    - [Gateway de Pagamento Asaas (PIX e Reembolsos)](#gateway-de-pagamento-asaas-pix-e-reembolsos)
    - [E-mails Transacionais Brevo e Rastreabilidade de Envio](#e-mails-transacionais-brevo-e-rastreabilidade-de-envio)
    - [Automação n8n e Processador Assíncrono de Mídia](#automação-n8n-e-processador-assíncrono-de-mídia)
7. [Padrões de Resiliência e Agendamento](#padrões-de-resiliência-e-agendamento)
    - [Transactional Outbox Pattern para E-mails](#transactional-outbox-pattern-para-e-mails)
    - [Máquina de Estados Finita para Cobranças](#máquina-de-estados-finita-para-cobrancas)
    - [Processamento Consistente de Reembolsos com Eventos JTA](#processamento-consistente-de-reembolsos-com-eventos-jta)
8. [Integração de Banco de Dados e Mapeamento JPA](#integração-de-banco-de-dados-e-mapeamento-jpa)
    - [Restrições e Constraints de Negócio](#restrições-e-constraints-de-negócio)
    - [Mapeamento de Enums Nativos do PostgreSQL](#mapeamento-de-enums-nativos-do-postgresql)
9. [Como Configurar e Executar o Projeto Localmente](#como-configurar-e-executar-o-projeto-localmente)
    - [Docker Compose](#docker-compose)
    - [Geração de Chaves RSA](#geração-de-chaves-rsa)
    - [Variáveis de Ambiente](#variáveis-de-ambiente)
    - [Executando a Aplicação](#executando-a-aplicação)
    - [Executando Testes e Cobertura](#executando-testes-e-cobertura)

---

## Visão Geral

A API centraliza toda a lógica de negócios da igreja, suportando o controle de acessos (RBAC), gerenciamento de inscrições e emissão de ingressos, conciliação financeira automatizada via PIX, importação distribuída de fotos, moderação de dados e fluxo assíncrono de e-mails. A arquitetura do sistema garante o desacoplamento das dependências externas, permitindo a substituição de qualquer infraestrutura (banco de dados, storage ou gateways) com impacto nulo na lógica central da aplicação.

---

## Stack Tecnológica

O ecossistema do backend utiliza as seguintes tecnologias:

*   **Runtime & Build**: Java 21 (JDK 21 LTS) e Gradle.
*   **Framework Principal**: Spring Boot 4.0.1 (com Web MVC para REST, WebClient reativo para integrações e Spring Mail para mensagens).
*   **Segurança**: Spring Security e OAuth2 Resource Server com Nimbus JOSE/JWT.
*   **Banco de Dados & Migrações**: PostgreSQL 17 e Flyway Database Migrations.
*   **Armazenamento de Objetos (Object Storage)**: MinIO (compatível com a API AWS S3) para guarda de mídias e uploads.
*   **Processamento e Geração de Imagens**: Google ZXing 3.5.4 (gerador de QR Codes matriciais para ingressos).
*   **Mapeamento de Objetos**: MapStruct 1.5.5.Final (mapeadores de tempo de compilação sem reflexão computacional).
*   **Motor de Templates**: Thymeleaf 3.x (gerador de HTML rico para e-mails transacionais).
*   **Ferramentas de Qualidade**: JaCoCo (mínimo de 80% de cobertura exigido no build) e SonarQube.
*   **Infraestrutura de Testes**: JUnit 5, Mockito e Testcontainers (Postgres, MinIO e JDBC).

---

## Arquitetura Hexagonal (Ports & Adapters)

O projeto é estruturado sob o paradigma da Arquitetura Hexagonal, isolando o núcleo de domínio de detalhes técnicos como bancos de dados, frameworks HTTP e provedores de nuvem.

```
                   ┌─────────────────────────────────────────┐
                   │                 ADAPTERS                │
                   │  ┌───────────────────────────────────┐  │
                   │  │              IN PORTS             │  │
 ┌──────────┐      │  │  ┌─────────────────────────────┐  │  │
 │  REST    ├─────┼──┼──►     USE CASES / SERVICE      │  │  │
 │  CLIENT  │      │  │  │  ┌───────────────────────┐  │  │  │
 └──────────┘      │  │  │  │     DOMAIN MODELS     │  │  │  │
                   │  │  │  │   - Regras Puras      │  │  │  │
 ┌──────────┐      │  │  │  │   - State Machine     │  │  │  │
 │  CRON    ├─────┼──┼──►  └───────────────────────┘  │  │  │
 │  JOBS    │      │  │  └─────────────────────────────┘  │  │
 └──────────┘      │  └───────────────────────────────────┘  │
                   │  ┌───────────────────────────────────┐  │
                   │  │             OUT PORTS             │  │
                   │  │  ┌─────────────────────────────┐  │  │
                   │  │  │  - Repositories (JPA)      │  │  │
                   │  │  │  - Object Storage (MinIO)   │  │  │
                   │  │  │  - Gateway Asaas (PIX)      │  │  │
                   │  │  │  - Email Client (Brevo)     │  │  │
                   │  │  │  - Webhook n8n              │  │  │
                   │  │  └──────────────┬──────────────┘  │  │
                   │  └─────────────────┼─────────────────┘  │
                   └────────────────────┼────────────────────┘
                                        │
                                        ▼
                            ┌──────────────────────┐
                            │ INFRASTRUCTURE (JPA, │
                            │ MinIO, Brevo, Asaas) │
                            └──────────────────────┘
```

*   **Domain (Domínio)**: Contém as entidades puras e enums de negócio (`br.com.maranatha.domain`). É desprovida de quaisquer anotações de frameworks (como `@Entity` ou `@Autowired`), garantindo independência tecnológica.
*   **Application (Aplicação)**: Define os casos de uso do sistema (`br.com.maranatha.application`). Contém as interfaces de entrada (In Ports) consumidas pela web, as interfaces de saída (Out Ports) implementadas pelos adaptadores de infraestrutura e a lógica de orquestração dos fluxos.
*   **Adapter (Adaptadores)**: Implementa as conexões externas à aplicação (`br.com.maranatha.adapter`). É dividida em adaptadores de entrada (`in` - controladores REST, listeners de filas, schedulers de cron) e adaptadores de saída (`out` - repositórios JPA, conexões S3, clients HTTP).
*   **Infrastructure (Infraestrutura)**: Agrupa todas as configurações gerais gerenciadas pelo Spring Framework (`br.com.maranatha.infrastructure`), como definições de Beans, configurações do filtro de segurança (Web Security) e mapeamento de propriedades.

---

## Estrutura do Projeto

A distribuição de arquivos segue estritamente a separação hexagonal por pacotes:

```
src/main/java/br/com/maranatha/
├── domain/                            # Modelos puros e enums de regras de negócio
│   └── model/                         # Entidades puras (User, Registration, Billing, etc.)
│
├── application/                       # Casos de uso e portas de entrada/saída
│   ├── impl/                          # Implementação lógica dos casos de uso (Use Cases)
│   ├── port/                          # Definições de portas
│   │   ├── in/                        # Interfaces chamadas pelos controladores REST
│   │   └── out/                       # Interfaces para persistência e integrações externas
│   └── utils/                         # Utilitários de criptografia e geradores de QR Code
│
├── adapter/                           # Adaptadores tecnológicos de entrada e saída
│   ├── in/                            # Adaptadores de Entrada (Ingress)
│   │   ├── asaas/                     # Webhooks do gateway Asaas
│   │   ├── brevo/                     # Webhooks de eventos de e-mail da Brevo
│   │   ├── scheduler/                 # Tarefas agendadas e rotinas cron em background
│   │   └── web/                       # Controladores REST HTTP e Swagger docs
│   └── out/                           # Adaptadores de Saída (Egress)
│       ├── external/                  # Clientes WebClient (Asaas, Brevo, n8n)
│       ├── persistence/               # Mapeamento de Entidades JPA e Repositórios JPA
│       ├── security/                  # Implementações de criptografia e codificação
│       └── storage/                   # Cliente e operações com o bucket MinIO (S3)
│
└── infrastructure/                    # Configurações do framework Spring e Beans
    ├── configuration/                 # Declaração manual de Beans e configurações de rede
    ├── exception/                     # Tratamento de exceções e mapeador de HTTP Status
    └── security/                      # Filtros de autenticação, CORS e tratamento de acesso
```

---

## Segurança e Criptografia

### Autenticação JWT com Chaves RSA Assimétricas

O sistema adota o fluxo stateless com **JWT (JSON Web Token)** assinado de maneira assimétrica com o algoritmo **RSA-256**.
*   A assinatura dos tokens é executada utilizando a chave privada RSA (`private_key.pem`) de posse exclusiva do servidor de autenticação.
*   A validação dos tokens é realizada pelo Resource Server com a chave pública correspondente (`public_key.pem`).
*   As credenciais do usuário são hasheadas no banco de dados utilizando **BCrypt** com salt de alta complexidade.
*   A invalidação de sessão é gerida por meio de um ciclo de vida estruturado com `accessToken` (tempo de expiração curto) e `refreshToken` persistido em banco de dados e rotacionado a cada requisição.

### Assinatura e Prevenção de Ataques de Tempo em QR Codes

Para garantir que os ingressos apresentados no check-in dos eventos não sejam forjados ou gerados maliciosamente, a API assina a combinação de dados do ingresso.

1.  **Formato do Código**: O payload do QR Code gerado é composto no formato `{registrationId}.{signature}`.
2.  **Geração do Hash**: A assinatura é um código HMAC-SHA256 gerado a partir do `registrationId` utilizando a chave privada secreta definida nas propriedades de segurança (`qr-code-secret`).
3.  **Prevenção de Timing Attacks**: Na validação do check-in, o backend verifica se a assinatura é legítima. A comparação do hash enviado contra o esperado é executada em tempo constante usando a classe `MessageDigest.isEqual()`, eliminando qualquer vulnerabilidade de vazamento de informações baseado no tempo de resposta da CPU:

```typescript
public boolean isValid(String data, String signature) {
    if (signature == null || signature.isBlank()) return false;

    String expected = generateSignature(data);
    byte[] expectedBytes = Base64.getUrlDecoder().decode(expected);
    byte[] providedBytes;

    try {
        providedBytes = Base64.getUrlDecoder().decode(signature);
    } catch (IllegalArgumentException ex) {
        return false;
    }

    // Comparação segura em tempo constante (evita timing attacks)
    return MessageDigest.isEqual(expectedBytes, providedBytes);
}
```

---

## Integrações e Adaptadores Externos

### Gateway de Pagamento Asaas (PIX e Reembolsos)

A aplicação utiliza o **Asaas** como gateway principal para gestão de transações via PIX.
*   **Filtro de Erros Integrado**: O adaptador `AsaasConfig` registra um filtro HTTP reativo (`ExchangeFilterFunction`) que captura as respostas de erro `4xx` enviadas pelo Asaas, extrai o array de mensagens descritivas do JSON do gateway e as traduz em exceções de regras de negócios locais (`BusinessRuleException`), propagando a mensagem legível até o frontend.
*   **Webhooks**: O endpoint `/api/v1/asaas/webhooks` é público (sem validação JWT) mas exige segurança através da validação obrigatória do token de acesso estático enviado pelo Asaas no cabeçalho `asaas-access-token` contra o segredo local do webhook.
*   **Sincronização de Cadastro**: Ao cadastrar ou atualizar um perfil com CPF e telefone, a API cria ou sincroniza o cliente na API do Asaas e armazena o `asaas_customer_id` no banco de dados local.

### E-mails Transacionais Brevo e Rastreabilidade de Envio

Para envio de e-mails transacionais (como credenciais de acesso, ingressos em PDF e comprovantes de pagamento), a aplicação integra-se ao serviço **Brevo** utilizando Spring Mail.

```mermaid
sequenceDiagram
    autonumber
    participant App as UseCase / Service
    participant Outbox as DB (email_logs)
    participant Worker as EmailLogScheduler (Cron)
    participant Brevo as Provedor Brevo API
    participant Webhook as Webhook Controller

    App->>Outbox: Grava Email (status = PENDING) com Template e Variáveis
    Note over Worker: Ativa a cada 5 minutos (Outbox Sweep)
    Worker->>Outbox: Busca registros PENDING (max 3 tentativas)
    Worker->>Outbox: Altera status para PROCESSING
    Worker->>Brevo: Envia Email via SMTP com header X-Mailin-custom = UUID do Log
    Brevo-->>Worker: Sucesso (Status 250)
    Worker->>Outbox: Altera status para SENT
    
    Note over Brevo: Processa entrega ao destinatário (Entrega, Abertura, Bounce)
    
    Brevo->>Webhook: POST Webhook com evento e xMailinCustom (UUID)
    Webhook->>Outbox: Atualiza status do log para DELIVERED / OPENED / BOUNCED
```

*   **Rastreamento Unificado**: Cada e-mail disparado recebe o cabeçalho personalizado `X-Mailin-custom` com o identificador único (`UUID`) do log registrado no banco de dados do sistema.
*   **Auditoria via Webhook**: A API do Brevo repassa o valor do cabeçalho original em todas as notificações de entrega encaminhadas de volta para o webhook da aplicação em `/api/v1/brevo/webhooks`. Desta forma, a API atualiza o status de entrega do e-mail no banco de dados local para `delivered`, `opened` ou `bounced`, dando controle total de auditoria aos administradores.

### Automação n8n e Processador Assíncrono de Mídia

O scraping e download das fotos de álbuns compartilhados do Google Photos são tarefas custosas e que envolvem complexidade de rede. O backend delega esse processamento para uma automação no **n8n**.
*   Ao solicitar a importação do álbum público do Google Photos, a API dispara uma chamada via `WebClient` ao webhook do n8n contendo o `googlePhotosUrl`, o `albumId` e o `adminId` que requisitou a operação.
*   A requisição é validada pelo n8n por meio do cabeçalho seguro `maranatha-api-token`.
*   O fluxo no n8n processa, baixa e envia as fotos de volta para a API local (cadastrando as fotos no álbum correspondente).
*   Durante a importação, o backend notifica o administrador em tempo real por meio de conexões SSE.

---

## Padrões de Resiliência e Agendamento

### Transactional Outbox Pattern para E-mails

A aplicação evita perdas de mensagens causadas por falhas de conectividade com a rede externa adotando o **Transactional Outbox Pattern**.
*   Durante a execução de qualquer Use Case (como confirmação de inscrição), o e-mail não é enviado de imediato. Em vez disso, um registro contendo o destinatário, assunto, template HTML e as variáveis de renderização (em formato JSONB do Postgres) é persistido na tabela `email_logs` dentro da mesma transação de banco de dados do caso de uso.
*   A classe `EmailLogScheduler` realiza varreduras agendadas no banco a cada 5 minutos (`fixedDelay = 300000`).
*   Registros pendentes são selecionados e enviados em lotes. Se o serviço de e-mail estiver indisponível, a transação local do outbox falha e o e-mail permanece elegível para reenvio.
*   Existe uma tolerância de até **3 tentativas** por mensagem antes que o status seja alterado permanentemente para `FAILED`.

### Máquina de Estados Finita para Cobranças

As inscrições e faturas do sistema são governadas por uma máquina de estados finita rigorosa. As transições de status são validadas de forma orientada a objetos diretamente no domínio enum `BillingStatus`, impedindo atualizações inconsistentes:

```java
public enum BillingStatus {
    PENDING {
        @Override
        public boolean canTransitionTo(BillingStatus newStatus) {
            return newStatus == PAID || newStatus == FAILED || newStatus == CANCELED;
        }
    },
    PAID {
        @Override
        public boolean canTransitionTo(BillingStatus newStatus) {
            return newStatus == REFUND_REQUESTED;
        }
    },
    FAILED, REFUNDED, CANCELED // Estados finais
    // ...
}
```

### Processamento Consistente de Reembolsos com Eventos JTA

As operações de estorno financeiro demandam alta consistência. Para evitar que falhas em chamadas de APIs externas deixem o banco de dados local dessincronizado ou corrompido, o cancelamento financeiro utiliza eventos de transação do Spring:

```java
@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void handleRefundEvent(UUID billingId) {
    billingRepositoryPort.findById(billingId)
            .ifPresent(this::tryRefund);
}
```

*   O método anotado com `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` aguarda o sucesso absoluto da transação de cancelamento local (gravação das intenções de estorno e atualização de auditoria).
*   Apenas **após o commit** bem-sucedido no Postgres, a chamada HTTP de devolução de fundos ao gateway Asaas é realizada.
*   Se a API externa falhar ou estiver instável, a transação do banco local está segura e uma rotina secundária periódica (`BillingRefundScheduler.processPendingRefunds`) retoma o processamento das faturas com status `REFUND_REQUESTED` automaticamente.

---

## Integração de Banco de Dados e Mapeamento JPA

### Restrições e Constraints de Negócio

Para prevenir inconsistências lógicas em concorrências concorrentes ou manipulações indevidas na API, a integridade é garantida no nível físico do banco de dados relacional:
*   **ck_event_tickets_quantity_sold_range**: Check Constraint no PostgreSQL que impede que a quantidade de ingressos vendidos ultrapasse o limite máximo estabelecido pelo lote (`quantity_sold <= quantity_total`), evitando o problema de *overbooking* financeiro.
*   **uk_registrations_user_event**: Unique Key composta que garante que um usuário (ou visitante) realize **no máximo uma inscrição por evento**, protegendo as estatísticas de vagas do sistema.

### Mapeamento de Enums Nativos do PostgreSQL

O projeto usa tipos enums nativos do banco de dados criados pelo Flyway (`CREATE TYPE "user_role" AS ENUM ('ADMIN', 'MEMBER')`). Para viabilizar a persistência dos tipos usando Hibernate de forma transparente (sem a necessidade de conversões pesadas no código de domínio), as entidades usam a diretiva `@ColumnTransformer` do Hibernate para forçar o casting em nível de query nativa JDBC:

```java
@Enumerated(EnumType.STRING)
@Column(name = "role", nullable = false)
@ColumnTransformer(write = "?::user_role") // Executa o cast nativo no banco
private UserRole role;
```

---

## Como Configurar e Executar o Projeto Localmente

### Docker Compose

Inicie as instâncias locais do banco de dados (PostgreSQL) e do serviço de arquivos (MinIO):

```bash
docker-compose up -d
```

### Geração de Chaves RSA

A API necessita de um par de chaves RSA em formato PEM para assinar os tokens JWT. Gere as chaves no diretório de recursos da aplicação:

```bash
cd src/main/resources
mkdir -p keys
cd keys

# Chave privada
openssl genrsa -out private_key.pem 2048

# Extração da chave pública correspondente
openssl rsa -in private_key.pem -pubout -out public_key.pem
```

*Nota: Certifique-se de manter os arquivos `.pem` sob proteção local e nunca comitá-los no controle de versão Git.*

### Variáveis de Ambiente

Crie um arquivo `.env` na raiz da pasta `Backend/` e defina as chaves de configuração conforme o exemplo:

```env
SPRING_PROFILES_ACTIVE=dev

# Conectividade do PostgreSQL
DB_HOST=localhost
DB_PORT=5432
DB_NAME=maranatha_db
DB_USERNAME=postgres
DB_PASSWORD=postgres

# Conectividade do MinIO
MINIO_URL=http://localhost:9000
MINIO_ACCESS_KEY=admin
MINIO_SECRET_KEY=password123
MINIO_BUCKET_NAME=maranatha-storage
STORAGE_PUBLIC_URL=http://localhost:9000/maranatha-storage

# Caminho dos Segredos JWT
JWT_PUBLIC_KEY_PATH=classpath:keys/public_key.pem
JWT_PRIVATE_KEY_PATH=classpath:keys/private_key.pem

# SMTP do Brevo
MAIL_HOST=smtp-relay.brevo.com
MAIL_PORT=587
MAIL_USER=seu_usuario_SMTP
MAIL_KEY=sua_chave_SMTP
BREVO_WEBHOOK_SECRET=token_secreto_brevo

# Configurações do Gateway Asaas
ASAAS_API_KEY=sua_api_key_asaas
ASAAS_API_URL=https://sandbox.asaas.com/api/v3
ASAAS_WEBHOOK_URL=http://localhost:8080/api/v1/asaas/webhooks
ASAAS_WEBHOOK_SECRET=token_secreto_webhooks_asaas

# Segredos Internos
QR_CODE_SECRET=sua_chave_secreta_para_assinatura_de_ingressos
JWT_RECOVERY_SECRET=sua_chave_secreta_para_tokens_de_recuperacao
FRONTEND_URL=http://localhost:5173

# Automação n8n
N8N_WEBHOOK_URL=http://localhost:5678
N8N_PHOTO_EXTRACTOR_SECRET=token_secreto_n8n
```

### Executando a Aplicação

Inicie o servidor local em modo de desenvolvimento usando o Gradle Wrapper:

```bash
./gradlew bootRun
```

A API estará online em [http://localhost:8080](http://localhost:8080) e as rotas documentadas interativas estarão disponíveis na interface do Swagger UI em [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html).

### Executando Testes e Cobertura

O projeto utiliza **Testcontainers** para testes integrados. Certifique-se de que o motor do Docker está ativo em sua máquina antes de rodar os testes.

*   Executar todos os testes da aplicação:

```bash
./gradlew test
```

*   Executar testes gerando o relatório do JaCoCo:

```bash
./gradlew test jacocoTestReport
```

*   Exibir o relatório HTML gerado pelo JaCoCo:

O relatório de cobertura estará disponível no caminho `build/reports/jacoco/test/html/index.html`.
