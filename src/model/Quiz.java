package model;

import java.util.ArrayList;

/**
 * Un quiz : la suite de questions posées APRÈS UNE LEÇON, avec les réponses choisies.
 * Le quiz porte sur une seule leçon (un Cours).
 * Quiz implémente l'interface Evaluable : il sait donner son nombre de questions
 * et calculer son score.
 *
 * Pour chaque question, il y a trois étapes :
 *  1. selectionner : l'étudiant choisit une proposition (il peut encore changer) ;
 *  2. valider : la réponse devient DÉFINITIVE et la question est verrouillée ;
 *  3. ou expirer : le temps est écoulé avant la validation, la question est
 *     verrouillée comme « non répondue », même si une proposition était choisie.
 * Une question verrouillée ne peut plus être modifiée.
 */
public class Quiz implements Evaluable {

    // Valeur qui signifie « aucune réponse »
    public static final int NON_REPONDUE = -1;

    // Durée du chronomètre par question, en secondes (20 à 30, 25 par défaut)
    private static final int DUREE_MIN = 20;
    private static final int DUREE_MAX = 30;
    private static final int DUREE_PAR_DEFAUT = 25;

    private Cours lecon;
    private int dureeParQuestion = DUREE_PAR_DEFAUT;
    private ArrayList<Question> questions = new ArrayList<>();
    // selections.get(i) = proposition choisie mais PAS encore validée (ou NON_REPONDUE)
    private ArrayList<Integer> selections = new ArrayList<>();
    // reponses.get(i) = réponse DÉFINITIVE validée (ou NON_REPONDUE)
    private ArrayList<Integer> reponses = new ArrayList<>();
    // verrouillees.get(i) = true quand la question est terminée (validée ou temps écoulé)
    private ArrayList<Boolean> verrouillees = new ArrayList<>();

    public Quiz(Cours lecon) {
        if (lecon == null) {
            throw new IllegalArgumentException("Un quiz doit porter sur une leçon.");
        }
        this.lecon = lecon;
    }

    // ----- Getters -----
    public Cours getLecon() {
        return lecon;
    }

    public Matiere getMatiere() {
        return lecon.getMatiere();
    }

    public String getTitre() {
        return "Quiz : " + lecon.getTitre();
    }

    public int getDureeParQuestion() {
        return dureeParQuestion;
    }

    public Question getQuestion(int numero) {
        verifierNumero(numero);
        return questions.get(numero);
    }

    // Renvoie une COPIE de la liste
    public ArrayList<Question> getQuestions() {
        return new ArrayList<>(questions);
    }

    // La réponse DÉFINITIVE (NON_REPONDUE tant que la question n'est pas validée)
    public int getReponse(int numero) {
        verifierNumero(numero);
        return reponses.get(numero);
    }

    // Le choix en cours, pas encore validé (utile pour surligner la proposition choisie)
    public int getSelection(int numero) {
        verifierNumero(numero);
        return selections.get(numero);
    }

    public boolean estVerrouillee(int numero) {
        verifierNumero(numero);
        return verrouillees.get(numero);
    }

    // ----- Setter (avec contrôle) -----

    // Le chronomètre doit rester court : le setter refuse les durées invalides
    public void setDureeParQuestion(int secondes) {
        if (secondes < DUREE_MIN || secondes > DUREE_MAX) {
            throw new IllegalArgumentException("La durée par question doit être comprise entre "
                    + DUREE_MIN + " et " + DUREE_MAX + " secondes.");
        }
        this.dureeParQuestion = secondes;
    }

    // ----- Gestion des questions -----

    // Ajoute une question : elle doit appartenir à la leçon du quiz, ne pas déjà y figurer,
    // et le quiz ne doit pas avoir commencé.
    public void ajouterQuestion(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("La question à ajouter est absente.");
        }
        if (aCommence()) {
            throw new IllegalStateException("Le quiz a déjà commencé : on ne peut plus ajouter de question.");
        }
        if (!question.appartientA(lecon)) {
            throw new IllegalArgumentException("Cette question n'appartient pas à la leçon « "
                    + lecon.getTitre() + " ».");
        }
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getEnonce().equalsIgnoreCase(question.getEnonce())) {
                throw new IllegalArgumentException("Cette question est déjà dans le quiz.");
            }
        }
        questions.add(question);
        selections.add(NON_REPONDUE);
        reponses.add(NON_REPONDUE);
        verrouillees.add(false);
    }

    // ----- Déroulement d'une question : choisir, valider, ou temps écoulé -----

    // Étape 1 : choisir (ou changer) la proposition. Interdit si la question est verrouillée.
    public void selectionner(int numero, int indexChoisi) {
        verifierNumero(numero);
        verifierNonVerrouillee(numero);
        if (indexChoisi < 0 || indexChoisi >= questions.get(numero).getNombrePropositions()) {
            throw new IllegalArgumentException("Cette proposition n'existe pas pour cette question.");
        }
        selections.set(numero, indexChoisi);
    }

    // Étape 2 : valider. La réponse devient définitive et la question est verrouillée.
    public void valider(int numero) {
        verifierNumero(numero);
        verifierNonVerrouillee(numero);
        int choix = selections.get(numero);
        if (choix == NON_REPONDUE) {
            throw new IllegalStateException("Choisissez une proposition avant de valider.");
        }
        reponses.set(numero, choix);
        verrouillees.set(numero, true);
    }

    // Le temps est écoulé avant la validation : la question est verrouillée comme
    // « non répondue », même si l'étudiant avait choisi une proposition sans la valider.
    public void expirer(int numero) {
        verifierNumero(numero);
        verifierNonVerrouillee(numero);
        selections.set(numero, NON_REPONDUE);
        reponses.set(numero, NON_REPONDUE);
        verrouillees.set(numero, true);
    }

    // Remet tout à zéro (aucun choix, aucune réponse, rien de verrouillé) pour recommencer
    public void reinitialiserReponses() {
        for (int i = 0; i < questions.size(); i++) {
            selections.set(i, NON_REPONDUE);
            reponses.set(i, NON_REPONDUE);
            verrouillees.set(i, false);
        }
    }

    // Vrai si la question est terminée et que la réponse validée est la bonne
    public boolean estBonneReponse(int numero) {
        verifierNumero(numero);
        return verrouillees.get(numero) && questions.get(numero).estCorrecte(reponses.get(numero));
    }

    // Vrai si la question est terminée sans réponse validée (temps écoulé)
    public boolean estNonRepondue(int numero) {
        verifierNumero(numero);
        return verrouillees.get(numero) && reponses.get(numero) == NON_REPONDUE;
    }

    // Vrai si au moins une question est déjà verrouillée
    public boolean aCommence() {
        for (int i = 0; i < verrouillees.size(); i++) {
            if (verrouillees.get(i)) {
                return true;
            }
        }
        return false;
    }

    // Vrai si toutes les questions sont verrouillées
    public boolean estTermine() {
        if (questions.isEmpty()) {
            return false;
        }
        for (int i = 0; i < verrouillees.size(); i++) {
            if (!verrouillees.get(i)) {
                return false;
            }
        }
        return true;
    }

    public int getNombreNonRepondues() {
        int total = 0;
        for (int i = 0; i < reponses.size(); i++) {
            if (reponses.get(i) == NON_REPONDUE) {
                total++;
            }
        }
        return total;
    }

    // ----- Méthodes de l'interface Evaluable -----

    @Override
    public int getNombreQuestions() {
        return questions.size();
    }

    // Le score compte seulement les réponses VALIDÉES. Il est recalculé à chaque appel
    // à partir des réponses : il ne peut pas être modifié directement.
    @Override
    public int calculerScore() {
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).estCorrecte(reponses.get(i))) {
                score++;
            }
        }
        return score;
    }

    public String resume() {
        return getTitre() + " (" + lecon.getMatiere().getNom() + ") : "
                + questions.size() + " question(s), " + dureeParQuestion + " s par question";
    }

    // ----- Méthodes internes (réservées à la classe) -----

    // Contrôle qu'un numéro de question existe
    private void verifierNumero(int numero) {
        if (numero < 0 || numero >= questions.size()) {
            throw new IllegalArgumentException("Cette question n'existe pas dans le quiz.");
        }
    }

    // IllegalStateException : l'action est interdite dans l'état actuel (ici : question verrouillée)
    private void verifierNonVerrouillee(int numero) {
        if (verrouillees.get(numero)) {
            throw new IllegalStateException(
                    "Cette question est verrouillée : sa réponse ne peut plus être modifiée.");
        }
    }
}
