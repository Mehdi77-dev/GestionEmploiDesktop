CREATE DATABASE IF NOT EXISTS gestion_emploi_db;

USE gestion_emploi_db;

CREATE TABLE IF NOT EXISTS offres (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titre VARCHAR(100) NOT NULL,
    description TEXT,
    ville VARCHAR(100),
    salaire DOUBLE,
    contact_recruteur VARCHAR(100),
    competences TEXT
);

INSERT INTO offres (titre, description, ville, salaire, contact_recruteur, competences) VALUES 
('Développeur Java Jr', 'Maintenance évolutive sur stack Spring Boot', 'Paris', 35000, 'rh@tech.com', '- Java 17\n- Spring Boot\n- SQL'),
('Tech Lead Fullstack', 'React + Node, encadrement équipe 5 pers', 'Lyon', 65000, 'job@start.up', '- React\n- Node.js\n- Leadership');

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100),
    prenom VARCHAR(100),
    sexe VARCHAR(20),
    poste VARCHAR(100),
    email VARCHAR(150) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);

