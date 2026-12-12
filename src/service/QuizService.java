package service;

import java.util.ArrayList;
import java.util.Random;

import model.Cours;
import model.Question;
import model.Quiz;

/**
 * Prépare les quiz : tire au hasard des questions d'UNE leçon, sans jamais
 * proposer deux fois la même question dans un même quiz.
 */
public class QuizService {

    private QuestionService questionService;
    private Random hasard = new Random();   // générateur de nombres aléatoires de Java

    public QuizService(QuestionService questionService) {
        this.questionService = questionService;
    }

    // Crée le quiz d'une leçon : `nombreVoulu` questions (ou moins s'il n'y en a pas assez)
    public Quiz creerQuiz(Cours lecon, int nombreVoulu) {
        if (lecon == null) {
            throw new IllegalArgumentException("Il faut choisir une leçon pour créer un quiz.");
        }
        if (nombreVoulu < 1) {
            throw new IllegalArgumentException("Un quiz doit avoir au moins une question.");
        }
        ArrayList<Question> disponibles = questionService.getQuestionsParLecon(lecon);
        if (disponibles.isEmpty()) {
            throw new IllegalArgumentException("Il n'y a pas encore de questions pour la leçon « "
                    + lecon.getTitre() + " ».");
        }

        // Math.min donne le plus petit des deux nombres
        int nombre = Math.min(nombreVoulu, disponibles.size());

        // dejaTirees[i] vaut true quand la question numéro i est déjà dans le quiz
        boolean[] dejaTirees = new boolean[disponibles.size()];
        Quiz quiz = new Quiz(lecon);

        for (int tirage = 0; tirage < nombre; tirage++) {
            int index;
            do {
                index = hasard.nextInt(disponibles.size());   // nombre au hasard de 0 à taille - 1
            } while (dejaTirees[index]);                       // on recommence si déjà tirée
            dejaTirees[index] = true;
            quiz.ajouterQuestion(disponibles.get(index));
        }
        return quiz;
    }
}
