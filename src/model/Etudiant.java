package model;

/**
 * Représente un étudiant (ou un élève) qui utilise Fianatra.
 * Etudiant hérite de Utilisateur (extends) : il possède déjà le nom,
 * et ajoute son niveau.
 */
public class Etudiant extends Utilisateur {

    private String niveau;

    public Etudiant(String nom, String niveau) {
        super(nom);            // appelle le constructeur de Utilisateur
        setNiveau(niveau);
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        if (niveau == null || niveau.trim().isEmpty()) {
            throw new IllegalArgumentException("Le niveau de l'étudiant ne peut pas être vide.");
        }
        this.niveau = niveau.trim();
    }

    @Override
    public String getRole() {
        return "Étudiant";
    }

    // Redéfinition : on reprend la version de la classe parente et on ajoute le niveau
    @Override
    public String resume() {
        return super.resume() + " | niveau : " + niveau;
    }
}
