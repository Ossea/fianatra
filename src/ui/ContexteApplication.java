package ui;

import model.Etudiant;
import service.ContenuService;
import service.MatiereService;
import service.QuestionService;
import service.QuizService;
import service.ResultatService;
import service.UtilisateurService;

/**
 * Regroupe tout ce dont les écrans ont besoin : les services de l'application
 * et le profil de l'étudiant connecté. Il évite de passer six paramètres à chaque écran.
 */
public class ContexteApplication {

    private UtilisateurService utilisateurs;
    private MatiereService matieres;
    private ContenuService contenus;
    private QuestionService questions;
    private QuizService quizService;
    private ResultatService resultats;
    private Etudiant etudiantActif;   // null tant que personne n'est connecté

    public ContexteApplication(UtilisateurService utilisateurs, MatiereService matieres,
                               ContenuService contenus, QuestionService questions,
                               QuizService quizService, ResultatService resultats) {
        this.utilisateurs = utilisateurs;
        this.matieres = matieres;
        this.contenus = contenus;
        this.questions = questions;
        this.quizService = quizService;
        this.resultats = resultats;
    }

    public UtilisateurService getUtilisateurs() {
        return utilisateurs;
    }

    public MatiereService getMatieres() {
        return matieres;
    }

    public ContenuService getContenus() {
        return contenus;
    }

    public QuestionService getQuestions() {
        return questions;
    }

    public QuizService getQuizService() {
        return quizService;
    }

    public ResultatService getResultats() {
        return resultats;
    }

    public Etudiant getEtudiantActif() {
        return etudiantActif;
    }

    public void setEtudiantActif(Etudiant etudiantActif) {
        this.etudiantActif = etudiantActif;
    }
}
