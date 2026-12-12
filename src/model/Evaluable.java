package model;

/**
 * Contrat pour tout ce qui peut être évalué (noté).
 * Une interface ne contient pas de code : elle liste seulement les méthodes
 * que la classe qui l'implémente (ici Quiz) s'engage à définir.
 */
public interface Evaluable {

    // Nombre de questions à évaluer
    int getNombreQuestions();

    // Score obtenu : le nombre de bonnes réponses
    int calculerScore();
}
