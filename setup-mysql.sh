#!/bin/bash
# Script para criar banco de dados MySQL para Agua Consciente

echo "=========================================="
echo "Criando banco de dados Agua Consciente"
echo "=========================================="

# Verificar se mysql está instalado
if ! command -v mysql &> /dev/null; then
    echo "❌ MySQL não encontrado. Instale MySQL Server:"
    echo "   macOS: brew install mysql"
    echo "   Ubuntu: sudo apt-get install mysql-server"
    echo "   Windows: Baixe de https://dev.mysql.com/downloads/mysql/"
    exit 1
fi

# Criar banco de dados
echo "📦 Criando banco de dados 'agua_consciente'..."
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS agua_consciente CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

if [ $? -eq 0 ]; then
    echo "✅ Banco de dados criado com sucesso!"
    echo ""
    echo "Configurações para application-mysql.properties:"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "spring.datasource.url=jdbc:mysql://localhost:3306/agua_consciente"
    echo "spring.datasource.username=root"
    echo "spring.datasource.password=SUA_SENHA"
    echo ""
    echo "Para rodar com MySQL:"
    echo "  mvn spring-boot:run -Dspring-boot.run.arguments='--spring.profiles.active=mysql'"
    echo ""
else
    echo "❌ Erro ao criar banco de dados. Verifique suas credenciais MySQL."
    exit 1
fi
