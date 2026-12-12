package app;

import java.util.ArrayList;
import java.util.Scanner;

import data.ErreurBaseDeDonnees;
import model.Contenu;
import model.Cours;
import model.Etudiant;
import model.Matiere;
import model.Question;
import model.Quiz;
import model.Resultat;
import service.ContenuService;
import service.DeroulementQuiz;
import service.MatiereService;
import service.QuestionService;
import service.QuizService;
import service.ResultatService;
import service.UtilisateurService;

/**
 * Menu en console pour tester les services (étudiants, matières, cours).
 * C'est un outil de test : il sera remplacé par l'interface graphique (Swing).
 * Il ne contient aucune règle métier : il appelle les services.
 */
public class MenuConsole {

    private UtilisateurService utilisateurs;
    private MatiereService matieres;
    private ContenuService contenus;
    private QuestionService questions;
    private QuizService quizService;
    private ResultatService resultatService;
    private Scanner scanner = new Scanner(System.in);
    private Etudiant etudiantActif = null;   // l'étudiant "connecté", s'il y en a un

    public MenuConsole(UtilisateurService utilisateurs, MatiereService matieres,
                       ContenuService contenus, QuestionService questions,
                       QuizService quizService, ResultatService resultatService) {
        this.utilisateurs = utilisateurs;
        this.matieres = matieres;
        this.contenus = contenus;
        this.questions = questions;
        this.quizService = quizService;
        this.resultatService = resultatService;
    }

    // Boucle principale : on réaffiche le menu tant que l'utilisateur ne quitte pas
    public void lancer() {
        boolean continuer = true;
        while (continuer) {
            afficherMenu();
            int choix = lireEntier("Votre choix : ");
            try {
                if (choix == 1) {
                    creerProfil();
                } else if (choix == 2) {
                    listerEtudiants();
                } else if (choix == 3) {
                    choisirProfil();
                } else if (choix == 4) {
                    listerMatieres();
                } else if (choix == 5) {
                    ajouterMatiere();
                } else if (choix == 6) {
                    consulterContenus();
                } else if (choix == 7) {
                    ajouterCours();
                } else if (choix == 8) {
                    new Demonstrations().lancer();
                } else if (choix == 9) {
                    faireQuiz();
                } else if (choix == 10) {
                    voirResultats();
                } else if (choix == 0) {
                    continuer = false;
                    System.out.println("Au revoir !");
                } else {
                    System.out.println("Choix invalide : tapez un des numéros du menu.");
                }
            } catch (ErreurBaseDeDonnees e) {
                // Problème de sauvegarde : on le dit et on revient au menu
                System.out.println("ERREUR DE LA BASE DE DONNÉES : " + e.getMessage());
            }
        }
        scanner.close();
    }

    private void afficherMenu() {
        System.out.println();
        System.out.println("===== FIANATRA - Menu (version de test) =====");
        if (etudiantActif == null) {
            System.out.println("Profil actif : aucun");
        } else {
            System.out.println("Profil actif : " + etudiantActif.getNom());
        }
        System.out.println("1. Créer un profil étudiant");
        System.out.println("2. Voir les étudiants inscrits");
        System.out.println("3. Choisir un profil existant");
        System.out.println("4. Voir les matières");
        System.out.println("5. Ajouter une matière");
        System.out.println("6. Consulter les cours et fiches d'une matière");
        System.out.println("7. Ajouter un cours");
        System.out.println("8. Revoir les démonstrations des Jours 1 à 4");
        System.out.println("9. Refaire le quiz d'une leçon");
        System.out.println("10. Voir mon historique et ma progression");
        System.out.println("0. Quitter");
    }

    // ----- Étudiants -----

    private void creerProfil() {
        String nom = lireTexte("Nom de l'étudiant : ");
        try {
            Etudiant cree = utilisateurs.ajouterEtudiant(nom);
            etudiantActif = cree;
            System.out.println("Profil créé et activé : " + cree.resume());
        } catch (IllegalArgumentException e) {
            System.out.println("Impossible : " + e.getMessage());
        }
    }

    private void listerEtudiants() {
        ArrayList<Etudiant> liste = utilisateurs.getEtudiants();
        if (liste.isEmpty()) {
            System.out.println("Aucun étudiant inscrit pour le moment.");
            return;
        }
        System.out.println("Étudiants inscrits (" + liste.size() + ") :");
        for (int i = 0; i < liste.size(); i++) {
            System.out.println((i + 1) + ". " + liste.get(i).resume());
        }
    }

    private void choisirProfil() {
        String nom = lireTexte("Nom de l'étudiant à activer : ");
        Etudiant trouve = utilisateurs.trouverParNom(nom);
        if (trouve == null) {
            System.out.println("Aucun étudiant de ce nom. Créez d'abord un profil (choix 1).");
        } else {
            etudiantActif = trouve;
            System.out.println("Bonjour " + trouve.getNom() + " !");
        }
    }

    // ----- Matières -----

    private void listerMatieres() {
        ArrayList<Matiere> liste = matieres.getMatieres();
        if (liste.isEmpty()) {
            System.out.println("Aucune matière enregistrée.");
            return;
        }
        System.out.println("Matières (" + liste.size() + ") :");
        for (int i = 0; i < liste.size(); i++) {
            System.out.println((i + 1) + ". " + liste.get(i).resume());
        }
    }

    private void ajouterMatiere() {
        String nom = lireTexte("Nom de la matière : ");
        String description = lireTexte("Description (facultative) : ");
        try {
            matieres.ajouter(new Matiere(nom, description));
            System.out.println("Matière ajoutée : " + nom.trim());
        } catch (IllegalArgumentException e) {
            System.out.println("Impossible : " + e.getMessage());
        }
    }

    // Affiche les matières numérotées et renvoie celle choisie (null si annulation ou choix invalide)
    private Matiere choisirMatiere() {
        ArrayList<Matiere> liste = matieres.getMatieres();
        if (liste.isEmpty()) {
            System.out.println("Aucune matière enregistrée.");
            return null;
        }
        for (int i = 0; i < liste.size(); i++) {
            System.out.println((i + 1) + ". " + liste.get(i).getNom());
        }
        int numero = lireEntier("Numéro de la matière (0 pour annuler) : ");
        if (numero == 0) {
            return null;
        }
        if (numero < 1 || numero > liste.size()) {
            System.out.println("Numéro de matière invalide.");
            return null;
        }
        return liste.get(numero - 1);
    }

    // ----- Cours et fiches -----

    // Liste les contenus d'une matière (filtrés par niveau si un profil est actif), puis permet d'en lire un
    private void consulterContenus() {
        Matiere matiere = choisirMatiere();
        if (matiere == null) {
            return;
        }

        ArrayList<Contenu> liste;
        if (etudiantActif == null) {
            liste = contenus.getContenusParMatiere(matiere);
        } else {
            liste = contenus.getContenusParMatiereEtNiveau(matiere, etudiantActif.getNiveau());
        }
        if (liste.isEmpty()) {
            System.out.println("Aucun cours ni fiche pour cette matière"
                    + (etudiantActif == null ? "." : " au niveau " + etudiantActif.getNiveau() + "."));
            return;
        }

        System.out.println("Contenus de " + matiere.getNom() + " :");
        for (int i = 0; i < liste.size(); i++) {
            System.out.println((i + 1) + ". " + liste.get(i).getType() + " : " + liste.get(i).resume());
        }

        boolean continuer = true;
        while (continuer) {
            int numero = lireEntier("Numéro à lire (0 pour revenir au menu) : ");
            if (numero == 0) {
                continuer = false;
            } else if (numero < 1 || numero > liste.size()) {
                System.out.println("Numéro invalide.");
            } else {
                Contenu lu = liste.get(numero - 1);
                System.out.println("----------");
                System.out.println(lu.texteAffichable());
                System.out.println("----------");
                if (lu instanceof Cours) {
                    imposerQuiz((Cours) lu);   // le quiz vient juste après la leçon, il est obligatoire
                }
            }
        }
    }

    private void ajouterCours() {
        Matiere matiere = choisirMatiere();
        if (matiere == null) {
            return;
        }
        String titre = lireTexte("Titre du cours : ");
        String texte = lireTexte("Texte du cours : ");
        String niveau = lireTexte("Niveau (Entrée = 3ème) : ");
        if (niveau.trim().isEmpty()) {
            niveau = "3ème";
        }
        try {
            contenus.ajouter(new Cours(titre, texte, niveau, matiere));
            System.out.println("Cours ajouté dans " + matiere.getNom() + " : " + titre.trim());
        } catch (IllegalArgumentException e) {
            System.out.println("Impossible : " + e.getMessage());
        }
    }

    // ----- Quiz -----

    // Option 9 : on choisit une matière, puis la leçon dont on veut refaire le quiz
    private void faireQuiz() {
        Matiere matiere = choisirMatiere();
        if (matiere == null) {
            return;
        }
        ArrayList<Cours> lecons = contenus.getCoursParMatiere(matiere);
        if (lecons.isEmpty()) {
            System.out.println("Il n'y a pas encore de leçon dans cette matière.");
            return;
        }
        System.out.println("Leçons de " + matiere.getNom() + " :");
        for (int i = 0; i < lecons.size(); i++) {
            System.out.println((i + 1) + ". " + lecons.get(i).getTitre()
                    + " (" + questions.getNombreQuestionsParLecon(lecons.get(i)) + " questions)");
        }
        int numero = lireEntier("Numéro de la leçon (0 pour annuler) : ");
        if (numero == 0) {
            return;
        }
        if (numero < 1 || numero > lecons.size()) {
            System.out.println("Numéro de leçon invalide.");
            return;
        }
        deroulerQuiz(lecons.get(numero - 1));
    }

    // Juste après la lecture d'un cours, le quiz de cette leçon est OBLIGATOIRE :
    // l'étudiant ne peut pas le refuser, il doit répondre à toutes les questions.
    private void imposerQuiz(Cours lecon) {
        int disponibles = questions.getNombreQuestionsParLecon(lecon);
        if (disponibles == 0) {
            return;   // aucune question pour cette leçon : rien à imposer
        }
        System.out.println();
        System.out.println("Vous avez lu la leçon « " + lecon.getTitre() + " ».");
        System.out.println("Place au quiz de cette leçon : " + disponibles + " question(s).");
        lireTexte("Appuyez sur Entrée pour commencer le quiz... ");
        deroulerQuiz(lecon);
    }

    // Déroulement du quiz d'une leçon : toutes les questions, tirées dans un ordre
    // aléatoire, chacune avec son chronomètre et sa correction immédiate, puis le résultat final
    private void deroulerQuiz(Cours lecon) {
        int disponibles = questions.getNombreQuestionsParLecon(lecon);
        if (disponibles == 0) {
            System.out.println("Il n'y a pas encore de questions pour la leçon « "
                    + lecon.getTitre() + " ».");
            return;
        }
        Etudiant etudiant = profilPourQuiz();
        if (etudiant == null) {
            System.out.println("Un profil est nécessaire pour faire le quiz et enregistrer vos résultats.");
            return;
        }

        Quiz quiz;
        try {
            quiz = quizService.creerQuiz(lecon, disponibles);
        } catch (IllegalArgumentException e) {
            System.out.println("Impossible : " + e.getMessage());
            return;
        }
        DeroulementQuiz deroulement = new DeroulementQuiz(quiz);

        System.out.println();
        System.out.println("=== " + quiz.getTitre() + " (" + quiz.getNombreQuestions() + " question(s)) ===");
        System.out.println("Vous avez " + quiz.getDureeParQuestion() + " secondes par question.");
        System.out.println("Choisissez une proposition, puis tapez V pour VALIDER.");
        System.out.println("Une réponse validée ne peut plus être modifiée.");
        System.out.println("Les corrections seront affichées à la fin du quiz.");

        boolean fini = false;
        while (!fini) {
            jouerQuestion(deroulement);
            if (deroulement.estDerniereQuestion()) {
                fini = true;
            } else {
                deroulement.passerALaSuivante();   // le chronomètre de la question suivante démarre
            }
        }

        // Le quiz est terminé : résultat final, corrections de TOUTES les questions,
        // puis enregistrement (le score est donc affiché même si la sauvegarde échoue)
        Resultat resultat = resultatService.creerResultat(etudiant, quiz);
        afficherResultatFinal(quiz, resultat);
        afficherCorrections(quiz);
        enregistrerResultat(resultat);
    }

    private void enregistrerResultat(Resultat resultat) {
        System.out.println();
        try {
            resultatService.enregistrer(resultat);
            if (resultatService.estSauvegardeActive()) {
                System.out.println("Résultat enregistré pour " + resultat.getEtudiant().getNom()
                        + " (" + resultat.getDateTexte() + ").");
            } else {
                System.out.println("Résultat gardé pour cette session seulement : la sauvegarde est désactivée "
                        + "(pilote SQLite absent).");
            }
        } catch (ErreurBaseDeDonnees e) {
            System.out.println("ATTENTION : le résultat n'a pas pu être enregistré. " + e.getMessage());
        }
    }

    // Le quiz est enregistré au nom d'un étudiant : si aucun profil n'est actif,
    // on demande le nom (profil existant, ou création d'un nouveau profil)
    private Etudiant profilPourQuiz() {
        if (etudiantActif != null) {
            return etudiantActif;
        }
        System.out.println();
        String nom = lireTexte("Pour enregistrer vos résultats, entrez le nom de votre profil : ");
        Etudiant trouve = utilisateurs.trouverParNom(nom);
        if (trouve != null) {
            etudiantActif = trouve;
            System.out.println("Bonjour " + trouve.getNom() + " !");
            return etudiantActif;
        }
        try {
            etudiantActif = utilisateurs.ajouterEtudiant(nom);
            System.out.println("Nouveau profil créé : " + etudiantActif.getNom());
        } catch (IllegalArgumentException e) {
            System.out.println("Impossible : " + e.getMessage());
        }
        return etudiantActif;
    }

    // Résultat final : score et pourcentage (le détail par question est dans les corrections)
    private void afficherResultatFinal(Quiz quiz, Resultat resultat) {
        System.out.println();
        System.out.println("=== RÉSULTAT FINAL : " + quiz.getLecon().getTitre() + " ===");
        System.out.println("Score : " + resultat.getScore() + " / " + resultat.getNombreQuestions()
                + " (" + Math.round(resultat.getPourcentage()) + " %)");
        System.out.println("Bonnes réponses : " + resultat.getScore());
        System.out.println("Mauvaises réponses : " + resultat.getNombreMauvaises());
        System.out.println("Sans réponse : " + resultat.getNombreNonRepondues());
    }

    // Corrections de TOUTES les questions, affichées une fois le quiz terminé
    private void afficherCorrections(Quiz quiz) {
        System.out.println();
        System.out.println("=== CORRECTION DÉTAILLÉE ===");
        for (int i = 0; i < quiz.getNombreQuestions(); i++) {
            Question question = quiz.getQuestion(i);
            ArrayList<String> propositions = question.getPropositions();

            System.out.println();
            System.out.println("Question " + (i + 1) + " / " + quiz.getNombreQuestions());
            System.out.println(question.getEnonce());
            if (quiz.estNonRepondue(i)) {
                System.out.println("-> Vous n'avez pas répondu à cette question.");
            } else if (quiz.estBonneReponse(i)) {
                System.out.println("-> Bonne réponse !");
            } else {
                int validee = quiz.getReponse(i);
                System.out.println("-> Mauvaise réponse. Vous aviez validé : "
                        + (validee + 1) + ". " + propositions.get(validee));
            }
            System.out.println("   La bonne réponse est : " + (question.getIndexBonneReponse() + 1)
                    + ". " + question.getBonneReponse());
            System.out.println("   Explication : " + question.getExplication());
        }
    }

    // Option 10 : l'historique et la progression du profil actif
    private void voirResultats() {
        if (etudiantActif == null) {
            System.out.println("Aucun profil actif : créez-en un (choix 1) ou choisissez-en un (choix 3).");
            return;
        }
        ArrayList<Resultat> liste = resultatService.getResultatsParEtudiant(etudiantActif);
        if (liste.isEmpty()) {
            System.out.println("Aucun résultat pour " + etudiantActif.getNom() + " pour le moment.");
            return;
        }
        System.out.println("Historique de " + etudiantActif.getNom() + " (" + liste.size() + " quiz) :");
        for (int i = 0; i < liste.size(); i++) {
            System.out.println((i + 1) + ". " + liste.get(i).resume());
        }

        // Progression : la moyenne de chaque matière
        ArrayList<Matiere> toutes = matieres.getMatieres();
        double[] moyennes = resultatService.calculerMoyennes(etudiantActif, toutes);
        System.out.println();
        System.out.println("Progression par matière :");
        for (int m = 0; m < toutes.size(); m++) {
            if (moyennes[m] < 0) {
                System.out.println("  " + toutes.get(m).getNom() + " : aucun quiz");
            } else {
                System.out.println("  " + toutes.get(m).getNom() + " : "
                        + resultatService.compterResultats(etudiantActif, toutes.get(m)) + " quiz, moyenne "
                        + Math.round(moyennes[m]) + " %");
            }
        }
    }

    // Pose la question en cours et répète la saisie jusqu'à ce qu'elle soit verrouillée,
    // soit par la validation, soit parce que le temps est écoulé.
    // Dans la console, le temps est contrôlé à chaque saisie : on ne peut pas faire
    // défiler un compte à rebours pendant qu'on tape (ce sera possible avec l'interface graphique).
    private void jouerQuestion(DeroulementQuiz deroulement) {
        Question question = deroulement.getQuestionCourante();
        ArrayList<String> propositions = question.getPropositions();

        System.out.println();
        System.out.println("Question " + (deroulement.getNumeroCourant() + 1) + " / "
                + deroulement.getNombreQuestions());
        System.out.println(question.getEnonce());
        for (int p = 0; p < propositions.size(); p++) {
            System.out.println("  " + (p + 1) + ". " + propositions.get(p));
        }

        while (!deroulement.estQuestionVerrouillee()) {
            String saisie = lireTexte("[" + deroulement.getTempsRestant()
                    + " s] Votre choix (1 à " + propositions.size() + ", V pour valider) : ").trim();

            // On contrôle le temps AVANT de tenir compte de la saisie
            if (deroulement.verifierTemps()) {
                System.out.println("Temps écoulé ! Cette question est considérée comme non répondue.");
                break;
            }

            if (saisie.equalsIgnoreCase("v")) {
                try {
                    deroulement.valider();
                    System.out.println("Réponse validée. Elle ne peut plus être modifiée.");
                } catch (IllegalStateException e) {
                    System.out.println(e.getMessage());
                }
            } else {
                try {
                    int numero = Integer.parseInt(saisie);
                    if (numero < 1 || numero > propositions.size()) {
                        System.out.println("Numéro invalide : tapez un numéro de la liste, ou V pour valider.");
                    } else {
                        deroulement.selectionner(numero - 1);
                        System.out.println("Proposition " + numero + " choisie, pas encore validée. "
                                + "Tapez V pour valider, ou un autre numéro pour changer.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Saisie invalide : tapez un numéro de la liste, ou V pour valider.");
                }
            }
        }
    }

    // ----- Lecture au clavier -----

    private String lireTexte(String invite) {
        System.out.print(invite);
        return scanner.nextLine();
    }

    // Redemande tant que ce qui est tapé n'est pas un nombre entier (boucle do-while)
    private int lireEntier(String invite) {
        int valeur = 0;
        boolean valide = false;
        do {
            String texte = lireTexte(invite).trim();
            try {
                valeur = Integer.parseInt(texte);
                valide = true;
            } catch (NumberFormatException e) {
                System.out.println("Veuillez taper un nombre.");
            }
        } while (!valide);
        return valeur;
    }
}
