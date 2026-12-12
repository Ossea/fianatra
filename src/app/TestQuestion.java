package app;

import java.util.ArrayList;

import model.Cours;
import model.Matiere;
import model.Question;

/**
 * Petit programme de test du Jour 7 (étape 1) : la classe Question.
 * On peut le supprimer plus tard. Lancez-le avec Run As > Java Application.
 */
public class TestQuestion {

    public static void main(String[] args) {
        Matiere maths = new Matiere("Mathématiques", "Algèbre, géométrie et calcul");
        Cours lecon = new Cours("Le théorème de Pythagore",
                "Dans un triangle rectangle, le carré de l'hypoténuse égale la somme des carrés des deux autres côtés.",
                "3ème", maths);

        String[] choix = { "AB² + AC²", "AB + AC", "AB² - AC²", "2 × AB × AC" };
        Question q = new Question(
                "Dans un triangle ABC rectangle en A, que vaut BC² ?",
                choix, 0,
                "D'après le théorème de Pythagore, BC² = AB² + AC².",
                lecon);

        System.out.println(q.resume());
        ArrayList<String> propositions = q.getPropositions();
        for (int i = 0; i < propositions.size(); i++) {
            System.out.println((i + 1) + ". " + propositions.get(i));
        }

        System.out.println();
        System.out.println("Réponse choisie : la proposition 3 -> correcte ? " + q.estCorrecte(2));
        System.out.println("Réponse choisie : la proposition 1 -> correcte ? " + q.estCorrecte(0));
        System.out.println("Bonne réponse : " + q.getBonneReponse());
        System.out.println("Explication : " + q.getExplication());

        // Test des refus
        System.out.println();
        try {
            new Question("   ", choix, 0, "Explication", lecon);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        try {
            new Question("Question ?", new String[] { "Seule proposition" }, 0,
                    "Explication", lecon);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        try {
            new Question("Question ?", choix, 7, "Explication", lecon);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        try {
            new Question("Question ?", choix, 0, "", lecon);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        try {
            new Question("Question ?", choix, 0, "Explication", null);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        // La matière et le niveau de la question sont ceux de sa leçon
        System.out.println();
        System.out.println("Leçon : " + q.getLecon().getTitre() + " | Matière : "
                + q.getMatiere().getNom() + " | Niveau : " + q.getNiveau());

        // La liste renvoyée est une copie : la modifier ne change pas la question
        propositions.clear();
        System.out.println();
        System.out.println("Après avoir vidé la copie, la question a toujours "
                + q.getNombrePropositions() + " propositions.");
    }
}
