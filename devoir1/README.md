# Registre de modèles de machine learning

Cette API permet de publier un modèle de machine learning, de le retrouver par propriétaire ou par tag et de consulter ses évaluations. Chaque évaluation associe un score à une métrique et à un auteur. Elle peut aussi préciser le jeu de données utilisé.

Le projet utilise Java 21, Spring Boot, Spring Data JPA et H2.

## Lancer le projet dans IntelliJ IDEA

1. Cloner le dépôt avec `git clone https://github.com/apple5factory/API_REST2.git` ou télécharger et extraire son archive ZIP.
2. Dans IntelliJ IDEA, choisir **File → Open** et ouvrir [devoir1/pom.xml](pom.xml) comme projet Maven.
3. Sélectionner le **JDK 21**, puis attendre la fin de l’import Maven.
4. Lancer la méthode `main` de [Devoir1Application.java](src/main/java/com/demo/devoir1/Devoir1Application.java).
5. Ouvrir [http://localhost:8080/api/users](http://localhost:8080/api/users). Au premier démarrage, la liste contient Imane Idrissi, ajoutée par [data.sql](src/main/resources/data.sql).

H2 stocke les données en mémoire. À chaque redémarrage, les utilisateurs, modèles et évaluations créés pendant les tests sont effacés. Aucune installation de base de données n’est nécessaire.

## Tester avec Postman

Importer [Devoir1.postman_collection.json](Devoir1.postman_collection.json) dans Postman et lancer les requêtes **01 à 31 dans l’ordre**. La collection enregistre les identifiants créés pour les réutiliser dans les requêtes suivantes. Après un redémarrage de l’API, reprendre à la requête 01.

Les requêtes **16 à 20, 26, 27 et 29 à 31** testent volontairement des cas d’erreur. Pour ces requêtes, comparer le statut HTTP et le champ `error` au résultat attendu.

## Exemple — Enregistrer un score F1 de 0,85

Les trois requêtes suivantes peuvent aussi être exécutées manuellement dans Postman. Pour chacune, choisir **Body → raw → JSON**. Une création réussie renvoie `201 Created` et l’objet créé.

### 1. Créer un utilisateur

`POST http://localhost:8080/api/users`

```json
{
  "firstName": "Ahmed",
  "lastName": "Amrani",
  "email": "ahmed@example.org"
}
```

Copier le champ `id` de la réponse. Il servira de valeur pour `owner` et `author` dans cet exemple.

### 2. Publier un modèle

`POST http://localhost:8080/api/models`

Remplacer `ID_UTILISATEUR` par l’identifiant obtenu à l’étape 1.

```json
{
  "name": "Détection de fraude",
  "description": "Classe les transactions bancaires selon le risque de fraude.",
  "framework": "sklearn",
  "version": "1.0.0",
  "tags": ["finance", "fraude"],
  "owner": "ID_UTILISATEUR"
}
```

Copier le champ `id` à la racine de la réponse. Le champ `owner.id` désigne le propriétaire du modèle.

### 3. Ajouter une évaluation

`POST http://localhost:8080/api/evaluations`

Remplacer `ID_UTILISATEUR` et `ID_MODELE` par les deux identifiants obtenus.

```json
{
  "metric": "f1",
  "value": 0.85,
  "datasetName": "Transactions de test",
  "author": "ID_UTILISATEUR",
  "model": "ID_MODELE"
}
```

Pour vérifier l’enregistrement, envoyer `GET http://localhost:8080/api/models/ID_MODELE/evaluations` avec le même identifiant de modèle. Le tableau `data` doit contenir la métrique `f1` et la valeur `0.85`.

## Référence des 18 opérations

Toutes les routes ci-dessous commencent par `http://localhost:8080/api`.

| Ressource | Méthodes | Chemin |
| --- | --- | --- |
| Utilisateurs | GET, POST | `/users` |
| Utilisateur par identifiant | GET, PATCH, DELETE | `/users/{id}` |
| Modèles | GET, POST | `/models` |
| Modèle par identifiant | GET, PATCH, DELETE | `/models/{id}` |
| Modèles d’un utilisateur | GET | `/users/{id}/models` |
| Modèles associés à un tag | GET | `/tags/{tag}/models` |
| Évaluations | GET, POST | `/evaluations` |
| Suppression d’une évaluation | DELETE | `/evaluations/{id}` |
| Évaluations d’un modèle | GET | `/models/{id}/evaluations` |
| Évaluations rédigées par un utilisateur | GET | `/users/{id}/evaluations` |
| Tags | GET | `/tags` |

Les listes renvoient `data`, `total`, `page` et `limit`. La première page est numérotée 0 et contient par défaut jusqu’à 20 éléments. Par exemple, `GET /models?page=0&limit=5` renvoie les cinq modèles les plus récents. Les tags sont distincts et classés par ordre alphabétique.

## Règles de gestion

- **Modification partielle** — Avec `PATCH`, les champs absents ou transmis à `null` conservent leur valeur. L’adresse e-mail d’un utilisateur et le propriétaire d’un modèle ne peuvent pas être modifiés.
- **Évaluations** — Les scores `accuracy`, `f1` et `auc` doivent être compris entre 0 et 1 inclus. Les valeurs `rmse` et `mae` doivent être positives ou nulles.
- **Suppression d’un modèle** — Ses évaluations sont supprimées avec lui pour éviter de conserver des résultats sans modèle associé.
- **Suppression d’un utilisateur** — L’API supprime ses évaluations, ses modèles et toutes les évaluations de ces modèles, y compris celles écrites par d’autres utilisateurs. Les modèles des autres propriétaires sont conservés. La suppression s’effectue dans une seule transaction.

## Erreurs HTTP

| Statut | Code | Signification |
| --- | --- | --- |
| 400 | `PARAMS_NOT_VALID` | Identifiant mal formé ou pagination invalide |
| 400 | `BODY_NOT_VALID` | Champ inconnu, champ obligatoire manquant ou valeur interdite |
| 404 | `RESOURCE_NOT_FOUND` | Identifiant valide sans ressource correspondante |
| 404 | `PATH_NOT_FOUND` | Chemin inconnu |
| 405 | `METHOD_NOT_ALLOWED` | Méthode HTTP non prévue pour cette route |
| 500 | `SERVER_ERROR` | Erreur interne du serveur |
