package service;

import java.util.ArrayList;

import model.Cours;
import model.Matiere;
import model.Question;

/**
 * Gère la banque de questions : ajout, recherche par leçon ou par matière, comptage.
 * Données gardées en mémoire pour l'instant (SQLite au Jour 10).
 */
public class QuestionService {

    private ArrayList<Question> questions = new ArrayList<>();

    // Ajoute une question ; refuse une question absente ou déjà présente dans la même leçon
    public void ajouter(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("La question à ajouter est absente.");
        }
        for (int i = 0; i < questions.size(); i++) {
            Question existante = questions.get(i);
            boolean memeLecon = existante.appartientA(question.getLecon());
            boolean memeEnonce = existante.getEnonce().equalsIgnoreCase(question.getEnonce());
            if (memeLecon && memeEnonce) {
                throw new IllegalArgumentException("Cette question existe déjà dans la leçon « "
                        + question.getLecon().getTitre() + " ».");
            }
        }
        questions.add(question);
    }

    // Renvoie les questions d'une leçon (liste vide si la leçon est absente ou sans question)
    public ArrayList<Question> getQuestionsParLecon(Cours lecon) {
        ArrayList<Question> resultat = new ArrayList<>();
        if (lecon == null) {
            return resultat;
        }
        for (int i = 0; i < questions.size(); i++) {
            Question courante = questions.get(i);
            if (!courante.appartientA(lecon)) {
                continue;   // question d'une autre leçon : on passe à la suivante
            }
            resultat.add(courante);
        }
        return resultat;
    }

    // Renvoie les questions de toutes les leçons d'une matière
    public ArrayList<Question> getQuestionsParMatiere(Matiere matiere) {
        ArrayList<Question> resultat = new ArrayList<>();
        if (matiere == null) {
            return resultat;
        }
        for (int i = 0; i < questions.size(); i++) {
            Question courante = questions.get(i);
            if (!courante.getMatiere().getNom().equalsIgnoreCase(matiere.getNom())) {
                continue;
            }
            resultat.add(courante);
        }
        return resultat;
    }

    public int getNombreQuestions() {
        return questions.size();
    }

    public int getNombreQuestionsParLecon(Cours lecon) {
        return getQuestionsParLecon(lecon).size();
    }

    public int getNombreQuestionsParMatiere(Matiere matiere) {
        return getQuestionsParMatiere(matiere).size();
    }
}
