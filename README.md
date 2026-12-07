# Bibliothèque

Ce guide explique comment récupérer le projet depuis GitHub et lancer l'application sous Windows, macOS et Linux. L'interface s'exécute sur l'ordinateur ; la base PostgreSQL fonctionne dans Docker.

## Prérequis

Installe et démarre :

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) avec Docker Compose (sous Linux, le paquet `docker-compose-plugin` de ta distribution convient aussi) ;
- [Git pour Windows](https://git-scm.com/download/win), ou Git fourni par Xcode Command Line Tools (macOS) / ton gestionnaire de paquets (Linux) ;
- un JDK 17 ;
- Maven 3.9 ou plus récent.

Il n'est pas nécessaire d'installer PostgreSQL ni JavaFX séparément. Une connexion Internet est nécessaire au premier lancement pour télécharger les dépendances.

## 1. Cloner le projet depuis GitHub

Sur la page GitHub du projet :

1. Ouvre un terminal dans le dossier où tu veux installer le projet (PowerShell sous Windows, Terminal sous macOS/Linux).
2. Lance la commande suivante :

```powershell
git clone https://github.com/Kamihatest/Projet_bibli.git
```

Entre dans le dossier créé :

Windows :

```powershell
Set-Location .\Projet_bibli
```

Linux/macOS :

```bash
cd Projet_bibli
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

Depuis le dossier du projet :

Windows :

```powershell
Copy-Item .env.example .env
notepad .env
```

Linux/macOS :

```bash
cp .env.example .env
nano .env
```

Dans `.env`, remplace `change-me-before-use` par un mot de passe local de ton choix pour `POSTGRES_PASSWORD`, puis enregistre le fichier. Ne partage pas `.env`.

Le port PostgreSQL par défaut est `5432`. S'il est déjà utilisé sur ton ordinateur, change `POSTGRES_PORT=5432` en `POSTGRES_PORT=5433` dans `.env`.

## 3. Démarrer la base

Laisse Docker Desktop ouvert (sous Linux, assure-toi que le démon Docker tourne), puis exécute depuis le dossier du projet :

```powershell
docker compose up -d db
docker compose run --rm migrate
```

La base est créée avec des exemples d'usagers, de livres, de magazines et d'exemplaires, ainsi que quatre réservations et quatre emprunts en cours. La seconde commande applique aussi les mises à jour du schéma nécessaires. Tu peux la relancer sans supprimer les données.

## 4. Lancer l'application

Depuis le dossier du projet, lance :

Windows :

```powershell
Set-Location .\demo
mvn javafx:run
```

Linux/macOS :

```bash
cd demo
mvn javafx:run
```

Au premier lancement, Maven compile l'application et télécharge les dépendances. La fenêtre de la bibliothèque s'ouvre ensuite. Le mot de passe défini dans `.env` sert uniquement à connecter l'application à la base ; l'application ne demande pas de mot de passe de connexion à l'utilisateur.

## Arrêter et relancer

Ferme la fenêtre de l'application. Pour arrêter PostgreSQL, ouvre un terminal dans le dossier du projet et exécute :

```powershell
docker compose down
```

Cette commande conserve les données. Pour relancer plus tard, démarre Docker Desktop (ou le démon Docker sous Linux) et exécute à nouveau les commandes des étapes 3 et 4.

**Attention :** cette commande efface définitivement la base et toutes ses données :

```powershell
docker compose down -v
```

Ne l'utilise que si tu veux vraiment repartir de zéro.

## En cas de problème

- **Docker ne répond pas** : vérifie que Docker Desktop est démarré (ou que le service `docker` est actif sous Linux : `systemctl status docker`).
- **`docker compose` ne trouve pas le fichier** : vérifie que le terminal est dans le dossier contenant `compose.yaml`.
- **Le port `5432` est déjà utilisé** : configure `POSTGRES_PORT=5433` dans `.env`, puis redémarre la base.
- **`mvn` n'est pas reconnu** : installe Maven et rouvre un terminal. Vérifie aussi que `java -version` indique Java 17.
- **Erreur de mot de passe PostgreSQL après avoir modifié `.env`** : PostgreSQL conserve dans son volume le mot de passe choisi lors de son premier démarrage. Modifier `.env` seul ne change pas le mot de passe d'une base déjà créée.
- **JavaFX ne se lance pas sous Linux (écran noir ou erreur de rendu)** : installe les pilotes graphiques/Mesa à jour pour ta distribution ; certaines distributions nécessitent le paquet `libgl1`.
