# Bibliothèque

Ce guide explique comment récupérer le projet depuis GitHub et lancer l'application sous Windows. L'interface s'exécute sur l'ordinateur ; la base PostgreSQL fonctionne dans Docker.

## Prérequis

Installe et démarre :

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) avec Docker Compose ;
- [Git pour Windows](https://git-scm.com/download/win) ;
- un JDK 17 ;
- Maven 3.9 ou plus récent.

Il n'est pas nécessaire d'installer PostgreSQL ni JavaFX séparément. Une connexion Internet est nécessaire au premier lancement pour télécharger les dépendances.

## 1. Cloner le projet depuis GitHub

Sur la page GitHub du projet :

1. Ouvre PowerShell dans le dossier où tu veux installer le projet.
2. Lance la commande suivante :

```powershell
git clone https://github.com/Kamihatest/Projet_bibli.git
```

Entre dans le dossier créé :

```powershell
Set-Location .\Projet_bibli
```

Vous devez maintenant être dans le dossier qui contient `compose.yaml` et `.env.example`.

Vérifie que les outils sont disponibles :

```powershell
git --version
docker compose version
java -version
mvn -version
```

## 2. Configurer la base de données

Dans PowerShell, depuis le dossier du projet :

```powershell
Copy-Item .env.example .env
notepad .env
```

Dans `.env`, remplace `change-me-before-use` par un mot de passe local de ton choix pour `POSTGRES_PASSWORD`, puis enregistre le fichier. Ne partage pas `.env`.

Le port PostgreSQL par défaut est `5432`. S'il est déjà utilisé sur ton ordinateur, change `POSTGRES_PORT=5432` en `POSTGRES_PORT=5433` dans `.env`.

## 3. Démarrer la base

Laisse Docker Desktop ouvert, puis exécute depuis le dossier du projet :

```powershell
docker compose up -d db
docker compose run --rm migrate
```

La base est créée avec des exemples d'usagers, de livres, de magazines et d'exemplaires, ainsi que quatre réservations et quatre emprunts en cours. La seconde commande applique aussi les mises à jour du schéma nécessaires. Tu peux la relancer sans supprimer les données.

## 4. Lancer l'application

Depuis le dossier du projet, lance :

```powershell
Set-Location .\demo
mvn javafx:run
```

Au premier lancement, Maven compile l'application et télécharge les dépendances. La fenêtre de la bibliothèque s'ouvre ensuite. Le mot de passe défini dans `.env` sert uniquement à connecter l'application à la base ; l'application ne demande pas de mot de passe de connexion à l'utilisateur.

## Arrêter et relancer

Ferme la fenêtre de l'application. Pour arrêter PostgreSQL, ouvre PowerShell dans le dossier du projet et exécute :

```powershell
docker compose down
```

Cette commande conserve les données. Pour relancer plus tard, démarre Docker Desktop et exécute à nouveau les commandes des étapes 3 et 4.

**Attention :** cette commande efface définitivement la base et toutes ses données :

```powershell
docker compose down -v
```

Ne l'utilise que si tu veux vraiment repartir de zéro.

## En cas de problème

- **Docker ne répond pas** : vérifie que Docker Desktop est démarré.
- **`docker compose` ne trouve pas le fichier** : vérifie que PowerShell est dans le dossier contenant `compose.yaml`.
- **Le port `5432` est déjà utilisé** : configure `POSTGRES_PORT=5433` dans `.env`, puis redémarre la base.
- **`mvn` n'est pas reconnu** : installe Maven et rouvre PowerShell. Vérifie aussi que `java -version` indique Java 17.
- **Erreur de mot de passe PostgreSQL après avoir modifié `.env`** : PostgreSQL conserve dans son volume le mot de passe choisi lors de son premier démarrage. Modifier `.env` seul ne change pas le mot de passe d'une base déjà créée.
