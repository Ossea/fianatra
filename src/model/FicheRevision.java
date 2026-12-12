package model;

/**
 * Une fiche de révision : un résumé court d'une leçon, avec des mots-clés.
 * Elle hérite de Contenu comme Cours, mais s'affiche différemment.
 */
public class FicheRevision extends Contenu {

    private String motsCles;

    public FicheRevision(String titre, String contenu, String niveau, Matiere matiere,
                         String motsCles) {
        super(titre, contenu, niveau, matiere);
        setMotsCles(motsCles);
    }

    public String getMotsCles() {
        return motsCles;
    }

    public void setMotsCles(String motsCles) {
        if (motsCles == null || motsCles.trim().isEmpty()) {
            throw new IllegalArgumentException("Une fiche de révision doit avoir des mots-clés.");
        }
        this.motsCles = motsCles.trim();
    }

    @Override
    public String getType() {
        return "Fiche de révision";
    }

    @Override
    public String texteAffichable() {
        return "FICHE DE RÉVISION " + entete() + " " + getTitre() + "\n"
                + "Mots-clés : " + motsCles + "\n" + getContenu();
    }

    // Redéfinition : résumé du parent + les mots-clés
    @Override
    public String resume() {
        return super.resume() + " (mots-clés : " + motsCles + ")";
    }
}
