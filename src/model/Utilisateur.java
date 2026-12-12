package model;

/**
 * Classe parente (abstraite) de tous les utilisateurs de Fianatra.
 * Elle regroupe ce que les étudiants et les administrateurs ont en commun : le nom.
 * Elle est abstraite : on ne peut pas créer un "Utilisateur" tout court,
 * seulement un Etudiant ou un Administrateur.
 */
public abstract class Utilisateur {

    // Longueur maximale d'un nom : au-delà, il ne tiendrait plus dans les écrans
    public static final int LONGUEUR_MAX_NOM = 40;

    private String nom;

    public Utilisateur(String nom) {
        setNom(nom);
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'utilisateur ne peut pas être vide.");
        }
        if (nom.trim().length() > LONGUEUR_MAX_NOM) {
            throw new IllegalArgumentException("Le nom ne peut pas dépasser " + LONGUEUR_MAX_NOM + " caractères.");
        }
        this.nom = nom.trim();
    }

    // Méthode abstraite : pas de code ici, chaque sous-classe DOIT la définir
    public abstract String getRole();

    // Méthode normale, héritée par toutes les sous-classes
    public String resume() {
        return getRole() + " : " + nom;
    }
}
