package model;

/**
 * Un cours complet (une leçon) appartenant à une matière et à un niveau.
 * Cours hérite de Contenu : titre, texte, niveau et matière viennent de la classe parente.
 */
public class Cours extends Contenu {

    public Cours(String titre, String contenu, String niveau, Matiere matiere) {
        super(titre, contenu, niveau, matiere);
    }

    @Override
    public String getType() {
        return "Cours";
    }

    @Override
    public String texteAffichable() {
        return entete() + " " + getTitre() + "\n" + getContenu();
    }
}
