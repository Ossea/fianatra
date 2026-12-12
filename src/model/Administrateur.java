package model;

/**
 * Représente l'administrateur, qui pourra gérer les cours et les questions.
 * Il hérite de Utilisateur et ajoute un mot de passe.
 * (Mot de passe simple, conservé tel quel : suffisant pour ce projet hors ligne.)
 */
public class Administrateur extends Utilisateur {

    private String motDePasse;

    public Administrateur(String nom, String motDePasse) {
        super(nom);
        setMotDePasse(motDePasse);
    }

    public void setMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.trim().length() < 4) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 4 caractères.");
        }
        this.motDePasse = motDePasse.trim();
    }

    // Pas de getter pour le mot de passe : personne ne peut le lire de l'extérieur.
    // On peut seulement vérifier si un mot de passe saisi est le bon.
    public boolean verifierMotDePasse(String saisie) {
        return saisie != null && motDePasse.equals(saisie.trim());
    }

    @Override
    public String getRole() {
        return "Administrateur";
    }
}
