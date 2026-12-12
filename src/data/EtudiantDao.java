package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import model.Etudiant;

/**
 * Lit et écrit les étudiants (profils) dans la table "etudiant".
 * Un Dao ("Data Access Object") ne fait que parler à la base : aucune règle métier.
 */
public class EtudiantDao {

    private BaseDeDonnees base;

    public EtudiantDao(BaseDeDonnees base) {
        if (base == null) {
            throw new IllegalArgumentException("Il faut une base de données.");
        }
        this.base = base;
    }

    // Les "?" sont remplacés par les valeurs : cela évite les erreurs et les failles de sécurité
    public void enregistrer(Etudiant etudiant) {
        String sql = "INSERT INTO etudiant (nom, niveau) VALUES (?, ?)";
        try (PreparedStatement requete = base.getConnexion().prepareStatement(sql)) {
            requete.setString(1, etudiant.getNom());
            requete.setString(2, etudiant.getNiveau());
            requete.executeUpdate();
        } catch (SQLException e) {
            throw new ErreurBaseDeDonnees("Impossible d'enregistrer l'étudiant « "
                    + etudiant.getNom() + " ».", e);
        }
    }

    // Tous les étudiants, dans l'ordre où ils ont été enregistrés
    public ArrayList<Etudiant> lireTous() {
        ArrayList<Etudiant> liste = new ArrayList<>();
        String sql = "SELECT nom, niveau FROM etudiant ORDER BY rowid";
        try (PreparedStatement requete = base.getConnexion().prepareStatement(sql);
             ResultSet lignes = requete.executeQuery()) {
            while (lignes.next()) {
                liste.add(new Etudiant(lignes.getString("nom"), lignes.getString("niveau")));
            }
        } catch (SQLException e) {
            throw new ErreurBaseDeDonnees("Impossible de lire les étudiants.", e);
        }
        return liste;
    }
}
