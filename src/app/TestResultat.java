package app;

import java.time.LocalDateTime;
import java.util.ArrayList;

import model.Cours;
import model.Etudiant;
import model.Matiere;
import model.Question;
import model.Quiz;
import model.Resultat;
import service.ContenuService;
import service.MatiereService;
import service.QuestionService;
import service.QuizService;
import service.ResultatService;

/**
 * Programme de test du Jour 9 : la correction d'un quiz, la classe Resultat et ResultatService.
 * On peut supprimer ce fichier plus tard. Lancez-le avec Run As > Java Application.
 */
public class TestResultat {

    public static void main(String[] args) {
        MatiereService matieres = new MatiereService();
        ContenuService contenus = new ContenuService();
        new DonneesDeDepart().charger(matieres, contenus);
        QuestionService questions = new QuestionService();
        new QuestionsDeDepart().charger(questions, matieres, contenus);
        QuizService quizService = new QuizService(questions);
        ResultatService resultatService = new ResultatService();

        Matiere maths = matieres.trouverParNom("Mathématiques");
        Cours thales = contenus.trouverCours(maths, "Le théorème de Thalès et sa réciproque");
        Etudiant rado = new Etudiant("Rado", "3ème");

        // ----- Un quiz de 4 questions : 2 bonnes réponses, 1 mauvaise, 1 temps écoulé -----
        Quiz quiz = quizService.creerQuiz(thales, 4);
        try {
            resultatService.enregistrer(rado, quiz);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalStateException e) {
            System.out.println("Refusé (quiz pas terminé) : " + e.getMessage());
        }

        for (int i = 0; i < quiz.getNombreQuestions(); i++) {
            Question q = quiz.getQuestion(i);
            if (i < 2) {                                        // bonne réponse
                quiz.selectionner(i, q.getIndexBonneReponse());
                quiz.valider(i);
            } else if (i == 2) {                                // mauvaise réponse
                quiz.selectionner(i, (q.getIndexBonneReponse() + 1) % q.getNombrePropositions());
                quiz.valider(i);
            } else {                                            // temps écoulé
                quiz.expirer(i);
            }
        }

        System.out.println();
        for (int i = 0; i < quiz.getNombreQuestions(); i++) {
            String verdict = quiz.estBonneReponse(i) ? "bonne réponse"
                    : (quiz.estNonRepondue(i) ? "non répondue" : "mauvaise réponse");
            System.out.println("Question " + (i + 1) + " : " + verdict);
        }

        Resultat r = resultatService.enregistrer(rado, quiz);
        System.out.println();
        System.out.println("Score : " + r.getScore() + " / " + r.getNombreQuestions()
                + " (" + Math.round(r.getPourcentage()) + " %)");
        System.out.println("Mauvaises : " + r.getNombreMauvaises() + " | Sans réponse : " + r.getNombreNonRepondues());
        System.out.println("Résumé : " + r.resume());

        // ----- Un second quiz pour le même étudiant, un résultat pour un autre -----
        Quiz quiz2 = quizService.creerQuiz(thales, 2);
        for (int i = 0; i < quiz2.getNombreQuestions(); i++) {
            quiz2.selectionner(i, quiz2.getQuestion(i).getIndexBonneReponse());
            quiz2.valider(i);
        }
        resultatService.enregistrer(rado, quiz2);
        Etudiant lala = new Etudiant("Lala", "3ème");
        resultatService.enregistrer(lala, quiz2);

        System.out.println();
        System.out.println("Résultats enregistrés au total : " + resultatService.getNombreResultats());
        ArrayList<Resultat> deRado = resultatService.getResultatsParEtudiant(rado);
        System.out.println("Résultats de Rado : " + deRado.size());
        for (int i = 0; i < deRado.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + deRado.get(i).resume());
        }

        // ----- Refus -----
        System.out.println();
        try {
            new Resultat(rado, thales, 5, 4, 0);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        try {
            new Resultat(rado, thales, 3, 4, 2, LocalDateTime.now());
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        try {
            resultatService.enregistrer(null, quiz2);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
    }
}
