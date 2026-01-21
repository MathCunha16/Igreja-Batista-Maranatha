#!/bin/bash

# --- 1. DESCOBRIR A BRANCH ATUAL ---
CURRENT_BRANCH=$(git rev-parse --abbrev-ref HEAD)

# --- 2. LER AS VARIÁVEIS DO .env ---
# Verifica se o arquivo .env existe antes de tentar ler
if [ ! -f .env ]; then
    echo "ERRO: Arquivo .env não encontrado no diretório atual."
    exit 1
fi

TOKEN=$(grep "SONAR_TOKEN=" .env | cut -d'=' -f2)
SONAR_PORT=$(grep "SONAR_PORT=" .env | cut -d'=' -f2)

# Se o token estiver vazio, dá erro
if [ -z "$TOKEN" ]; then
    echo "ERRO: Não consegui encontrar o SONAR_TOKEN= no arquivo .env"
    exit 1
fi

# Se a porta estiver vazia, define um padrão (opcional, mas seguro)
if [ -z "$SONAR_PORT" ]; then
    echo "AVISO: SONAR_PORT não definido no .env. Usando porta padrão 9000."
    SONAR_PORT=9000
fi

echo "=============================================================="
echo "Iniciando scan do SonarQube para a branch: $CURRENT_BRANCH"
echo "=============================================================="

# --- 3. EXECUTAR O COMANDO (CORRIGIDO) ---

./gradlew clean test jacocoTestReport sonar \
  -Dsonar.projectKey=Igreja-Batista \
  -Dsonar.projectName='Igreja Batista' \
  -Dsonar.host.url=http://localhost:"$SONAR_PORT" \
  -Dsonar.token="$TOKEN" \
  -Dsonar.branch.name="$CURRENT_BRANCH" \
  -Dsonar.cpd.exclusions="**/*Entity.java,**/domain/model/User.java,**/dto/**"

echo "=============================================================="
echo "Scan finalizado."
echo "=============================================================="