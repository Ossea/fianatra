package service;

import model.Question;
import model.Quiz;

/**
 * Gère le déroulement d'un quiz, question après question, avec le chronomètre.
 * Il sait : quelle est la question en cours, combien de temps il reste, enregistrer
 * un choix, valider définitivement, détecter la fin du temps et passer à la suivante.
 * La console s'en sert maintenant ; l'interface graphique s'en servira au Jour 11.
 */
public class DeroulementQuiz {

    private Quiz quiz;
    private int dureeParQuestion;
    private int numeroCourant = 0;      // numéro de la question en cours (0 = la première)
    private Chronometre chronometre;

    // Déroulement normal : la durée est celle du quiz (20 à 30 secondes)
    public DeroulementQuiz(Quiz quiz) {
        this(quiz, quiz == null ? 1 : quiz.getDureeParQuestion());
    }

    // Même chose avec une durée imposée (utile pour les tests, avec une durée très courte)
    public DeroulementQuiz(Quiz quiz, int dureeParQuestion) {
        if (quiz == null) {
            throw new IllegalArgumentException("Il faut un quiz pour le dérouler.");
        }
        if (quiz.getNombreQuestions() == 0) {
            throw new IllegalArgumentException("Ce quiz n'a aucune question.");
        }
        if (quiz.aCommence()) {
            throw new IllegalArgumentException("Ce quiz a déjà commencé.");
        }
        if (dureeParQuestion < 1) {
            throw new IllegalArgumentException("La durée par question doit être d'au moins 1 seconde.");
        }
        this.quiz = quiz;
        this.dureeParQuestion = dureeParQuestion;
        demarrerQuestion();
    }

    // ----- Informations sur la question en cours -----

    public Quiz getQuiz() {
        return quiz;
    }

    public Question getQuestionCourante() {
        return quiz.getQuestion(numeroCourant);
    }

    public int getNumeroCourant() {
        return numeroCourant;
    }

    public int getNombreQuestions() {
        return quiz.getNombreQuestions();
    }

    public int getDureeParQuestion() {
        return dureeParQuestion;
    }

    public int getTempsRestant() {
        return chronometre.getTempsRestantSecondes();
    }

    // Temps restant en millisecondes (pour une barre de temps qui avance régulièrement)
    public long getTempsRestantMillis() {
        long restant = dureeParQuestion * 1000L - chronometre.getTempsEcouleMillis();
        return Math.max(restant, 0);
    }

    public boolean estQuestionVerrouillee() {
        return quiz.estVerrouillee(numeroCourant);
    }

    public boolean estDerniereQuestion() {
        return numeroCourant == quiz.getNombreQuestions() - 1;
    }

    // Le quiz est terminé quand la dernière question est verrouillée
    public boolean estTermine() {
        return estDerniereQuestion() && estQuestionVerrouillee();
    }

    // ----- Actions de l'étudiant -----

    // Contrôle le temps. Si la durée est dépassée et que la question n'est pas encore
    // verrouillée, elle est verrouillée comme « non répondue ».
    // Renvoie true si le temps de la question est écoulé.
    public boolean verifierTemps() {
        if (!quiz.estVerrouillee(numeroCourant) && chronometre.estExpire()) {
            quiz.expirer(numeroCourant);
            chronometre.arreter();
        }
        return chronometre.estExpire();
    }

    // Choisit (ou change) la proposition. Refusé si la question est verrouillée
    // ou si le temps est écoulé.
    public void selectionner(int indexChoisi) {
        verifierTemps();
        quiz.selectionner(numeroCourant, indexChoisi);
    }

    // Valide définitivement le choix. Renvoie true si la réponse est validée,
    // false si le temps était déjà écoulé (la question est alors « non répondue »).
    public boolean valider() {
        if (verifierTemps()) {
            return false;
        }
        quiz.valider(numeroCourant);
        chronometre.arreter();
        return true;
    }

    // Passe à la question suivante, quand la question en cours est terminée
    public void passerALaSuivante() {
        verifierTemps();
        if (!quiz.estVerrouillee(numeroCourant)) {
            throw new IllegalStateException(
                    "Validez votre réponse (ou attendez la fin du temps) avant de passer à la suivante.");
        }
        if (estDerniereQuestion()) {
            throw new IllegalStateException("C'était la dernière question du quiz.");
        }
        numeroCourant++;
        demarrerQuestion();
    }

    // Un nouveau chronomètre démarre pour chaque question
    private void demarrerQuestion() {
        chronometre = new Chronometre(dureeParQuestion);
        chronometre.demarrer();
    }
}
