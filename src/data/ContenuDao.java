package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

import model.Contenu;
import model.Cours;
import model.FicheRevision;
import model.Matiere;
import service.MatiereService;

/**
 * Lit et écrit les cours et les fiches AJOUTÉS par l'utilisateur dans la table "contenu".
 * Une même table sert aux deux : la colonne "type" vaut COURS ou FICHE.
 */
public class ContenuDao {

    private static final String TYPE_COURS = "COURS";
    private static final String TYPE_FICHE = "FICHE";

    private BaseDeDonnees base;

    public ContenuDao(BaseDeDonnees base) {
        if (base == null) {
            throw new IllegalArgumentException("Il faut une base de données.");
        }
        this.base = base;
    }

    public void enregistrer(Contenu contenu) {
        String sql = "INSERT INTO contenu (type, titre, texte, niveau, matiere, mots_cles) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement requete = base.getConnexion().prepareStatement(sql)) {
            // instanceof : ce contenu est-il une fiche de révision ? Alors on garde ses mots-clés.
            if (contenu instanceof FicheRevision) {
                requete.setString(1, TYPE_FICHE);
            } else {
                requete.setString(1, TYPE_COURS);
            }
            requete.setString(2, contenu.getTitre());
            requete.setString(3, contenu.getContenu());
            requete.setString(4, contenu.getNiveau());
            requete.setString(5, contenu.getMatiere().getNom());
            if (contenu instanceof FicheRevision) {
                requete.setString(6, ((FicheRevision) contenu).getMotsCles());
            } else {
                requete.setNull(6, Types.VARCHAR);   // un cours n'a pas de mots-clés
            }
            requete.executeUpdate();
        } catch (SQLException e) {
            throw new ErreurBaseDeDonnees("Impossible d'enregistrer le contenu « "
                    + contenu.getTitre() + " ».", e);
        }
    }

    // Relit les contenus enregistrés. Un contenu dont la matière n'existe plus est ignoré.
    public ArrayList<Contenu> lireTous(MatiereService matieres) {
        ArrayList<Contenu> liste = new ArrayList<>();
        String sql = "SELECT type, titre, texte, niveau, matiere, mots_cles FROM contenu ORDER BY id";
        try (PreparedStatement requete = base.getConnexion().prepareStatement(sql);
             ResultSet lignes = requete.executeQuery()) {
            while (lignes.next()) {
                Matiere matiere = matieres.trouverParNom(lignes.getString("matiere"));
                if (matiere == null) {
                    continue;   // matière introuvable : on passe à la ligne suivante
                }
                String titre = lignes.getString("titre");
                String texte = lignes.getString("texte");
                String niveau = lignes.getString("niveau");
                if (TYPE_FICHE.equals(lignes.getString("type"))) {
                    liste.add(new FicheRevision(titre, texte, niveau, matiere, lignes.getString("mots_cles")));
                } else {
                    liste.add(new Cours(titre, texte, niveau, matiere));
                }
            }
        } catch (SQLException e) {
            throw new ErreurBaseDeDonnees("Impossible de lire les cours et les fiches.", e);
        }
        return liste;
    }
}
