<div style="background-color: #ffe6e6; border: 2px solid #ff3333; border-left: 8px solid #ff3333; padding: 15px; margin-bottom: 25px; border-radius: 6px;">
  <p style="color: #cc0000; font-size: 20px; font-weight: bold; margin: 0; font-family: sans-serif; display: flex; align-items: center; gap: 10px;">
    ⚠️ STATUS: OFF POR RAZÕES MAIORES, NOVIDADES EM BREVE.
  </p>
</div>

> [!CAUTION]
> **STATUS: OFF por razões maiores, novidades em breve.**

# Plataforma Igreja Batista Maranatha - Repositório Principal

Este é o repositório central do sistema integrado de gerenciamento da **Igreja Batista Maranatha**. Aqui residem as configurações globais de orquestração de containers, proxies de rede, scripts de implantação contínua e as definições legais e de contribuição do projeto.

---

## Sumário

1. [Estrutura do Projeto](#estrutura-do-projeto)
2. [Arquitetura de DevOps e Infraestrutura](#arquitetura-de-devops-e-infraestrutura)
    - [Orquestração de Serviços (Docker Compose)](#orquestração-de-serviços-docker-compose)
    - [Fluxo de Roteamento e Proxy Reverso](#fluxo-de-roteamento-e-proxy-reverso)
    - [Implantação Blue-Green com Zero-Downtime (`deploy.sh`)](#implantação-blue-green-com-zero-downtime-deploysh)
3. [Aspectos Legais e Licenciamento](#aspectos-legais-e-licenciamento)
    - [Titularidade dos Direitos Autorais](#titularidade-dos-direitos-autorais)
    - [Termos da PolyForm Strict License 1.0.0](#termos-da-polyform-strict-license-100)
4. [Diretrizes de Contribuição](#diretrizes-de-contribuição)
    - [Exceção de Contribuição Limitada](#exceção-de-contribuição-limitada)
    - [Como Submeter Contribuições](#como-submeter-contribuições)
5. [Como Executar o Ambiente Completo](#como-executar-o-ambiente-completo)

---

## Estrutura do Projeto

O projeto é dividido em dois submódulos principais de software:

*   **[Submódulo Backend](./Backend/README.md)**: API REST desenvolvida em **Spring Boot 4.0.1** e **Java 21**, utilizando Arquitetura Hexagonal, PostgreSQL, Outbox Pattern e integrações com gateway de pagamento Asaas e Brevo.
*   **[Submódulo Frontend](./Frontend/README.md)**: Interface web responsiva desenvolvida em **React 19**, **Vite 7**, **TypeScript** e **Mantine v8**, utilizando uma abordagem *Suspense-first* para carregamento assíncrono de dados.

---

## Arquitetura de DevOps e Infraestrutura

### Orquestração de Serviços (Docker Compose)

O arquivo [docker-compose.yml](./docker-compose.yml) centraliza a declaração e os limites operacionais de 9 containers conectados via rede bridge isolada (`maranatha-network`):

1.  **Banco de Dados (`maranatha-db`)**: Container PostgreSQL 17 rodando sob imagem alpina com volumes persistidos no host (`pg-maranatha`).
2.  **Object Storage (`maranatha-minio`)**: Servidor MinIO local para guarda de arquivos compatível com a API AWS S3.
3.  **Ambiente Blue (`maranatha-api-blue` / `maranatha-frontend-blue`)**: Aplicação produtiva ativa (ou reserva técnica).
4.  **Ambiente Green (`maranatha-api-green` / `maranatha-frontend-green`)**: Aplicação produtiva ativa (ou reserva técnica).
5.  **Roteador Interno (`maranatha-nginx-router`)**: Servidor Nginx que gerencia o chaveamento interno do tráfego físico.
6.  **Gerenciador de Certificados (`maranatha-nginx-proxy-manager`)**: Instância externa encarregada da terminação SSL (criptografia HTTPS via Let's Encrypt) e mapeamento de domínios públicos.
7.  **Motor de Integrações (`maranatha-n8n`)**: Workflow automatizado executado em container que processa de forma independente tarefas pesadas em background, como a raspagem e processamento assíncrono de mídias de álbuns de fotos.

### Fluxo de Roteamento e Proxy Reverso

A infraestrutura de rede utiliza uma arquitetura de proxy duplo para garantir o isolamento e a segurança do ambiente produtivo:

```
                  ┌──────────────────────┐
                  │   Tráfego de Rede    │
                  │   HTTPS (Porta 443)  │
                  └──────────┬───────────┘
                             │
                             ▼
     ┌────────────────────────────────────────────────┐
     │ Nginx Proxy Manager (maranatha-proxy-manager)  │
     │ - Terminação SSL (Let's Encrypt)               │
     │ - Segurança de Borda                           │
     └──────────────────────┬─────────────────────────┘
                            │
                            ▼
     ┌────────────────────────────────────────────────┐
     │   Nginx Router Interno (maranatha-router)      │
     │ - Porta 80   -> Roteia para Frontend Ativo     │
     │ - Porta 8080 -> Roteia para API (Backend) Ativo │
     └──────────────┬──────────────────┬──────────────┘
                    │                  │
           ┌────────┴────────┐        ┌┴────────────────┐
           │  Ambiente Blue  │        │  Ambiente Green │
           │  (Containers)   │        │  (Containers)   │
           └─────────────────┘        └─────────────────┘
```

1.  **Entrada Externa**: Todo o tráfego HTTP/HTTPS bate primeiro no container `nginx-proxy-manager`. Ele gerencia os certificados SSL e age como proxy de borda.
2.  **Encaminhamento de Rede**: O tráfego limpo é repassado ao `maranatha-nginx-router`, que escuta nas portas `80` (Frontend) e `8080` (Backend API).
3.  **Resolução Dinâmica**: O roteador Nginx utiliza o DNS interno do Docker (`127.0.0.11`) para encaminhar as requisições para as variáveis `$frontend_host` e `$backend_host` declaradas em [nginx/default.conf](./nginx/default.conf).

### Implantação Blue-Green com Zero-Downtime (`deploy.sh`)

O arquivo [deploy.sh](./deploy.sh) implementa a esteira de implantação automatizada contínua sem interrupções de serviço (*zero-downtime*). O fluxo é executado de forma sequencial:

1.  **Identificação do Ambiente Ativo**: O script inspeciona a configuração ativa do Nginx Router (`nginx/default.conf`) buscando referências ao host de destino. Se o tráfego atual aponta para o ambiente `blue`, o alvo de atualização (*target*) será definido como `green` (e vice-versa).
2.  **Backup da Configuração**: Copia o arquivo `default.conf` do Nginx para um arquivo de segurança `.bak`.
3.  **Build Isolado**: Executa o build da nova versão e sobe os containers do ambiente alvo em segundo plano:
    ```bash
    docker compose up -d --build backend-$TARGET frontend-$TARGET router
    ```
4.  **Health Check Reativo**: Realiza chamadas periódicas via `curl` de dentro do container do roteador Nginx para verificar a saúde dos containers novos (limite de 30 tentativas a cada 4 segundos):
    *   **Backend**: Deve responder HTTP `200 OK` ou `401 Unauthorized` (indicando que a API está de pé e protegida).
    *   **Frontend**: Deve responder HTTP `200 OK`.
5.  **Chaveamento de Tráfego**: Em caso de sucesso de ambos, altera a configuração do Nginx via substituição em lote com `sed`, validando a sintaxe em seguida com `nginx -t`.
6.  **Recarga de Configurações**: Recarrega o Nginx de forma suave (`nginx -s reload`). O Nginx encerra as conexões antigas de forma gradual sem derrubar as requisições em trâmite.
7.  **Descarte do Ambiente Antigo**: Aguarda 5 segundos adicionais para a drenagem de tráfego e desativa/remove os containers antigos (`backend-$ACTIVE` e `frontend-$ACTIVE`).
8.  **Fluxo de Rollback Automático**: Caso os testes de saúde falhem em qualquer etapa antes da virada do tráfego, o script restaura a configuração de Nginx original, recarrega o proxy e desliga os containers defeituosos, mantendo o ambiente antigo ativo e intocado.

---

## Aspectos Legais e Licenciamento

### Titularidade dos Direitos Autorais

Os direitos intelectuais e de autor sobre o código-fonte deste software pertencem com exclusividade a **Matheus Cunha Prado**. 

> [!NOTE]
> A marca e entidade jurídica **Igreja Batista Maranatha** não possui direitos autorais ou titularidade jurídica sobre o desenvolvimento, arquitetura ou implementação deste código-fonte, figurando apenas como a marca/projeto de destino para o qual o software foi idealizado e customizado.

### Termos da PolyForm Strict License 1.0.0

Este projeto está licenciado sob a **PolyForm Strict License 1.0.0**. É uma licença altamente restritiva com as seguintes condições:

*   **Usos Permitidos (Fins Não Comerciais)**: Qualquer finalidade estritamente não comercial é permitida. São tolerados o uso pessoal para estudos, pesquisas, testes locais de hobby, observância e prática religiosa e o uso por parte de organizações sem fins lucrativos (como ONGs de assistência, escolas públicas, entidades de saúde e órgãos governamentais).
*   **Usos Proibidos**: É expressamente proibida qualquer exploração comercial direta ou indireta do software, sua distribuição sem consentimento expresso do autor ou a criação de projetos derivados e bifurcações comerciais.
*   **Invalidação de Licença**: Qualquer violação constatada dos termos resulta no cancelamento automático de todas as permissões. Caso seja notificado por escrito, o infrator dispõe de um prazo de **32 dias** para se adequar integralmente às obrigações e corrigir atos passados para reaver o direito de licença.

---

## Diretrizes de Contribuição

### Exceção de Contribuição Limitada

A PolyForm Strict License original proíbe a realização de modificações ou novas obras baseadas no código. No entanto, o autor estabelece no arquivo `LICENSE` uma **Exceção de Contribuição (Contribution Exception)**:

Você tem a permissão legal limitada exclusiva de criar bifurcações (forks) do repositório oficial com o único e exclusivo propósito de preparar e submeter correções ou melhorias via **Pull Requests** de volta ao repositório oficial. 
*   Esta exceção **não** concede o direito de distribuir seu fork para terceiros, colocá-lo em produção externa, publicá-lo como um produto independente ou utilizá-lo para qualquer outro fim.

### Como Submeter Contribuições

1.  Crie um Fork limitado ao desenvolvimento do Pull Request.
2.  Implemente sua alteração em uma branch específica (`feature/nome-da-melhoria` ou `bugfix/nome-da-correcao`).
3.  Assegure-se de que a cobertura de testes do backend atinja ou supere **80%** (via cobertura JaCoCo).
4.  Submeta o Pull Request justificando a correção e as evidências de teste. Ao submeter, você concorda em licenciar sua contribuição ao titular dos direitos autorais sob os mesmos termos estritos de uso.

---

## Como Executar o Ambiente Completo

1.  **Configurar Chaves RSA**: Certifique-se de que gerou o par de chaves RSA em `Backend/src/main/resources/keys` (conforme descrito no [README do Backend](./Backend/README.md)).
2.  **Configurar Arquivo `.env`**: Crie um arquivo `.env` unificado na raiz do repositório baseado nos parâmetros exigidos pelo backend e pelo frontend.
3.  **Subir Serviços de Suporte**: Inicie as dependências de banco, storage e webhook:
    ```bash
    docker compose up -d postgres minio n8n nginx-proxy-manager
    ```
4.  **Disparar Implantação Local**:
    ```bash
    chmod +x deploy.sh
    ./deploy.sh
    ```
    O script irá compilar e subir a imagem ativa inicial (Blue) e configurar o tráfego automaticamente.
5.  **Portas de Acesso**:
    *   **Proxy Reverso de Entrada (Front)**: `http://localhost:80` (gerenciado pelo proxy manager).
    *   **Painel Administrativo n8n**: `http://localhost:5678`.
    *   **MinIO Console**: `http://localhost:9001` (porta console configurada no ambiente).
