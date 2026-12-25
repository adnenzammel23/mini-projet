CREATE TABLE utilisateurs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(180) NOT NULL,
    mot_de_passe VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_utilisateur_email UNIQUE (email)
);

CREATE TABLE administrateurs (
    id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_administrateur_utilisateur FOREIGN KEY (id) REFERENCES utilisateurs (id)
);

CREATE TABLE enseignants (
    id BIGINT NOT NULL,
    departement VARCHAR(120) NOT NULL,
    specialite VARCHAR(120) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_enseignant_utilisateur FOREIGN KEY (id) REFERENCES utilisateurs (id)
);

CREATE TABLE etudiants (
    id BIGINT NOT NULL,
    matricule VARCHAR(40) NOT NULL,
    filiere VARCHAR(120) NOT NULL,
    niveau VARCHAR(40) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_etudiant_matricule UNIQUE (matricule),
    CONSTRAINT fk_etudiant_utilisateur FOREIGN KEY (id) REFERENCES utilisateurs (id)
);

CREATE TABLE entreprises (
    id BIGINT NOT NULL AUTO_INCREMENT,
    raison_sociale VARCHAR(180) NOT NULL,
    secteur VARCHAR(120),
    adresse VARCHAR(255),
    email_contact VARCHAR(180),
    PRIMARY KEY (id),
    CONSTRAINT uk_entreprises_raison_sociale UNIQUE (raison_sociale)
);

CREATE TABLE stages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sujet VARCHAR(200) NOT NULL,
    date_debut DATE NOT NULL,
    date_fin DATE NOT NULL,
    statut VARCHAR(20) NOT NULL,
    etudiant_id BIGINT NOT NULL,
    entreprise_id BIGINT NOT NULL,
    encadrant_id BIGINT,
    PRIMARY KEY (id),
    INDEX idx_stage_statut (statut),
    INDEX idx_stage_etudiant (etudiant_id),
    INDEX idx_stage_encadrant (encadrant_id),
    INDEX idx_stage_entreprise (entreprise_id),
    CONSTRAINT fk_stage_etudiant FOREIGN KEY (etudiant_id) REFERENCES etudiants (id),
    CONSTRAINT fk_stage_entreprise FOREIGN KEY (entreprise_id) REFERENCES entreprises (id),
    CONSTRAINT fk_stage_encadrant FOREIGN KEY (encadrant_id) REFERENCES enseignants (id),
    CONSTRAINT ck_stage_dates CHECK (date_fin > date_debut)
);

CREATE TABLE etapes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    titre VARCHAR(160) NOT NULL,
    ordre INT NOT NULL,
    pourcentage INT NOT NULL DEFAULT 0,
    commentaire VARCHAR(2000),
    statut VARCHAR(20) NOT NULL,
    date_validation DATETIME(6),
    stage_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_etape_stage_ordre (stage_id, ordre),
    CONSTRAINT fk_etape_stage FOREIGN KEY (stage_id) REFERENCES stages (id) ON DELETE CASCADE,
    CONSTRAINT ck_etape_pourcentage CHECK (pourcentage BETWEEN 0 AND 100)
);

CREATE TABLE reunions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    date_heure DATETIME(6) NOT NULL,
    lieu_ou_lien VARCHAR(300),
    compte_rendu VARCHAR(4000),
    statut VARCHAR(20) NOT NULL,
    stage_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_reunion_stage_date (stage_id, date_heure),
    CONSTRAINT fk_reunion_stage FOREIGN KEY (stage_id) REFERENCES stages (id) ON DELETE CASCADE
);

CREATE TABLE observations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    type VARCHAR(20) NOT NULL,
    contenu VARCHAR(4000) NOT NULL,
    date DATETIME(6) NOT NULL,
    stage_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_observation_stage_date (stage_id, date),
    CONSTRAINT fk_observation_stage FOREIGN KEY (stage_id) REFERENCES stages (id) ON DELETE CASCADE
);

CREATE TABLE livrables (
    id BIGINT NOT NULL AUTO_INCREMENT,
    titre VARCHAR(180) NOT NULL,
    url VARCHAR(1000) NOT NULL,
    date_depot DATETIME(6) NOT NULL,
    stage_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_livrable_stage_date (stage_id, date_depot),
    CONSTRAINT fk_livrable_stage FOREIGN KEY (stage_id) REFERENCES stages (id) ON DELETE CASCADE
);
