UPDATE usager
SET nom = LOWER(nom),
    prenom = LOWER(prenom),
    mail = LOWER(mail),
    telephone = LOWER(telephone)
WHERE nom <> LOWER(nom)
   OR prenom <> LOWER(prenom)
   OR mail <> LOWER(mail)
   OR telephone <> LOWER(telephone);

UPDATE oeuvre
SET nom = LOWER(nom),
    auteur = LOWER(auteur)
WHERE nom <> LOWER(nom)
   OR auteur <> LOWER(auteur);

UPDATE exemplaire
SET etat = LOWER(etat)
WHERE etat <> LOWER(etat);

UPDATE reservation
SET usager = LOWER(usager),
    oeuvre = LOWER(oeuvre)
WHERE usager <> LOWER(usager)
   OR oeuvre <> LOWER(oeuvre);

UPDATE magazine
SET numero = LOWER(numero)
WHERE numero <> LOWER(numero);
