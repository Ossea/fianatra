FIANATRA - Application éducative de bureau en Java (projet universitaire)
Avancement : Jour 13 (version finale : JAR exécutable, scripts de lancement)

PRÉREQUIS (Windows 11)
  - JDK 21 (Temurin) : vérifier avec  java -version  et  javac -version
  - Visual Studio Code (ou Eclipse 2023-12 ou plus)
  - Pour la SAUVEGARDE : deux fichiers .jar dans le dossier lib (voir lib/LISEZMOI.txt)

LANCER L'APPLICATION
  - Placer d'abord les deux .jar dans lib (une seule fois, voir lib/LISEZMOI.txt).
  - Double-cliquer sur lancer_fianatra.bat (il lance Fianatra.jar).
  - Garder ensemble Fianatra.jar et le dossier lib.
  - Après une modification du code : double-cliquer sur creer_jar.bat.
  - compiler_et_lancer.bat compile le code source puis lance l'application.

OUVRIR DANS VISUAL STUDIO CODE
  1. Extraire le ZIP (ex. C:\Projets\Fianatra)
  2. File > Open Folder > dossier Fianatra (extension "Extension Pack for Java" installée)
  3. Ouvrir src/app/Main.java puis cliquer sur Run
  Les .jar du dossier lib sont pris en compte automatiquement.

OUVRIR DANS ECLIPSE (facultatif)
  1. File > Import > General > Existing Projects into Workspace
  2. Select root directory : le dossier Fianatra extrait > Finish
  3. Clic droit sur le projet > Build Path > Configure Build Path > Libraries
     > Classpath > Add JARs... > les deux fichiers de lib > Apply and Close
  4. Clic droit sur src/app/Main.java > Run As > Java Application

UTILISER L'APPLICATION
  - Le lancement ouvre la fenêtre de Fianatra : on entre son nom (ou on choisit son profil),
    on choisit une matière, on lit un cours ou une fiche, puis on fait le quiz de la leçon.
  - Après la lecture d'un cours, le quiz est obligatoire. Chaque question est chronométrée ;
    on choisit une proposition (on peut encore changer), puis on valide : la réponse est définitive.
    Si le temps est écoulé, la question est comptée "non répondue".
  - Les corrections de toutes les questions s'affichent à la fin du quiz, avec le score.
  - Le bouton "Mon historique et ma progression" montre les quiz faits et la moyenne par matière.
  - Mode texte (outil de test) : lancer  java -cp "bin;lib\*" app.Main console

TESTER L'APPLICATION
  - Double-cliquer sur lancer_tests.bat : il compile puis lance trois programmes de test :
      TestComplet        125 vérifications (modèle, services, quiz, résultats, cohérence des données)
      TestInterface      pilote l'interface comme un étudiant, sans ouvrir de fenêtre
      TestBaseDeDonnees  sauvegarde SQLite (ignoré si les .jar du dossier lib sont absents)
    Il se termine par : RESULTAT : TOUS LES TESTS SONT REUSSIS.
  - Dans Eclipse : clic droit sur src/app/TestComplet.java > Run As > Java Application.
  - docs/Banque_de_questions.txt liste toutes les questions des quiz avec leur bonne réponse
    (document de relecture, généré à partir de src/app/QuestionsDeDepart.java).

SAUVEGARDE DES DONNÉES (hors ligne)
  - Les données sont enregistrées dans le fichier  donnees/fianatra.db  (créé au premier
    lancement, dans le dossier du projet). Aucun accès à Internet n'est nécessaire.
  - Sont conservés : les profils, l'historique des quiz, les matières et cours ajoutés.
  - Les leçons et questions fournies sont dans le code (src/app/DonneesDeDepart.java et
    src/app/QuestionsDeDepart.java) : elles ne sont pas copiées dans la base.
  - Sans le pilote SQLite (.jar absents), l'application démarre quand même, avec un
    avertissement, mais RIEN n'est sauvegardé.
  - Pour repartir de zéro : fermer l'application et supprimer le dossier donnees.

STRUCTURE
  src/app      lancement (Main), menu texte de test, données fournies, programmes de test
  src/model    données et règles (étudiants, cours, questions, quiz, résultats...)
  src/service  logique du programme (quiz, chronomètre, score, moyennes)
  src/data     stockage local SQLite (base de données et classes Dao)
  src/ui       interface graphique Swing : fenêtre, écrans, thème et composants
  lib          bibliothèques .jar (pilote SQLite)
  docs         documents (banque de questions à relire)
  donnees      base de données (créée automatiquement au lancement)
