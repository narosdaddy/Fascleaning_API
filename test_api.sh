#!/bin/bash

# Script de test pour l'API FastCleaning
# Assurez-vous que l'application Spring Boot est démarrée

echo "🧪 Test de l'API FastCleaning"
echo "=============================="

# Variables
API_BASE="http://localhost:8080/api"
TOKEN=""

# Couleurs pour les logs
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Fonction pour afficher les résultats
print_result() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✅ $2${NC}"
    else
        echo -e "${RED}❌ $2${NC}"
    fi
}

# 1. Test de santé de l'application
echo -e "\n${YELLOW}1. Test de santé de l'application...${NC}"
HEALTH_RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" "$API_BASE/actuator/health")
if [ "$HEALTH_RESPONSE" = "200" ]; then
    print_result 0 "Application démarrée et accessible"
else
    print_result 1 "Application non accessible (code: $HEALTH_RESPONSE)"
    echo "Assurez-vous que l'application Spring Boot est démarrée sur le port 8080"
    exit 1
fi

# 2. Test de connexion à la base de données
echo -e "\n${YELLOW}2. Test de connexion à la base de données...${NC}"
DB_TEST=$(curl -s "$API_BASE/collectes" | head -c 50)
if [[ "$DB_TEST" == *"[]"* ]] || [[ "$DB_TEST" == *"collectes"* ]]; then
    print_result 0 "Connexion à la base de données OK"
else
    print_result 1 "Erreur de connexion à la base de données"
    echo "Vérifiez que MySQL est démarré et que la base fastcleaning_db existe"
fi

# 3. Vérifier les agents disponibles
echo -e "\n${YELLOW}3. Vérification des agents disponibles...${NC}"
AGENTS_RESPONSE=$(curl -s "$API_BASE/utilisateurs/agents")
if [[ "$AGENTS_RESPONSE" == *"[]"* ]]; then
    print_result 1 "Aucun agent trouvé - impossible de créer des collectes"
    echo "Créez d'abord des utilisateurs avec le rôle AGENT"
else
    print_result 0 "Agents disponibles trouvés"
    echo "Agents: $AGENTS_RESPONSE"
fi

# 4. Vérifier les points de collecte
echo -e "\n${YELLOW}4. Vérification des points de collecte...${NC}"
POINTS_RESPONSE=$(curl -s "$API_BASE/points-collecte")
if [[ "$POINTS_RESPONSE" == *"[]"* ]]; then
    print_result 1 "Aucun point de collecte trouvé - impossible de créer des collectes"
    echo "Créez d'abord des points de collecte"
else
    print_result 0 "Points de collecte disponibles trouvés"
fi

# 5. Test de création d'une collecte (si données disponibles)
echo -e "\n${YELLOW}5. Test de création d'une collecte...${NC}"
if [[ "$AGENTS_RESPONSE" != *"[]"* ]] && [[ "$POINTS_RESPONSE" != *"[]"* ]]; then
    # Extraire le premier agent et point de collecte
    AGENT_ID=$(echo "$AGENTS_RESPONSE" | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
    POINT_ID=$(echo "$POINTS_RESPONSE" | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
    
    if [ -n "$AGENT_ID" ] && [ -n "$POINT_ID" ]; then
        # Créer une collecte de test
        COLLECTE_DATA="{\"pointCollecte\":{\"id\":$POINT_ID},\"agent\":{\"id\":$AGENT_ID},\"statut\":\"PLANIFIEE\"}"
        CREATE_RESPONSE=$(curl -s -X POST -H "Content-Type: application/json" -d "$COLLECTE_DATA" "$API_BASE/collectes")
        
        if [[ "$CREATE_RESPONSE" == *"id"* ]]; then
            print_result 0 "Collecte créée avec succès"
            echo "Réponse: $CREATE_RESPONSE"
        else
            print_result 1 "Erreur lors de la création de la collecte"
            echo "Réponse: $CREATE_RESPONSE"
        fi
    else
        print_result 1 "Impossible d'extraire les IDs des agents/points de collecte"
    fi
else
    print_result 1 "Données insuffisantes pour tester la création de collecte"
fi

# 6. Vérifier les collectes existantes
echo -e "\n${YELLOW}6. Vérification des collectes existantes...${NC}"
COLLECTES_RESPONSE=$(curl -s "$API_BASE/collectes")
COLLECTES_COUNT=$(echo "$COLLECTES_RESPONSE" | grep -o '"id":[0-9]*' | wc -l)
if [ "$COLLECTES_COUNT" -gt 0 ]; then
    print_result 0 "Collectes trouvées: $COLLECTES_COUNT"
else
    print_result 1 "Aucune collecte trouvée"
fi

echo -e "\n${YELLOW}🎯 Résumé du test:${NC}"
echo "Si tous les tests sont verts, votre application fonctionne correctement"
echo "et les données sont persistées dans MySQL."
echo ""
echo "Pour vérifier manuellement en base:"
echo "mysql -u root -p fastcleaning_db -e 'SELECT COUNT(*) FROM collectes;'" 