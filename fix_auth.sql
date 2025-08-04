-- Script pour vérifier et corriger l'authentification
USE fastcleaning_db;

-- 1. Vérifier les utilisateurs existants
SELECT id, username, role, actif, date_creation FROM utilisateurs;

-- 2. Vérifier l'utilisateur admin spécifiquement
SELECT id, username, role, actif, password FROM utilisateurs WHERE username = 'admin';

-- 3. S'assurer que l'utilisateur admin est actif
UPDATE utilisateurs SET actif = 1 WHERE username = 'admin';

-- 4. Vérifier après la mise à jour
SELECT id, username, role, actif FROM utilisateurs WHERE username = 'admin';

-- 5. Créer un nouvel utilisateur admin si nécessaire
-- INSERT INTO utilisateurs (username, password, nom, prenom, email, telephone, role, adresse, date_creation, actif) 
-- VALUES ('admin2', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Admin', 'System', 'admin2@fastcleaning.com', '0123456789', 'ADMIN', '123 Rue Admin, Ville', NOW(), 1); 