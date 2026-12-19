# Architecture Technique — TeamPilot AI

## 1. Vue d'ensemble

TeamPilot AI suit une architecture en couches séparant la présentation, l'API métier, la persistance, le service IA et l'observabilité :

```
Navigateur -> Frontend (Angular / Nginx) -> Backend (Spring Boot REST API) -> MySQL 8
                                                    |
                                                    +--> AiProvider (Mock / LLM externe)
                                                    +--> Actuator / Micrometer -> Prometheus -> Grafana
                                                    +--> Logs JSON -> Promtail -> Loki -> Grafana
```

## 2. Modèle de données

- **User** : `id`, `name`, `email`, `passwordHash` (BCrypt), `role` (`ADMIN`, `PROJECT_MANAGER`, `MEMBER`), `active`
- **Project** : `id`, `name`, `description`, `startDate`, `dueDate`, `status` (`ACTIVE`, `COMPLETED`, `ARCHIVED`), `manager`
- **ProjectMember** : `id`, `project`, `user`
- **Task** : `id`, `title`, `description`, `project`, `assignee`, `priority` (`HIGH`, `MEDIUM`, `LOW`), `dueDate`, `status` (`TODO`, `IN_PROGRESS`, `DONE`)
- **DailyReport** : `id`, `project`, `author`, `reportDate`, `accomplished`, `planned`
- **Blocker** : `id`, `report`, `description`, `linkedTask`, `status` (`OPEN`, `RESOLVED`)
- **AiSummary** : `id`, `project`, `generatedAt`, `content`, `type` (`SUMMARY`, `BLOCKERS`, `RECOMMENDATIONS`)

## 3. Sécurité

- Authentification stateless par JWT (durée configurable).
- Contrôle d'accès par rôle et vérification de l'appartenance au projet côté serveur.
- Mots de passe hachés avec BCrypt.
- Aucun secret stocké dans le dépôt Git.
- Dégradation gracieuse de l'assistant IA : aucune modification automatique sans validation humaine.

## 4. Choix techniques

- **Loki + Promtail** plutôt qu'ELK pour limiter l'empreinte mémoire en staging.
- **Jest** pour les tests unitaires Angular sans navigateur en CI.
- **`AiProvider` + `MockAiProvider`** pour garantir des tests déterministes et sans coût en CI.
