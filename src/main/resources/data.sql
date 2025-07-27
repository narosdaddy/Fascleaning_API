-- Insertion des utilisateurs de test (mot de passe: "password" encodé avec BCrypt)
INSERT INTO utilisateurs (username, password, nom, prenom, email, telephone, role, adresse, date_creation, actif) VALUES
('admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Admin', 'System', 'admin@fastcleaning.com', '0123456789', 'ADMIN', '123 Rue Admin, Ville', CURRENT_TIMESTAMP, true),
('agent1', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Dupont', 'Jean', 'agent1@fastcleaning.com', '0123456790', 'AGENT', '456 Rue Agent, Ville', CURRENT_TIMESTAMP, true),
('agent2', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Martin', 'Pierre', 'agent2@fastcleaning.com', '0123456791', 'AGENT', '789 Rue Agent, Ville', CURRENT_TIMESTAMP, true),
('client1', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Durand', 'Marie', 'client1@example.com', '0123456792', 'CLIENT', '321 Rue Client, Ville', CURRENT_TIMESTAMP, true),
('client2', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Leroy', 'Sophie', 'client2@example.com', '0123456793', 'CLIENT', '654 Rue Client, Ville', CURRENT_TIMESTAMP, true);

-- Insertion des points de collecte de test
INSERT INTO points_collecte (nom, adresse, latitude, longitude, description, type_dechet, capacite_max, niveau_remplissage, date_creation, actif) VALUES
('Point Collecte Centre-Ville', 'Place de la République, Centre-Ville', 48.8566, 2.3522, 'Point de collecte principal du centre-ville', 'ORDURES_MENAGERES', 1000, 75, CURRENT_TIMESTAMP, true),
('Point Recyclage Parc', 'Parc Municipal, Avenue des Fleurs', 48.8600, 2.3500, 'Point de collecte pour le recyclage', 'RECYCLAGE', 500, 45, CURRENT_TIMESTAMP, true),
('Point Verre Quartier Nord', 'Rue du Commerce, Quartier Nord', 48.8700, 2.3400, 'Point de collecte pour le verre', 'VERRE', 300, 20, CURRENT_TIMESTAMP, true),
('Point Organique Marché', 'Place du Marché, Quartier Sud', 48.8500, 2.3600, 'Point de collecte pour les déchets organiques', 'ORGANIQUE', 800, 90, CURRENT_TIMESTAMP, true),
('Point Dangereux Zone Industrielle', 'Zone Industrielle, Route Nationale', 48.8800, 2.3300, 'Point de collecte pour les déchets dangereux', 'DANGEREUX', 200, 15, CURRENT_TIMESTAMP, true);

-- Insertion des tournées de test
INSERT INTO tournees (nom, description, agent_id, date_planification, statut, date_creation, actif) VALUES
('Tournee Matin Centre-Ville', 'Collecte matinale du centre-ville', 2, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 1 DAY), 'PLANIFIEE', CURRENT_TIMESTAMP, true),
('Tournee Apres-midi Parcs', 'Collecte des parcs et espaces verts', 3, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 2 DAY), 'PLANIFIEE', CURRENT_TIMESTAMP, true),
('Tournee Soir Quartiers', 'Collecte de soiree des quartiers residentiels', 2, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 3 DAY), 'PLANIFIEE', CURRENT_TIMESTAMP, true);

-- Insertion des collectes de test
INSERT INTO collectes (point_collecte_id, agent_id, tournee_id, date_collecte, quantite_collectee, statut, observations, niveau_avant_collecte, niveau_apres_collecte, date_creation, actif) VALUES
(1, 2, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 1 DAY), 750.5, 'TERMINEE', 'Collecte normale', 85, 10, CURRENT_TIMESTAMP, true),
(2, 3, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 2 DAY), 225.0, 'TERMINEE', 'Collecte partielle', 45, 0, CURRENT_TIMESTAMP, true),
(3, 2, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 3 DAY), 60.0, 'TERMINEE', 'Collecte complete', 20, 0, CURRENT_TIMESTAMP, true);

-- Insertion des notifications de test
INSERT INTO notifications (utilisateur_id, titre, message, type, statut, date_creation) VALUES
(2, 'Nouvelle tournée assignée', 'Vous avez une nouvelle tournée planifiée pour demain', 'TOURNEE_ASSIGNEE', 'NON_LUE', CURRENT_TIMESTAMP),
(3, 'Point de collecte plein', 'Le point de collecte Centre-Ville nécessite une collecte urgente', 'PROBLEME_DETECTE', 'NON_LUE', CURRENT_TIMESTAMP),
(4, 'Rappel collecte', 'N\'oubliez pas de sortir vos poubelles demain', 'RAPPEL', 'NON_LUE', CURRENT_TIMESTAMP);

-- Insertion des réclamations de test
INSERT INTO reclamations (utilisateur_id, point_collecte_id, titre, description, type, statut, priorite, date_creation) VALUES
(4, 1, 'Point de collecte plein', 'Le point de collecte est plein depuis 3 jours', 'POINT_COLLECTE_PLEIN', 'OUVERTE', 'HAUTE', CURRENT_TIMESTAMP),
(5, 2, 'Odeur désagréable', 'Il y a une odeur désagréable près du point de collecte', 'ODEUR', 'OUVERTE', 'MOYENNE', CURRENT_TIMESTAMP),
(4, 3, 'Point endommagé', 'Le point de collecte semble endommagé', 'POINT_COLLECTE_ENDOMMAGE', 'EN_COURS', 'HAUTE', CURRENT_TIMESTAMP);

-- Insertion de l'historique des collectes de test
INSERT INTO historique_collectes (collecte_id, point_collecte_id, agent_id, date_collecte, quantite_collectee, statut, observations, niveau_avant_collecte, niveau_apres_collecte, duree_collecte_minutes, date_creation) VALUES
(1, 1, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 1 DAY), 750.5, 'TERMINEE', 'Collecte normale', 85, 10, 45, CURRENT_TIMESTAMP),
(2, 2, 3, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 2 DAY), 225.0, 'TERMINEE', 'Collecte partielle', 45, 0, 30, CURRENT_TIMESTAMP),
(3, 3, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 3 DAY), 60.0, 'TERMINEE', 'Collecte complete', 20, 0, 15, CURRENT_TIMESTAMP); 