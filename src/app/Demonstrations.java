package app;

import model.Administrateur;
import model.Contenu;
import model.Cours;
import model.Etudiant;
import model.FicheRevision;
import model.Matiere;
import model.Utilisateur;

/**
 * Regroupe les démonstrations des Jours 1 à 4 (classes, encapsulation, héritage).
 * Elles ne sont plus dans Main, pour que Main reste simple,
 * mais on peut toujours les relancer depuis le menu (choix 9).
 */
public class Demonstrations {

    public void lancer() {
        // ----- Jour 1 : vérification de l'environnement -----
        System.out.println();
        System.out.println("=== Jour 1 : environnement ===");
        System.out.println("Version de Java : " + System.getProperty("java.version"));
        System.out.println("Dossier de travail : " + System.getProperty("user.dir"));
        System.out.println("Test des accents : é è à ç ê ô ù");

        // ----- Jour 2 : création d'objets -----
        System.out.println();
        System.out.println("--- Jour 2 : mes premiers objets ---");

        Matiere maths = new Matiere("Mathématiques", "Algèbre, géométrie et calcul");
        Matiere svt = new Matiere("SVT", "Sciences de la vie et de la Terre");

        Etudiant rakoto = new Etudiant("Rakoto Jean", "3ème");
        Etudiant rasoa = new Etudiant("Rasoa Marie", "3ème");

        Cours equations = new Cours(
                "Les équations du premier degré",
                "Une équation du premier degré s'écrit ax + b = 0, avec a différent de 0. "
                        + "Sa solution est x = -b / a.",
                "3ème", maths);
        Cours cellule = new Cours(
                "La cellule",
                "La cellule est l'unité de base de tout être vivant.",
                "3ème", svt);

        System.out.println(maths.resume());
        System.out.println(svt.resume());
        System.out.println(rakoto.resume());
        System.out.println(rasoa.resume());
        System.out.println(equations.resume());
        System.out.println(cellule.resume());

        // ----- Jour 3 : encapsulation -----
        System.out.println();
        System.out.println("--- Jour 3 : encapsulation ---");

        System.out.println("Nom lu avec getNom() : " + rakoto.getNom());
        System.out.println("Matière du cours lue avec getMatiere() : "
                + equations.getMatiere().getNom());

        // Retirez les // devant la ligne suivante : Eclipse affiche une erreur,
        // car "nom" est privé et ne peut pas être modifié directement.
        // rakoto.nom = "";

        rakoto.setNiveau("3ème A");
        System.out.println("Après setNiveau(\"3ème A\") : " + rakoto.resume());

        try {
            rakoto.setNom("");
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        System.out.println("Le nom n'a pas changé : " + rakoto.getNom());

        try {
            new Etudiant("   ", "3ème");
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        try {
            new Cours("Titre", "Texte", "3ème", null);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        // ----- Jour 4 : héritage, classes abstraites, polymorphisme -----
        System.out.println();
        System.out.println("--- Jour 4 : héritage et polymorphisme ---");

        // Retirez les // : erreur, car Utilisateur est une classe abstraite.
        // Utilisateur inconnu = new Utilisateur("X");

        Administrateur admin = new Administrateur("Administrateur Fianatra", "1234");
        System.out.println(admin.resume());
        System.out.println("Mot de passe 1234 correct ? " + admin.verifierMotDePasse("1234"));
        System.out.println("Mot de passe abcd correct ? " + admin.verifierMotDePasse("abcd"));

        Utilisateur[] utilisateurs = { rakoto, rasoa, admin };
        for (int i = 0; i < utilisateurs.length; i++) {
            System.out.println("Utilisateur " + (i + 1) + " -> " + utilisateurs[i].resume());
        }

        FicheRevision fiche = new FicheRevision(
                "La cellule",
                "Une cellule est limitée par une membrane et contient du cytoplasme. "
                        + "Les cellules animales et végétales possèdent aussi un noyau.",
                "3ème", svt, "cellule, membrane, cytoplasme, noyau");

        Contenu[] contenus = { equations, cellule, fiche };
        System.out.println();
        for (int i = 0; i < contenus.length; i++) {
            System.out.println(contenus[i].getType() + " -> " + contenus[i].resume());
        }

        System.out.println();
        System.out.println("Texte affiché pour chaque contenu :");
        for (int i = 0; i < contenus.length; i++) {
            System.out.println("----------");
            System.out.println(contenus[i].texteAffichable());
        }
    }
}
