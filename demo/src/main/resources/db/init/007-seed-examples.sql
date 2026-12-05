BEGIN;

INSERT INTO usager (date_de_cotisation, nom, prenom, mail, telephone)
SELECT '05-12-2026', sample.nom, sample.prenom, sample.mail, sample.telephone
FROM (VALUES
    ('Moreau', 'Alice', 'alice.moreau@example.test', '0000000001'),
    ('Caron', 'Benoit', 'benoit.caron@example.test', '0000000002'),
    ('Petit', 'Camille', 'camille.petit@example.test', '0000000003'),
    ('Robert', 'David', 'david.robert@example.test', '0000000004'),
    ('Laurent', 'Emma', 'emma.laurent@example.test', '0000000005'),
    ('Bernard', 'Farid', 'farid.bernard@example.test', '0000000006'),
    ('Leroy', 'Gabriel', 'gabriel.leroy@example.test', '0000000007'),
    ('Fontaine', 'Hana', 'hana.fontaine@example.test', '0000000008'),
    ('Marchand', 'Ines', 'ines.marchand@example.test', '0000000009'),
    ('Chevalier', 'Jules', 'jules.chevalier@example.test', '0000000010')
) AS sample(nom, prenom, mail, telephone)
WHERE NOT EXISTS (
    SELECT 1
    FROM usager existing
    WHERE existing.mail = sample.mail
);

WITH sample_oeuvres(nom, auteur, type, numero) AS (
    VALUES
        ('Les Cartes de Verre', 'Elise Ardent', 'Livre', NULL),
        ('Le Jardin des Astres', 'Malo Varenne', 'Livre', NULL),
        ('La Ville sous les Pins', 'Nina Solene', 'Livre', NULL),
        ('Les Heures de Papier', 'Camille Dorsay', 'Livre', NULL),
        ('Le Phare des Saisons', 'Adrien Valmont', 'Livre', NULL),
        ('Horizons du vivant', 'Redaction Horizons', 'Magazine', '01'),
        ('Atelier numerique', 'Redaction Atelier', 'Magazine', '02'),
        ('Sciences en partage', 'Collectif Sciences', 'Magazine', '03'),
        ('Voyages ordinaires', 'Redaction Voyages', 'Magazine', '04'),
        ('Memoire des villes', 'Collectif Urbanisme', 'Magazine', '05')
)
INSERT INTO oeuvre (nom, auteur, nb_resa)
SELECT sample.nom, sample.auteur, 0
FROM sample_oeuvres sample
WHERE NOT EXISTS (
    SELECT 1
    FROM oeuvre existing
    WHERE LOWER(existing.nom) = LOWER(sample.nom)
      AND LOWER(existing.auteur) = LOWER(sample.auteur)
);

WITH sample_oeuvres(nom, auteur, type, numero) AS (
    VALUES
        ('Les Cartes de Verre', 'Elise Ardent', 'Livre', NULL),
        ('Le Jardin des Astres', 'Malo Varenne', 'Livre', NULL),
        ('La Ville sous les Pins', 'Nina Solene', 'Livre', NULL),
        ('Les Heures de Papier', 'Camille Dorsay', 'Livre', NULL),
        ('Le Phare des Saisons', 'Adrien Valmont', 'Livre', NULL),
        ('Horizons du vivant', 'Redaction Horizons', 'Magazine', '01'),
        ('Atelier numerique', 'Redaction Atelier', 'Magazine', '02'),
        ('Sciences en partage', 'Collectif Sciences', 'Magazine', '03'),
        ('Voyages ordinaires', 'Redaction Voyages', 'Magazine', '04'),
        ('Memoire des villes', 'Collectif Urbanisme', 'Magazine', '05')
)
INSERT INTO livre (oeuvre_id)
SELECT oeuvre.id
FROM sample_oeuvres sample
JOIN oeuvre ON LOWER(oeuvre.nom) = LOWER(sample.nom)
           AND LOWER(oeuvre.auteur) = LOWER(sample.auteur)
WHERE sample.type = 'Livre'
  AND NOT EXISTS (
      SELECT 1 FROM livre existing WHERE existing.oeuvre_id = oeuvre.id
  );

WITH sample_oeuvres(nom, auteur, type, numero) AS (
    VALUES
        ('Les Cartes de Verre', 'Elise Ardent', 'Livre', NULL),
        ('Le Jardin des Astres', 'Malo Varenne', 'Livre', NULL),
        ('La Ville sous les Pins', 'Nina Solene', 'Livre', NULL),
        ('Les Heures de Papier', 'Camille Dorsay', 'Livre', NULL),
        ('Le Phare des Saisons', 'Adrien Valmont', 'Livre', NULL),
        ('Horizons du vivant', 'Redaction Horizons', 'Magazine', '01'),
        ('Atelier numerique', 'Redaction Atelier', 'Magazine', '02'),
        ('Sciences en partage', 'Collectif Sciences', 'Magazine', '03'),
        ('Voyages ordinaires', 'Redaction Voyages', 'Magazine', '04'),
        ('Memoire des villes', 'Collectif Urbanisme', 'Magazine', '05')
)
INSERT INTO magazine (oeuvre_id, numero)
SELECT oeuvre.id, sample.numero
FROM sample_oeuvres sample
JOIN oeuvre ON LOWER(oeuvre.nom) = LOWER(sample.nom)
           AND LOWER(oeuvre.auteur) = LOWER(sample.auteur)
WHERE sample.type = 'Magazine'
  AND NOT EXISTS (
      SELECT 1 FROM magazine existing WHERE existing.oeuvre_id = oeuvre.id
  );

WITH sample_oeuvres(nom, auteur) AS (
    VALUES
        ('Les Cartes de Verre', 'Elise Ardent'),
        ('Le Jardin des Astres', 'Malo Varenne'),
        ('La Ville sous les Pins', 'Nina Solene'),
        ('Les Heures de Papier', 'Camille Dorsay'),
        ('Le Phare des Saisons', 'Adrien Valmont'),
        ('Horizons du vivant', 'Redaction Horizons'),
        ('Atelier numerique', 'Redaction Atelier'),
        ('Sciences en partage', 'Collectif Sciences'),
        ('Voyages ordinaires', 'Redaction Voyages'),
        ('Memoire des villes', 'Collectif Urbanisme')
)
INSERT INTO exemplaire (oeuvre_id, etat)
SELECT oeuvre.id, 'en rayon'
FROM sample_oeuvres sample
JOIN oeuvre ON LOWER(oeuvre.nom) = LOWER(sample.nom)
           AND LOWER(oeuvre.auteur) = LOWER(sample.auteur)
CROSS JOIN LATERAL generate_series(
    1,
    GREATEST(
        0,
        5 - (SELECT COUNT(*) FROM exemplaire WHERE exemplaire.oeuvre_id = oeuvre.id)
    )
) AS exemplaire_a_ajouter(numero);

COMMIT;
