package app;

import model.Cours;
import model.Matiere;
import model.Question;
import model.Quiz;
import service.ContenuService;
import service.DeroulementQuiz;
import service.MatiereService;
import service.QuestionService;
import service.QuizService;

/**
 * Programme de test du Jour 8 : le déroulement d'un quiz avec chronomètre.
 * On impose une durée de 2 secondes par question pour pouvoir tester le temps écoulé.
 * Il dure environ 3 secondes. On peut supprimer ce fichier plus tard.
 * Lancez-le avec Run As > Java Application.
 */
public class TestDeroulement {

    public static void main(String[] args) throws InterruptedException {
        MatiereService matieres = new MatiereService();
        ContenuService contenus = new ContenuService();
        new DonneesDeDepart().charger(matieres, contenus);
        QuestionService questions = new QuestionService();
        new QuestionsDeDepart().charger(questions, matieres, contenus);

        Matiere maths = matieres.trouverParNom("Mathématiques");
        Cours thales = contenus.trouverCours(maths, "Le théorème de Thalès et sa réciproque");
        Quiz quiz = new QuizService(questions).creerQuiz(thales, 3);

        DeroulementQuiz d = new DeroulementQuiz(quiz, 2);   // 2 secondes par question
        System.out.println(quiz.getTitre() + " : " + d.getNombreQuestions()
                + " questions, " + d.getDureeParQuestion() + " s chacune");

        // ----- Question 1 : on choisit, on change d'avis, on valide la BONNE réponse -----
        Question q1 = d.getQuestionCourante();
        d.selectionner((q1.getIndexBonneReponse() + 1) % q1.getNombrePropositions());   // un mauvais choix
        d.selectionner(q1.getIndexBonneReponse());                                       // on corrige
        System.out.println("Question 1 : validée ? " + d.valider());
        try {
            d.selectionner(0);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalStateException e) {
            System.out.println("Refusé après validation : " + e.getMessage());
        }

        // ----- Passage à la question 2 -----
        d.passerALaSuivante();
        System.out.println();
        System.out.println("Question " + (d.getNumeroCourant() + 1) + " : temps restant = " + d.getTempsRestant() + " s");
        try {
            d.valider();   // aucun choix fait
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalStateException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        try {
            d.passerALaSuivante();   // la question n'est pas terminée
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalStateException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        // On choisit une proposition mais on attend trop longtemps avant de valider
        d.selectionner(0);
        Thread.sleep(2300);
        boolean validee = d.valider();
        System.out.println("Temps écoulé avant la validation -> validée ? " + validee
                + " | verrouillée ? " + d.estQuestionVerrouillee()
                + " | réponse : " + quiz.getReponse(d.getNumeroCourant()) + " (non répondue)");
        try {
            d.selectionner(1);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalStateException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        // ----- Question 3 : la dernière, on valide la BONNE réponse -----
        d.passerALaSuivante();
        Question q3 = d.getQuestionCourante();
        d.selectionner(q3.getIndexBonneReponse());
        d.valider();
        System.out.println();
        System.out.println("Dernière question validée -> quiz terminé ? " + d.estTermine());
        try {
            d.passerALaSuivante();
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalStateException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        System.out.println();
        System.out.println("Score : " + quiz.calculerScore() + " / " + quiz.getNombreQuestions()
                + " | sans réponse : " + quiz.getNombreNonRepondues());
    }
}
