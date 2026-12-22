# TP30 — Pipeline CI/CD Jenkins, GitHub, Docker et Ngrok

Ce dépôt contient le mini service Spring Boot et le pipeline Jenkins demandés par le [TP30](https://mliaedu.toubkalit.com/student/courses/7/labs/273). Le pipeline récupère la branche configurée par le job, compile et teste avec Maven, construit l’image Docker, redémarre le service avec Compose, puis vérifie l’API HTTP et Actuator.

## Prérequis Jenkins

Installer les plugins **Pipeline**, **Git**, **JUnit** et **Docker Pipeline** si nécessaire. Dans **Manage Jenkins → Tools**, déclarer un JDK nommé `jdk21` et Maven nommé `maven`. L’agent Windows doit pouvoir exécuter `docker compose` et joindre le moteur Docker. Créer un job Pipeline lié à ce dépôt avec **GitHub hook trigger for GITScm polling** activé. `checkout scm` reprend les informations SCM du job.

## Lancer le pipeline

Un push sur la branche suivie par le job lance la séquence :

1. `mvn -B clean verify` compile et exécute les tests.
2. `docker compose build tp30-app` fabrique l’image.
3. `docker compose up -d --force-recreate tp30-app` déploie sur `127.0.0.1:8585`.
4. Le smoke test vérifie `/` et `/actuator/health`.

Pour lancer l’application sans Jenkins, depuis le dossier du dépôt :

```powershell
mvn -B clean package
docker compose up --build -d
Invoke-RestMethod http://127.0.0.1:8585/
Invoke-RestMethod http://127.0.0.1:8585/actuator/health
docker compose down
```

## Déclenchement automatique avec Ngrok

Installer Ngrok depuis sa source officielle. Associer le jeton localement avec `ngrok config add-authtoken <token>` ; ne jamais l’enregistrer dans Git. Lancer Jenkins sur le port 8080, puis démarrer `ngrok http http://localhost:8080`. Dans **Settings → Webhooks** du dépôt, ajouter `https://<URL_NGROK>/github-webhook/`, choisir `application/json` et **Just the push event**. Dans **Recent Deliveries**, le webhook doit obtenir une réponse HTTP 200.

## Notes de sécurité et validation

Le conteneur s’exécute sous un utilisateur non privilégié et le port est lié à localhost. Ngrok expose temporairement Jenkins à Internet : garder l’authentification Jenkins active et arrêter le tunnel après le TP. Jenkins, Docker Desktop et Ngrok doivent tourner sur la machine pour vérifier le pipeline de bout en bout. Le README décrit les étapes ; le résultat d’exécution dépend de ces services locaux.

La compilation locale initiale n’a pas pu télécharger le parent Spring Boot depuis Maven Central car l’accès réseau a été refusé. Le pipeline exécutera `mvn clean verify` sur l’agent Jenkins, où les dépendances doivent être accessibles.

## Captures d’Exécution

### 1. Tableau de bord Jenkins (`my-project`)
![Tableau de bord Jenkins](screenshots/01_jenkins_dashboard.png)

### 2. Configuration de Maven (`Manage Jenkins → Tools`)
![Configuration Maven dans Jenkins Tools](screenshots/02_jenkins_tools_maven.png)

### 3. Job Pipeline `my-project` (Build #1 — `SUCCESS`)
![Job Pipeline my-project](screenshots/03_jenkins_job_my_project.png)

### 4. Vue des Stages (`Pipeline Overview / Stages`)
![Stages du pipeline TP 30](screenshots/04_jenkins_pipeline_stages.png)

### 5. Console Output Jenkins (`BUILD SUCCESS`)
![Console Output Jenkins TP 30](screenshots/05_jenkins_console_output.png)

### 6. Application Spring Boot dans Docker (`http://localhost:8585/`)
![Application Java TP 30 sur localhost:8585](screenshots/06_tp30_java_app_8585.png)

---
