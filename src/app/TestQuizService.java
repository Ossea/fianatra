package app;

import java.util.ArrayList;

import model.Cours;
import model.Matiere;
import model.Question;
import model.Quiz;
import service.ContenuService;
import service.MatiereService;
import service.QuestionService;
import service.QuizService;

/**
 * Programme de test du Jour 7 (étapes 3 et 4) : QuestionService et QuizService.
 * Chaque quiz porte sur UNE leçon. On peut supprimer ce fichier plus tard.
 * Lancez-le avec Run As > Java Application.
 */
public class TestQuizService {

    public static void main(String[] args) {
        MatiereService matieres = new MatiereService();
        ContenuService contenus = new ContenuService();
        new DonneesDeDepart().charger(matieres, contenus);
        QuestionService questions = new QuestionService();
        new QuestionsDeDepart().charger(questions, matieres, contenus);
        QuizService quizService = new QuizService(questions);

        System.out.println("Questions dans la banque : " + questions.getNombreQuestions());
        for (Matiere m : matieres.getMatieres()) {
            System.out.println(m.getNom() + " :");
            ArrayList<Cours> lecons = contenus.getCoursParMatiere(m);
            for (int i = 0; i < lecons.size(); i++) {
                System.out.println("  - " + lecons.get(i).getTitre() + " : "
                        + questions.getNombreQuestionsParLecon(lecons.get(i)) + " question(s)");
            }
        }

        // Le quiz d'une seule leçon : Thalès
        Matiere maths = matieres.trouverParNom("Mathématiques");
        Cours thales = contenus.trouverCours(maths, "Le théorème de Thalès et sa réciproque");
        Quiz quiz = quizService.creerQuiz(thales, 3);
        System.out.println();
        System.out.println(quiz.resume());
        for (int i = 0; i < quiz.getNombreQuestions(); i++) {
            System.out.println("  " + (i + 1) + ". " + quiz.getQuestion(i).getEnonce());
        }

        // Vérification : toutes les questions du quiz appartiennent bien à la leçon Thalès
        boolean toutesDeLaLecon = true;
        for (int i = 0; i < quiz.getNombreQuestions(); i++) {
            if (!quiz.getQuestion(i).appartientA(thales)) {
                toutesDeLaLecon = false;
            }
        }
        System.out.println("Toutes les questions sont de la leçon Thalès ? " + toutesDeLaLecon);

        // Si on demande plus de questions qu'il n'y en a, le quiz est limité
        Quiz grand = quizService.creerQuiz(thales, 50);
        System.out.println("On demande 50 questions -> le quiz en contient " + grand.getNombreQuestions());

        // Vérification : 500 quiz tirés, aucun ne contient deux fois la même question
        boolean doublon = false;
        for (int essai = 0; essai < 500; essai++) {
            Quiz q = quizService.creerQuiz(thales, 4);
            ArrayList<Question> liste = q.getQuestions();
            for (int a = 0; a < liste.size(); a++) {
                for (int b = a + 1; b < liste.size(); b++) {
                    if (liste.get(a) == liste.get(b)) {
                        doublon = true;
                    }
                }
            }
        }
        System.out.println("500 quiz tirés : doublon trouvé ? " + doublon);

        // Tests des refus
        System.out.println();
        // Une leçon qu'on vient de créer n'a encore aucune question : le quiz est refusé
        Cours nouvelle = new Cours("Leçon sans question", "Texte de la leçon.", "3ème", maths);
        try {
            quizService.creerQuiz(nouvelle, 3);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        try {
            quizService.creerQuiz(thales, 0);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        try {
            questions.ajouter(questions.getQuestionsParLecon(thales).get(0));
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
    }
}
