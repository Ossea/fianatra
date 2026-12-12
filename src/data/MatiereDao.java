package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import model.Matiere;

/**
 * Lit et écrit les matières AJOUTÉES par l'utilisateur dans la table "matiere".
 * Les matières fournies avec l'application sont chargées depuis le code (DonneesDeDepart).
 */
public class MatiereDao {

    private BaseDeDonnees base;

    public MatiereDao(BaseDeDonnees base) {
        if (base == null) {
            throw new IllegalArgumentException("Il faut une base de données.");
        }
        this.base = base;
    }

    public void enregistrer(Matiere matiere) {
        String sql = "INSERT INTO matiere (nom, description) VALUES (?, ?)";
        try (PreparedStatement requete = base.getConnexion().prepareStatement(sql)) {
            requete.setString(1, matiere.getNom());
            requete.setString(2, matiere.getDescription());
            requete.executeUpdate();
        } catch (SQLException e) {
            throw new ErreurBaseDeDonnees("Impossible d'enregistrer la matière « "
                    + matiere.getNom() + " ».", e);
        }
    }

    public ArrayList<Matiere> lireToutes() {
        ArrayList<Matiere> liste = new ArrayList<>();
        String sql = "SELECT nom, description FROM matiere ORDER BY rowid";
        try (PreparedStatement requete = base.getConnexion().prepareStatement(sql);
             ResultSet lignes = requete.executeQuery()) {
            while (lignes.next()) {
                liste.add(new Matiere(lignes.getString("nom"), lignes.getString("description")));
            }
        } catch (SQLException e) {
            throw new ErreurBaseDeDonnees("Impossible de lire les matières.", e);
        }
        return liste;
    }
}
