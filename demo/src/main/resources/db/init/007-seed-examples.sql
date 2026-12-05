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
    WHERE LOWER(existing.mail) = LOWER(sample.mail)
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

WITH exemples_reservations(mail, titre, auteur, date_reservation) AS (
    VALUES
        ('alice.moreau@example.test', 'Le Jardin des Astres', 'Malo Varenne', '05-12-2026'),
        ('camille.petit@example.test', 'La Ville sous les Pins', 'Nina Solene', '04-12-2026'),
        ('emma.laurent@example.test', 'Les Heures de Papier', 'Camille Dorsay', '03-12-2026'),
        ('jules.chevalier@example.test', 'Le Phare des Saisons', 'Adrien Valmont', '02-12-2026')
),
reservations_candidates AS (
    SELECT LOWER(usager.nom || ' ' || usager.prenom) AS usager_nom,
           oeuvre.id AS oeuvre_id,
           LOWER(oeuvre.nom) AS oeuvre_nom,
           exemple.date_reservation
    FROM exemples_reservations exemple
    JOIN usager ON LOWER(usager.mail) = LOWER(exemple.mail)
    JOIN LATERAL (
        SELECT id, nom
        FROM oeuvre
        WHERE LOWER(nom) = LOWER(exemple.titre)
          AND LOWER(auteur) = LOWER(exemple.auteur)
        ORDER BY id
        LIMIT 1
    ) AS oeuvre ON TRUE
),
reservations_ajoutees AS (
    INSERT INTO reservation (usager, oeuvre, date_de_reservation)
    SELECT exemple.usager_nom, exemple.oeuvre_nom, exemple.date_reservation
    FROM reservations_candidates exemple
    WHERE NOT EXISTS (
        SELECT 1
        FROM reservation existante
        WHERE LOWER(existante.usager) = exemple.usager_nom
          AND LOWER(existante.oeuvre) = exemple.oeuvre_nom
          AND existante.date_de_reservation = exemple.date_reservation
    )
    RETURNING usager, oeuvre, date_de_reservation
)
UPDATE oeuvre cible
SET nb_resa = nb_resa + 1
FROM reservations_candidates exemple
WHERE cible.id = exemple.oeuvre_id
  AND EXISTS (
      SELECT 1
      FROM reservations_ajoutees ajoutee
      WHERE LOWER(ajoutee.usager) = exemple.usager_nom
        AND LOWER(ajoutee.oeuvre) = exemple.oeuvre_nom
        AND ajoutee.date_de_reservation = exemple.date_reservation
  );

WITH exemples_emprunts(mail, titre, auteur, date_emprunt) AS (
    VALUES
        ('benoit.caron@example.test', 'Les Cartes de Verre', 'Elise Ardent', '05-12-2026'),
        ('farid.bernard@example.test', 'Horizons du vivant', 'Redaction Horizons', '04-12-2026'),
        ('hana.fontaine@example.test', 'Atelier numerique', 'Redaction Atelier', '03-12-2026'),
        ('gabriel.leroy@example.test', 'Sciences en partage', 'Collectif Sciences', '02-12-2026')
),
emprunts_candidates AS (
    SELECT usager.id AS usager_id,
           oeuvre.id AS oeuvre_id,
           exemplaire.id AS exemplaire_id,
           exemplaire.etat AS exemplaire_etat,
           exemple.date_emprunt
    FROM exemples_emprunts exemple
    JOIN usager ON LOWER(usager.mail) = LOWER(exemple.mail)
    JOIN LATERAL (
        SELECT id
        FROM oeuvre
        WHERE LOWER(nom) = LOWER(exemple.titre)
          AND LOWER(auteur) = LOWER(exemple.auteur)
        ORDER BY id
        LIMIT 1
    ) AS oeuvre ON TRUE
    CROSS JOIN LATERAL (
        SELECT exemplaire_candidat.id, exemplaire_candidat.etat
        FROM exemplaire exemplaire_candidat
        WHERE exemplaire_candidat.oeuvre_id = oeuvre.id
          AND (
              EXISTS (
                  SELECT 1
                  FROM emprunt existant
                  WHERE existant.usager_id = usager.id
                    AND existant.oeuvre_id = oeuvre.id
                    AND existant.exemplaire_id = exemplaire_candidat.id
              )
              OR (
                  exemplaire_candidat.etat = 'en rayon'
                  AND NOT EXISTS (
                      SELECT 1
                      FROM emprunt existant
                      WHERE existant.exemplaire_id = exemplaire_candidat.id
                  )
              )
          )
        ORDER BY CASE WHEN EXISTS (
            SELECT 1
            FROM emprunt existant
            WHERE existant.usager_id = usager.id
              AND existant.oeuvre_id = oeuvre.id
              AND existant.exemplaire_id = exemplaire_candidat.id
        ) THEN 0 ELSE 1 END, exemplaire_candidat.id
        LIMIT 1
    ) AS exemplaire
),
emprunts_ajoutes AS (
    INSERT INTO emprunt (date_emprunt, usager_id, oeuvre_id, exemplaire_id)
    SELECT exemple.date_emprunt, exemple.usager_id, exemple.oeuvre_id, exemple.exemplaire_id
    FROM emprunts_candidates exemple
    WHERE exemple.exemplaire_etat = 'en rayon'
      AND NOT EXISTS (
          SELECT 1
          FROM emprunt existant
          WHERE existant.usager_id = exemple.usager_id
            AND existant.oeuvre_id = exemple.oeuvre_id
            AND existant.exemplaire_id = exemple.exemplaire_id
      )
    RETURNING exemplaire_id
)
UPDATE exemplaire
SET etat = 'emprunté'
WHERE id IN (SELECT exemplaire_id FROM emprunts_ajoutes);

COMMIT;
