-- Script de test pour vérifier les utilisateurs dans la base de données
USE fastcleaning_db;

-- Vérifier les tables
SHOW TABLES;

-- Vérifier les utilisateurs
SELECT id, username, email, role, actif, date_creation FROM utilisateurs;

-- Vérifier un utilisateur spécifique
SELECT id, username, email, password, role, actif FROM utilisateurs WHERE username = 'admin';

-- Vérifier tous les utilisateurs avec leurs rôles
SELECT username, role, actif FROM utilisateurs ORDER BY role, username;

-- Compter les utilisateurs par rôle
SELECT role, COUNT(*) as nombre FROM utilisateurs GROUP BY role; 