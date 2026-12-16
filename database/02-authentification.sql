-- BiblioLab phase 2 : comptes de connexion.
-- À exécuter dans la base bibliolab, après 01-creation-et-donnees.sql.
-- Table indépendante des trois autres (aucune clé étrangère). On ne l'appelle pas user : mot réservé en PostgreSQL.
-- Les mots de passe ne sont jamais stockés en clair : on stocke un hash BCrypt.

CREATE TABLE app_user (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL
);

-- Comptes de démonstration (pour le TD uniquement) :
-- admin / Admin#2026 -> rôle ADMIN
-- reader / Reader#2026 -> rôle USER
-- Ces mots de passe sont publics : ne jamais les reprendre dans un vrai projet.
-- « $2a$10$ » : version 2a de BCrypt, coût de calcul 10.
INSERT INTO app_user (username, password_hash, role)
VALUES ('admin', '$2a$10$5Jkg2rMm0TFg3fYeu4oSBuwWjIkfVLD/Xb/mD3hj/HGdNiAbM77Ne', 'ADMIN'),
       ('reader', '$2a$10$N/haOWwyAG.Ds1KZsTANuubv8LJCZYuAN/y8qAqyBmQxmrGSDbkKS', 'USER');
