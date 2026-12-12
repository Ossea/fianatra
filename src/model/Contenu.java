package model;

/**
 * Classe parente (abstraite) de tout ce que l'étudiant peut consulter :
 * un cours ou une fiche de révision.
 * Elle regroupe ce qu'ils ont en commun : titre, texte, niveau et matière.
 */
public abstract class Contenu {

    private String titre;
    private String contenu;
    private String niveau;
    private Matiere matiere;

    public Contenu(String titre, String contenu, String niveau, Matiere matiere) {
        setTitre(titre);
        setContenu(contenu);
        setNiveau(niveau);
        setMatiere(matiere);
    }

    // ----- Getters -----
    public String getTitre() {
        return titre;
    }

    public String getContenu() {
        return contenu;
    }

    public String getNiveau() {
        return niveau;
    }

    public Matiere getMatiere() {
        return matiere;
    }

    // ----- Setters (avec contrôles) -----
    public void setTitre(String titre) {
        if (titre == null || titre.trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre ne peut pas être vide.");
        }
        this.titre = titre.trim();
    }

    public void setContenu(String contenu) {
        if (contenu == null || contenu.trim().isEmpty()) {
            throw new IllegalArgumentException("Le contenu ne peut pas être vide.");
        }
        this.contenu = contenu.trim();
    }

    public void setNiveau(String niveau) {
        if (niveau == null || niveau.trim().isEmpty()) {
            throw new IllegalArgumentException("Le niveau ne peut pas être vide.");
        }
        this.niveau = niveau.trim();
    }

    public void setMatiere(Matiere matiere) {
        if (matiere == null) {
            throw new IllegalArgumentException("Un contenu doit appartenir à une matière.");
        }
        this.matiere = matiere;
    }

    // protected : utilisable par les sous-classes (Cours, FicheRevision),
    // mais pas par le reste du programme.
    protected String entete() {
        return "[" + matiere.getNom() + " - " + niveau + "]";
    }

    // Méthodes abstraites : chaque sous-classe les définit à sa manière
    public abstract String getType();

    public abstract String texteAffichable();

    // Méthode normale, héritée (et redéfinie par FicheRevision)
    public String resume() {
        return entete() + " " + titre;
    }
}
