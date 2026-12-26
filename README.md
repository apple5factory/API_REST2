# Registre de modèles ML

API REST et pipeline CI/CD. Master Data et IA, INPT, 2026-2027.
Binôme : Manar Felloussi et Nouhaila Mezzi.

## Contenu

- [`devoir1/`](devoir1/README.md) : l'API (Java 21, Spring Boot, H2), sa collection Postman, le `Dockerfile` et Docker Compose.
- [`.github/workflows/cicd.yaml`](.github/workflows/cicd.yaml) : le pipeline (Devoir 2).

## Pipeline

À chaque push sur `master` :

1. `build` : compilation avec Maven ;
2. `package` : publication de l'image sur GitHub Container Registry, avec le SHA du commit comme tag ;
3. `deploy` : lancement avec Docker Compose sur un runner GitHub (temporaire) et appel de l'API.

Secret à définir : `DB_PASSWORD`.
