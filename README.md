# etl-off

Backend Java optimisé pour ingérer, nettoyer, stocker et exposer les données **Open Food Facts** (produits alimentaires fabriqués en France) via une API REST.

Inspiré du modèle [Yuka](https://yuka.io/), ce projet traite le fichier CSV historique d’Open Food Facts et le rend consultable via des endpoints REST.

## Fichier de données source

Le jeu de données à charger est fourni dans le projet :

```
src/main/resources/open-food-facts.csv
```

| Propriété | Valeur |
|-----------|--------|
| Emplacement | `src/main/resources/open-food-facts.csv` (classpath Spring) |
| Contenu | Produits alimentaires fabriqués en France (extrait Open Food Facts) |
| Volume | **13 432** lignes de produits (+ 1 ligne d’en-tête) |
| Colonnes | **30** champs par produit |
| Séparateur | Pipe `\|` |

Ce fichier est chargé **automatiquement au démarrage** de l’application via `ClassPathResource` dans `Main.java` :

```java
new ClassPathResource("open-food-facts.csv").getFile()
```

> Le fichier doit rester présent dans `src/main/resources/` pour que l’ETL fonctionne. Il est versionné dans le dépôt Git.

## Prérequis

| Outil | Version |
|-------|---------|
| Java | 21+ |
| Maven | 3.9+ |
| Docker & Docker Compose | pour PostgreSQL |

## Démarrage rapide

### 1. Lancer PostgreSQL

```bash
docker compose up -d
```

Base créée : `etloff` — utilisateur `postgres` / mot de passe `root` — port `5432`.

### 2. Lancer l'application

```bash
mvn spring-boot:run
```

Au démarrage, l’application :

1. démarre l’API sur le port **8080** ;
2. affiche l’URL Swagger dans les logs ;
3. exécute automatiquement l’**ETL** de [`src/main/resources/open-food-facts.csv`](src/main/resources/open-food-facts.csv).

### 3. Consulter la documentation API

| Ressource | URL |
|-----------|-----|
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Health check | http://localhost:8080/actuator/health |
| Métriques Prometheus | http://localhost:8080/actuator/prometheus |

## Conception

Le dossier [`conception/`](conception/) à la racine du projet contient les livrables de l’objectif n°1 du TP :

| Fichier | Description |
|---------|-------------|
| `conception.png` | Diagramme de classes métier |
| `MLD.txt` | Modèle logique de données (PostgreSQL) |

### Modèle métier

- **Produit** : entité centrale (nom, Nutri-Score, énergie, graisse…)
- **Catégorie** / **Marque** : relations N-1 avec `Produit`
- **Ingrédient** / **Allergène** / **Additif** : relations N-N avec `Produit`
- Unicité du `nom` pour chaque entité de référence

## Architecture du code

```
src/main/java/org/sdv/etl/
├── domain/          # Entités JPA
├── dao/             # Couche DAO (interface + impl par entité métier)
├── repository/      # Spring Data JPA
├── service/         # Contrats métier + implémentations
├── controller/      # API REST (annotations OpenAPI)
├── dto/             # Objets de réponse API
├── etl/             # Pipeline ETL (parse, nettoyage, chargement)
└── config/          # Cache Caffeine, Virtual Threads, Swagger, Actuator
```

## Pipeline ETL (3 phases)

L’ingestion est orchestrée par `EtlManager` en trois phases distinctes, avec métriques de temps affichées dans les logs :

| Phase | Description | Technologie |
|-------|-------------|-------------|
| **1 — Parse / nettoyage** | Lecture CSV, découpage `\|`, normalisation des données | Virtual Threads (Project Loom) |
| **2 — Références** | Insertion batch des catégories, marques, ingrédients, allergènes, additifs | `saveAll` + cache mémoire |
| **3 — Produits** | Assemblage et insertion par lots de 1 000 produits | Thread dédié + JDBC batch |

### Règles de nettoyage (`DataCleaner`)

Conformément au TP, les listes (ingrédients, allergènes, additifs) sont traitées ainsi :

- suppression des caractères parasites (`*`, `_`)
- suppression des pourcentages (`50 %`)
- suppression du contenu entre parenthèses
- séparation par virgule, point-virgule ou tiret (sauf libellés additifs `E500 - …`)
- rejet des éléments > 255 caractères (limite `VARCHAR` du MLD)

**Exemples :**

| Avant | Après |
|-------|-------|
| `Sucre*, farine, _Maïs_` | `Sucre`, `farine`, `Maïs` |
| `Sucre 15%, farine 50%` | `Sucre`, `farine` |
| `Pâte (Farine 50%, Sucre 20%)` | `Pâte` |

### Format du fichier `open-food-facts.csv`

Fichier : [`src/main/resources/open-food-facts.csv`](src/main/resources/open-food-facts.csv)

- Séparateur : `|`
- 13 432 lignes de produits (+ en-tête)
- Colonnes clés : catégorie (0), marque (1), nom (2), score (3), ingrédients (4), énergie (5), graisse (6), allergènes (28), additifs (29)

## Optimisations de performance

| Technique | Implémentation |
|-----------|----------------|
| Virtual Threads | Parsing parallèle des lignes CSV (Java 21 / Loom) |
| Cache API | Spring Cache + Caffeine (`products`, `stats`) |
| JDBC batch | `hibernate.jdbc.batch_size=1000`, `reWriteBatchedInserts=true` |
| Insertion produits | File d’attente + écriture par lots de 1 000 |
| PostgreSQL | `synchronous_commit=off` via `docker-compose.yml` |

**Record TP à battre :** 3 min 45 s — ce projet traite les 13 432 produits en **~12 secondes** (parse + références + chargement).

## API REST

Les endpoints suivent l’énoncé du TP. Les produits sont triés par **énergie pour 100 g décroissante**.

### Produits

```http
GET /products/top-by-brand?brand={marque}&limit={N}
GET /products/top-by-category?category={categorie}&limit={N}
GET /products/top-by-brand-category?brand={marque}&category={categorie}&limit={N}
```

### Statistiques

```http
GET /ingredients/top?limit={N}
GET /allergens/top?limit={N}
GET /additives/top?limit={N}
```

### Exemples

```bash
curl "http://localhost:8080/products/top-by-brand?brand=Danone&limit=5"
curl "http://localhost:8080/ingredients/top?limit=10"
```

## Stack technique

- **Spring Boot** 3.4 — Web, Data JPA, Cache, Actuator
- **PostgreSQL** 16
- **Java** 21 (Virtual Threads)
- **Caffeine** — cache en mémoire
- **Springdoc OpenAPI** 2.7 — documentation Swagger
- **Micrometer + Prometheus** — observabilité
- **Lombok** — réduction du boilerplate

## Configuration

Fichier principal : `src/main/resources/application.properties`

| Paramètre | Valeur |
|-----------|--------|
| Base de données | `jdbc:postgresql://localhost:5432/etloff` |
| DDL | `create-drop` (recréation du schéma à chaque démarrage) |
| Pool Hikari | 50 connexions max |
| Batch Hibernate | 1 000 insertions |

## Tests manuels

1. Vérifier que le fichier [`src/main/resources/open-food-facts.csv`](src/main/resources/open-food-facts.csv) est bien présent.
2. Vérifier que Docker PostgreSQL est démarré.
3. Lancer `mvn spring-boot:run` et contrôler les logs des 3 phases ETL.
4. Ouvrir Swagger UI et tester les endpoints.
5. Vérifier les métriques : `http://localhost:8080/actuator/prometheus`.
