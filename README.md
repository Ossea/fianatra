# Fianatra

Application éducative de bureau (Java Swing, hors ligne) pour réviser le BEPC (3ème) : cours par matière, quiz chronométrés, correction à la fin, score et historique de progression.

## Fonctionnalités
- Profils étudiants, sauvegardés localement (SQLite)
- 6 matières, cours et fiches de révision
- Quiz à choix multiples, chronomètre de 25 secondes par question, validation définitive
- Correction avec explications à la fin du quiz, score automatique
- Historique des résultats et progression par matière

## Lancer l'application (Windows, Java 21)
1. Télécharger la dernière version dans l'onglet **Releases**, extraire le ZIP.
2. Double-cliquer sur `lancer_fianatra.bat`.

Détails pas à pas : voir `GUIDE_TESTEUR.md`.

## Lancer depuis le code source
```
compiler_et_lancer.bat
```
Prérequis : JDK 21 et les deux .jar du dossier `lib` (voir `lib/LISEZMOI.txt`).

## Organisation du code (`src`)
| Package | Rôle |
|---|---|
| `app` | Lancement du programme, données de départ, tests |
| `model` | Classes métier (étudiant, matière, cours, question, quiz, résultat) |
| `data` | Accès à la base SQLite |
| `service` | Règles de fonctionnement (quiz, chronomètre, résultats) |
| `ui` | Fenêtres Swing et thème |
