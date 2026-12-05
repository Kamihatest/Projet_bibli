# Projet_bibli

## Prérequis

- Docker Desktop avec Docker Compose (`docker compose`)
- Une connexion Internet au premier lancement pour télécharger les images et dépendances

Le projet utilise PostgreSQL. Compose démarre une base de développement, crée les tables `usager` et `reservation`, et peut exécuter les tests d'intégration Java contre cette base.

## Premier lancement

Depuis le dossier `Projet_bibli` :

```powershell
Copy-Item .env.example .env
```

Modifie `.env` et remplace `POSTGRES_PASSWORD` par un mot de passe local. Ne partage pas ce fichier et ne l'inclus pas dans une archive.

Démarrer uniquement PostgreSQL :

```powershell
docker compose up -d db
```

Exécuter les tests JUnit dans un conteneur après le démarrage de PostgreSQL :

```powershell
docker compose --profile test run --build --rm tests
```

Les tests vérifient les opérations d'usager et la création de réservations. Pour arrêter PostgreSQL sans perdre les données :

```powershell
docker compose down
```

Les données restent dans le volume Docker `postgres_data`. Pour supprimer ce volume et toutes les données qu'il contient :

```powershell
docker compose down -v
```

Les scripts `demo/src/main/resources/db/init/*.sql` sont appliqués par le service `migrate` avant le démarrage de l'application ou des tests. Ils utilisent `CREATE TABLE IF NOT EXISTS`, donc ils ajoutent les tables manquantes sans réinitialiser les données d'un volume existant.

## Réservations

Créer une réservation en Java avec `new Reservation(usager, oeuvre, date)` l'enregistre dans la table `reservation`. La colonne `usager` contient le nom suivi du prénom, `oeuvre` contient le nom de l'œuvre, et `date_de_reservation` garde la date fournie sous forme de texte.

La méthode `Identifier(usager, date)` relit la réservation correspondante et renvoie un objet `Reservation`, ou `null` si aucune ligne ne correspond. Comme elle ne prend pas l'œuvre en critère, elle lève une `SQLException` si plusieurs réservations existent pour le même usager et la même date plutôt que d'en choisir une arbitrairement.

Pour consulter les réservations dans PostgreSQL :

```sql
SELECT usager, oeuvre, date_de_reservation
FROM reservation;
```

## Lancer le Main pour lire ou créer l'usager d'exemple

Depuis `Projet_bibli`, lance le profil `app` :

```powershell
docker compose --profile app run --build --rm app
```

Le programme recherche dans PostgreSQL l'usager dont l'adresse e-mail est `Lucas@bibliotheque.test`. S'il n'existe pas, il crée l'usager d'exemple ; s'il existe déjà, il ne crée pas de doublon. Dans les deux cas, il affiche son ID, son nom, son prénom et son e-mail. Pour utiliser une autre adresse, modifie `MAIL_EXEMPLE` dans `demo/src/main/java/com/example/Main.java`.

## Créer et vérifier un usager

Démarrer PostgreSQL si ce n'est pas déjà fait :

```powershell
docker compose up -d db
```

Ouvrir une session PostgreSQL dans le conteneur :

```powershell
docker compose exec db sh -lc 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
```

À l'invite `Bibliotheque=#`, créer un usager. Remplace les valeurs d'exemple par les informations souhaitées :

```sql
INSERT INTO usager (date_de_cotisation, nom, prenom, mail, telephone)
VALUES ('2026-12-05', 'Martin', 'Sophie', 'sophie@example.test', '0612345678')
RETURNING id;
```

La commande retourne l'identifiant créé. Pour confirmer l'enregistrement, recherche l'usager par son adresse e-mail :

```sql
SELECT id, date_de_cotisation, nom, prenom, mail, telephone
FROM usager
WHERE mail = 'sophie@example.test';
```

Remplace l'adresse par celle saisie dans l'insertion. Si la requête renvoie une ligne, l'usager est enregistré. Quitte `psql` avec `\q`. L'enregistrement reste dans le volume `postgres_data` après `docker compose down`.

## Emporter la base sur un autre ordinateur

Sur l'ordinateur source, avec `.env` configuré et la base démarrée, créer une sauvegarde :

```powershell
docker compose --profile backup run --rm backup
```

Le fichier `backup/Bibliotheque.dump` contient le schéma et les données de la base. Il peut contenir des données personnelles : protège-le et ne le publie pas.

Dans l'archive à transférer, inclure le projet, `.env.example` et `backup/Bibliotheque.dump`. Ne pas inclure `.env`. Sur l'autre ordinateur :

1. Installer Docker Desktop.
2. Créer un nouveau `.env` à partir de `.env.example` et choisir un nouveau mot de passe.
3. Depuis le dossier du projet, restaurer la sauvegarde :

```powershell
Copy-Item .env.example .env
# Modifier ensuite .env et remplacer POSTGRES_PASSWORD
docker compose --profile restore run --rm restore
```

La restauration remplace les objets correspondants dans la base du projet. Elle ne doit pas être lancée sur une base contenant des données à conserver.

La sauvegarde doit être restaurée avec une version de PostgreSQL compatible avec celle qui l'a créée. Compose utilise PostgreSQL 16 (`postgres:16-alpine`) ; si la base source utilise une autre version majeure, adapte cette image avant l'export et la restauration.

## Configuration hors Docker

Les opérations Java utilisent uniquement les variables d'environnement `DB_URL`, `DB_USER` et `DB_PASSWORD` : elles ne se connectent plus à une base locale via `config.properties`. Compose configure ces variables pour les tests, avec `DB_URL=jdbc:postgresql://db:5432/...` afin que le conteneur Java joigne le conteneur PostgreSQL par le réseau Docker.

Le fichier `.env` est lu par Docker Compose, pas automatiquement par un processus Java lancé directement depuis Windows. Pour exécuter les opérations Java avec la base Docker, utilise les commandes Compose de ce README. `Main` crée l'usager d'exemple ; il ne démarre pas encore une interface interactive.

## État du projet

Cette configuration Docker fournit PostgreSQL et l'exécution des tests d'intégration. `Main` crée l'usager d'exemple uniquement s'il n'existe pas encore, puis affiche ses informations ; il ne démarre pas encore une interface de bibliothèque. Plusieurs méthodes de `IHM`, `Gestion`, `Emprunt`, `Exemplaire`, `Oeuvre` et `Reservation` sont encore des squelettes.
