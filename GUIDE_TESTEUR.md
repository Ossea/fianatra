# Guide du testeur : Fianatra

## 1. Installation (2 minutes)
1. Vérifier Java : ouvrir l'invite de commandes et taper `java -version`. La version doit être **21**.
2. Télécharger `Fianatra_v1.0.zip` dans l'onglet **Releases** du dépôt, puis l'extraire.
3. Le dossier doit contenir `Fianatra.jar`, `lancer_fianatra.bat` et le dossier `lib` (avec 2 fichiers .jar).
4. Double-cliquer sur `lancer_fianatra.bat`. Une fenêtre noire s'ouvre (la laisser ouverte), puis l'application.
   Si Windows affiche un avertissement : « Informations complémentaires » puis « Exécuter quand même ».

## 2. Parcours de test (5 minutes)
1. Écran d'accueil : saisir un nom et cliquer sur **Continuer**.
2. Choisir une matière, ouvrir une leçon et lire le cours.
3. Lancer le quiz de la leçon : choisir une réponse puis **valider**. La réponse est alors verrouillée.
4. Sur une question, laisser le temps s'écouler : elle est comptée comme non répondue.
5. À la fin du quiz : consulter le score et la correction avec explications.
6. Cliquer sur **Mon historique et ma progression** : le quiz y figure, avec la moyenne par matière.
7. Fermer l'application, la relancer et choisir le même profil : l'historique est conservé (hors ligne, sans Internet).

## 3. Tests automatiques (facultatif)
Dans le code source : `lancer_tests.bat` doit se terminer par « TOUS LES TESTS SONT REUSSIS ».

## 4. En cas de problème
- Bandeau jaune « sauvegarde désactivée » : les deux .jar de `lib` sont absents ou mal placés.
- Rien ne s'ouvre : Java 21 n'est pas installé ou pas dans le PATH.
