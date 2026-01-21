#!/bin/bash

# --- 1. DESCOBRIR A BRANCH ATUAL ---
CURRENT_BRANCH=$(git rev-parse --abbrev-ref HEAD)

# --- 2. LER AS VARIÁVEIS DO .env ---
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

# Se a porta estiver vazia, define um padrão
if [ -z "$SONAR_PORT" ]; then
    echo "AVISO: SONAR_PORT não definido no .env. Usando porta padrão 9000."
    SONAR_PORT=9000
fi

# --- 3. DEFINIR DIRETÓRIO BASE (CORREÇÃO DO ERRO) ---
BASE_DIR=$(pwd)

echo "=============================================================="
echo "Iniciando scan na branch: $CURRENT_BRANCH"
echo "Diretório base: $BASE_DIR"
echo "=============================================================="

# --- 4. EXECUTAR O COMANDO ---

./gradlew clean test jacocoTestReport sonar \
  -Dsonar.projectKey=Igreja-Batista \
  -Dsonar.projectName='Igreja Batista' \
  -Dsonar.host.url=http://localhost:"$SONAR_PORT" \
  -Dsonar.token="$TOKEN" \
  -Dsonar.branch.name="$CURRENT_BRANCH" \
  -Dsonar.sources="$BASE_DIR/src/main/java" \
  -Dsonar.tests="$BASE_DIR/src/test/java" \
  -Dsonar.java.binaries="$BASE_DIR/build/classes" \
  -Dsonar.coverage.jacoco.xmlReportPaths="$BASE_DIR/build/reports/jacoco/test/jacocoTestReport.xml" \
  -Dsonar.junit.reportPaths="$BASE_DIR/build/test-results/test" \
  -Dsonar.cpd.exclusions="**/*Entity.java,**/domain/model/User.java,**/dto/**"

echo "=============================================================="
echo "Scan finalizado."
echo "=============================================================="