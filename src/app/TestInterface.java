package app;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;

import javax.swing.SwingUtilities;

import model.Cours;
import model.Etudiant;
import model.Matiere;
import model.Question;
import model.Resultat;
import service.ContenuService;
import service.MatiereService;
import service.QuestionService;
import service.QuizService;
import service.ResultatService;
import service.UtilisateurService;
import ui.ContexteApplication;
import ui.EcranAccueil;
import ui.EcranHistorique;
import ui.EcranLecons;
import ui.EcranLecture;
import ui.EcranProfil;
import ui.EcranQuiz;
import ui.EcranResultat;
import ui.PanneauPrincipal;
import ui.Theme;

/**
 * Programme de test du Jour 11 : il pilote l'interface graphique comme le ferait un étudiant,
 * sans ouvrir de fenêtre : profil, navigation, quiz (avec une question dont le temps est écoulé),
 * résultat et historique. Il dure environ 6 secondes.
 * On peut supprimer ce fichier plus tard. Lancez-le avec Run As > Java Application.
 */
public class TestInterface {

    private static PanneauPrincipal panneau;
    private static int echecs = 0;
    private static int erreursSwing = 0;   // erreurs imprévues survenues dans le fil de Swing

    public static void main(String[] args) throws Exception {
        UtilisateurService utilisateurs = new UtilisateurService();
        MatiereService matieres = new MatiereService();
        ContenuService contenus = new ContenuService();
        QuestionService questions = new QuestionService();
        ResultatService resultats = new ResultatService();
        new DonneesDeDepart().charger(matieres, contenus);
        new QuestionsDeDepart().charger(questions, matieres, contenus);
        ContexteApplication contexte = new ContexteApplication(utilisateurs, matieres, contenus,
                questions, new QuizService(questions), resultats);

        // Toute erreur imprévue dans le fil de Swing (par exemple un chronomètre oublié) sera comptée
        Thread.setDefaultUncaughtExceptionHandler((fil, erreur) -> {
            erreursSwing++;
            erreur.printStackTrace();
        });

        // Swing doit être utilisé dans son propre "fil" : on lui confie chaque action
        sur(() -> {
            Theme.appliquerStyleGlobal();
            panneau = new PanneauPrincipal(contexte);
        });

        // ----- Profil -----
        verifier("on démarre sur l'écran de profil", panneau.getEcranCourant() instanceof EcranProfil);
        EcranProfil profil = (EcranProfil) panneau.getEcranCourant();
        sur(() -> {
            profil.saisirNom("   ");
            profil.valider();
        });
        verifier("un nom vide est refusé avec un message", !profil.getMessage().trim().isEmpty()
                && contexte.getEtudiantActif() == null);
        sur(() -> {
            profil.saisirNom("A".repeat(60));
            profil.valider();
        });
        verifier("un nom trop long est refusé avec un message", profil.getMessage().contains("40")
                && contexte.getEtudiantActif() == null);
        sur(() -> {
            profil.saisirNom("Rado");
            profil.valider();
        });
        verifier("le profil est créé et on arrive sur l'accueil",
                utilisateurs.trouverParNom("Rado") != null && panneau.getEcranCourant() instanceof EcranAccueil);
        Etudiant rado = contexte.getEtudiantActif();
        verifier("le profil actif est Rado", rado != null && rado.getNom().equals("Rado"));

        // ----- Navigation -----
        Matiere maths = matieres.trouverParNom("Mathématiques");
        Cours thales = contenus.trouverCours(maths, "Le théorème de Thalès et sa réciproque");
        sur(() -> panneau.afficherLecons(maths));
        verifier("écran des leçons de Mathématiques", panneau.getEcranCourant() instanceof EcranLecons);
        sur(() -> panneau.afficherLecture(thales));
        verifier("écran de lecture du cours", panneau.getEcranCourant() instanceof EcranLecture);

        // ----- Quiz de 4 questions, 2 secondes chacune (durée imposée pour le test) -----
        sur(() -> panneau.lancerQuiz(thales, 2));
        verifier("le quiz démarre", panneau.getEcranCourant() instanceof EcranQuiz);
        EcranQuiz quiz = (EcranQuiz) panneau.getEcranCourant();
        verifier("on est à la question 1 sur 4", quiz.getTexteNumero().equals("Question 1 / 4"));
        verifier("le bouton Valider est inactif tant que rien n'est choisi", !quiz.isBoutonValiderActif());

        sur(() -> quiz.selectionner(0));
        verifier("choisir une proposition active le bouton Valider", quiz.isBoutonValiderActif());

        // Question 1 : bonne réponse. Question 2 : mauvaise réponse. Question 3 : bonne réponse.
        for (int n = 0; n < 3; n++) {
            final int numero = n;
            sur(() -> {
                Question q = quiz.getQuiz().getQuestion(numero);
                int bonne = q.getIndexBonneReponse();
                int mauvaise = (bonne + 1) % q.getNombrePropositions();
                quiz.selectionner(numero == 1 ? bonne : mauvaise);   // un premier choix...
                quiz.selectionner(numero == 1 ? mauvaise : bonne);   // ...puis on change d'avis
                quiz.valider();
            });
        }
        verifier("après 3 validations, on est à la question 4", quiz.getTexteNumero().equals("Question 4 / 4"));

        // Question 4 : on choisit une proposition mais on ne valide pas : le temps s'écoule
        sur(() -> quiz.selectionner(0));
        Thread.sleep(2600);
        verifier("temps écoulé : le message s'affiche", quiz.getTexteMessage().contains("Temps écoulé"));
        verifier("temps écoulé : le bouton Valider est inactif", !quiz.isBoutonValiderActif());
        sur(() -> quiz.valider());   // trop tard : sans effet
        Thread.sleep(2200);          // la pause d'affichage se termine, le résultat apparaît

        verifier("le quiz terminé mène à l'écran de résultat", panneau.getEcranCourant() instanceof EcranResultat);
        ArrayList<Resultat> liste = resultats.getResultatsParEtudiant(rado);
        verifier("un résultat est enregistré", liste.size() == 1);
        if (liste.size() == 1) {
            Resultat r = liste.get(0);
            verifier("score : 2 bonnes réponses sur 4", r.getScore() == 2 && r.getNombreQuestions() == 4);
            verifier("1 mauvaise réponse", r.getNombreMauvaises() == 1);
            verifier("1 question sans réponse (temps écoulé)", r.getNombreNonRepondues() == 1);
        }

        // ----- Refaire le quiz, puis l'abandonner : l'ancien chronomètre doit s'arrêter -----
        sur(() -> panneau.lancerQuiz(thales, 1));
        verifier("« Refaire le quiz » relance un quiz à la question 1",
                panneau.getEcranCourant() instanceof EcranQuiz
                        && ((EcranQuiz) panneau.getEcranCourant()).getTexteNumero().equals("Question 1 / 4"));
        sur(() -> panneau.afficherAccueil());   // on quitte le quiz en cours
        Thread.sleep(1800);                      // un chronomètre oublié aurait agi pendant ce temps
        verifier("après avoir quitté un quiz, l'accueil reste affiché", panneau.getEcranCourant() instanceof EcranAccueil);
        verifier("aucun résultat n'est enregistré pour un quiz abandonné",
                resultats.getResultatsParEtudiant(rado).size() == 1);

        // ----- Historique, puis changement de profil -----
        sur(() -> panneau.afficherHistorique());
        verifier("écran de l'historique", panneau.getEcranCourant() instanceof EcranHistorique);
        sur(() -> panneau.afficherProfil());
        verifier("changer de profil : retour à l'écran de profil, personne n'est connecté",
                panneau.getEcranCourant() instanceof EcranProfil && contexte.getEtudiantActif() == null);

        verifier("aucune erreur imprévue dans le fil de Swing", erreursSwing == 0);

        System.out.println();
        if (echecs == 0) {
            System.out.println("=== TOUS LES TESTS DE L'INTERFACE SONT RÉUSSIS ===");
        } else {
            System.out.println("=== " + echecs + " TEST(S) EN ÉCHEC ===");
        }
        System.exit(echecs == 0 ? 0 : 1);   // arrête aussi les chronomètres de Swing
    }

    // Exécute une action dans le fil de Swing et attend qu'elle soit terminée
    private static void sur(Runnable action) throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(action);
    }

    private static void verifier(String libelle, boolean condition) {
        if (condition) {
            System.out.println("OK     : " + libelle);
        } else {
            System.out.println("ÉCHEC  : " + libelle);
            echecs++;
        }
    }
}
