# Mma.Admin

## Description

`Mma.Admin` est une application console pour administrer les occupations de salles de réunion. Elle permet, entre autres choses, de réserver des créneaux et de chercher des disponibilités.

L'application est à déployer sur les postes des membres du personnel responsables d'administrer les salles de réunion.

## Développer le projet

### Prérequis

Vous devez avoir le JDK 21 installé sur votre machine. Pour récupérer le projet, il est préférable d'avoir un client `git` installé. Enfin, nous vous recommandons d'utiliser un EDI comme IntelliJ ou Eclipse.

**Fichiers necessaires :** Vous devez avoir les fichiers suivants comme prérequis : 
-  rooms.csv : qui contient la liste de toutes les salles;
- users.csv : qui contient la liste de tous les utilisateurs;

> **NOTE**
> 
> **Repertoire pour les fichiers prérequis :** Tous les fichiers cités ci-haut doivent être dans le repertoire /mma.admin\app\src\main\resources\.

### Construction

```bash
# Clonez le dépôt
> git clone git@git.helmo.be:students/info/q220224/mma.admin.git

> cd mma.admin\app # Accédez au répertoire du projet
> gradle build # Construisez le projet 
> gradle test # Exécutez les tests unitaires
```

## Utilisation
Placez vous dans le repertoire mma.admin\app de l'application et exécuter l'une des commandes ci-dessous:

**Exécution de l'application avec un fichier calendar.ics :**

- **gradle run --args="--dir=src/main/resources/"** pour exécuter l'application.
> - --dir : est l'option pour définir le repertoire des fichiers prérequis de l'application. Ce repertoire est aussi le lieu ou sera stocké le fichier calendar.ics contenant les reservations.
> - src/main/resources/ : est le chemin du repertoire contenant les fichiers prérequis.

**Exécution de l'application avec une base de données :** gradle run --args="--url=jdbc:mysql://192.168.132.200:13306/Q220224 --user=Q220224 --pass=0224".
> url : est l'url de connexion à la base de données.
> user : est le nom d'utilisateur de la base de données.
> pass : est le mot de passe utilisateur de la base de données.

Tous ces paramètres sont nécessaires sinon, l'application va s'arreter et afficher un méssage d'erreur.
