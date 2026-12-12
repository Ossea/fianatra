package model;

/**
 * Représente une matière (Mathématiques, SVT, Histoire...).
 * Les cours seront rangés par matière.
 */
public class Matiere {

    // Attributs privés
    private String nom;
    private String description;

    // Constructeur (passe par les setters pour bénéficier des contrôles)
    public Matiere(String nom, String description) {
        setNom(nom);
        setDescription(description);
    }

    // ----- Getters -----
    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    // ----- Setters -----
    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la matière ne peut pas être vide.");
        }
        this.nom = nom.trim();
    }

    // La description est facultative : si elle est absente, on garde un texte vide
    public void setDescription(String description) {
        if (description == null) {
            this.description = "";
        } else {
            this.description = description.trim();
        }
    }

    // Méthode
    public String resume() {
        return "Matière : " + nom + " (" + description + ")";
    }
}
