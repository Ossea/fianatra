package app;

import model.Cours;
import model.Matiere;
import model.Question;
import model.Quiz;

/**
 * Programme de test (Jours 7 et 8) : la classe Quiz, son score, et le verrouillage
 * des réponses après validation. Le quiz porte sur UNE leçon.
 * On peut supprimer ce fichier plus tard. Lancez-le avec Run As > Java Application.
 */
public class TestQuiz {

    public static void main(String[] args) {
        Matiere maths = new Matiere("Mathématiques", "Algèbre, géométrie et calcul");
        Cours statistiques = new Cours("Statistiques descriptives et probabilités",
                "La moyenne tient compte de toutes les valeurs, la médiane les ignore.", "3ème", maths);
        Cours thales = new Cours("Le théorème de Thalès et sa réciproque",
                "Si (MN) est parallèle à (BC), alors AM / AB = AN / AC = MN / BC.", "3ème", maths);

        Quiz quiz = new Quiz(statistiques);

        quiz.ajouterQuestion(new Question(
                "Une urne contient 5 boules rouges et 3 bleues. Quelle est la probabilité de tirer une boule rouge ?",
                new String[] { "5 / 3", "5 / 8", "3 / 8", "1 / 2" }, 1,
                "Cas favorables sur cas possibles : 5 rouges sur 8 boules, soit 5 / 8.",
                statistiques));
        quiz.ajouterQuestion(new Question(
                "Quelle est la médiane de la série ordonnée 4, 6, 7, 9, 10, 12, 15, 18, 20 ?",
                new String[] { "9", "10", "11,2", "12" }, 1,
                "La série compte 9 valeurs : la médiane est la 5ème, c'est-à-dire 10.",
                statistiques));
        quiz.ajouterQuestion(new Question(
                "Une probabilité peut-elle valoir 1,5 ?",
                new String[] { "Oui", "Non, elle est toujours comprise entre 0 et 1" }, 1,
                "Une probabilité est une proportion : elle reste comprise entre 0 et 1.",
                statistiques));

        System.out.println(quiz.resume());
        System.out.println("Nombre de questions (Evaluable) : " + quiz.getNombreQuestions());
        System.out.println("Score au départ : " + quiz.calculerScore() + " / " + quiz.getNombreQuestions());
        System.out.println("Quiz terminé ? " + quiz.estTermine());

        // ----- Question 1 : on choisit, on change d'avis, puis on valide -----
        System.out.println();
        quiz.selectionner(0, 3);
        System.out.println("Question 1 : choix 4, pas encore validé -> réponse définitive : " + quiz.getReponse(0));
        quiz.selectionner(0, 1);   // on change d'avis : c'est permis avant la validation
        System.out.println("Question 1 : on change pour le choix 2 -> score : " + quiz.calculerScore());
        quiz.valider(0);
        System.out.println("Question 1 validée -> verrouillée ? " + quiz.estVerrouillee(0)
                + " | score : " + quiz.calculerScore());
        try {
            quiz.selectionner(0, 2);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalStateException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        try {
            quiz.valider(0);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalStateException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        // ----- Question 2 : on valide une mauvaise réponse -----
        System.out.println();
        try {
            quiz.valider(1);   // aucun choix n'a été fait
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalStateException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        quiz.selectionner(1, 3);
        quiz.valider(1);
        System.out.println("Question 2 : mauvaise réponse validée -> score : " + quiz.calculerScore());

        // ----- Question 3 : le temps est écoulé, alors qu'un choix était fait -----
        quiz.selectionner(2, 1);   // choix sans validation
        quiz.expirer(2);           // le temps est écoulé : non répondue
        System.out.println("Question 3 : temps écoulé -> réponse : " + quiz.getReponse(2)
                + " (non répondue) | choix en cours : " + quiz.getSelection(2));

        System.out.println();
        System.out.println("Quiz terminé ? " + quiz.estTermine());
        System.out.println("Score final : " + quiz.calculerScore() + " / " + quiz.getNombreQuestions());
        System.out.println("Questions sans réponse : " + quiz.getNombreNonRepondues());

        // Une interface permet de voir le quiz « seulement comme un Evaluable »
        model.Evaluable evaluable = quiz;
        System.out.println("Vu comme Evaluable : " + evaluable.calculerScore() + " bonne(s) réponse(s)");

        // ----- Autres refus -----
        System.out.println();
        try {
            quiz.setDureeParQuestion(5);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        quiz.setDureeParQuestion(30);
        System.out.println("Durée acceptée : " + quiz.getDureeParQuestion() + " secondes");
        try {
            quiz.ajouterQuestion(new Question("Que faut-il pour appliquer Thalès ?",
                    new String[] { "Des parallèles", "Un angle droit" }, 0,
                    "Il faut deux droites sécantes coupées par deux parallèles.", thales));
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalStateException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        quiz.reinitialiserReponses();
        System.out.println();
        System.out.println("Après réinitialisation -> score : " + quiz.calculerScore()
                + " / " + quiz.getNombreQuestions() + " | quiz commencé ? " + quiz.aCommence());
    }
}
