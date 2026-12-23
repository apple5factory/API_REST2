# Devoir 1 — Registre de modèles ML

## Démarrer dans IntelliJ IDEA

1. Extraire le ZIP dans un nouveau dossier, par exemple D:\Projets. Ne pas écraser un ancien devoir.
2. Dans IntelliJ, choisir File > Open, sélectionner le pom.xml du dossier devoir1 et choisir Open as Project.
3. Dans File > Project Structure > Project, sélectionner le JDK 21. Si nécessaire, utiliser Download JDK.
4. Attendre la synchronisation Maven. Une connexion Internet est nécessaire au premier chargement des dépendances.
5. Dans src/main/java/com/demo/devoir1, ouvrir Devoir1Application.java et cliquer sur le triangle vert de la méthode main.
6. Ouvrir http://localhost:8080/api/users dans le navigateur. La liste contient Imane Idrissi, ajoutée par data.sql.

H2 fonctionne en mémoire. Chaque redémarrage efface les changements et recharge data.sql.
Si le port 8080 est occupé, arrêter l'ancienne application avec le carré rouge dans IntelliJ.
Si IntelliJ ne reconnaît pas les getters de Lombok, recharger Maven et vérifier Settings > Build, Execution, Deployment > Compiler > Annotation Processors > Enable annotation processing.

## Essayer les 18 opérations

Dans Postman, cliquer sur Import et choisir Devoir1.postman_collection.json.
Laisser l’application en marche et envoyer les requêtes dans l’ordre, de 01 à 31.
Les scripts Postman mémorisent automatiquement les identifiants de création.
Après un redémarrage, recommencer à 01. Une méthode HTTP non prévue renvoie 405 METHOD_NOT_ALLOWED. Les requêtes 16 à 20, 26, 27 et 29 à 31 vérifient des erreurs attendues.
Pour les captures, garder visibles la méthode HTTP, l’adresse, le corps envoyé, le statut et la réponse JSON.

## Structure du cours (diapositives 36 à 41)

- model contient User, Model, Evaluation et l’adresse Location intégrée à User.
- dao contient les trois interfaces JpaRepository. Les tags sont des chaînes associées aux modèles.
- controller contient les trois contrôleurs qui appellent directement les DAO avec @Autowired.
  Les petits records de requête et de réponse restent dans le contrôleur concerné.
  ListResponse regroupe la pagination. ApiException et ApiExceptionHandler centralisent les erreurs.

Les listes commencent à page=0, avec limit=20 par défaut. Les données les plus récentes apparaissent en premier.
Les tags sont distincts et triés par ordre alphabétique. Un PATCH conserve les champs omis ou transmis à null.
L’API refuse les clés inconnues, notamment email dans un PATCH utilisateur et owner dans un PATCH modèle.

## Justification des suppressions

Une évaluation a besoin de son auteur et de son modèle. Avant de supprimer un utilisateur, on retire donc
ses évaluations, puis les évaluations de ses modèles, puis ses modèles. Les autres modèles sont conservés.
La suppression directe d’un modèle retire aussi ses évaluations. @Transactional permet d’annuler l’ensemble
des modifications si une étape échoue.
