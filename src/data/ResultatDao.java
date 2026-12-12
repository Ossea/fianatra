package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

import model.Cours;
import model.Etudiant;
import model.Matiere;
import model.Resultat;
import service.ContenuService;
import service.MatiereService;
import service.UtilisateurService;

/**
 * Lit et écrit les résultats des quiz dans la table "resultat" : c'est l'historique.
 * La date est gardée sous forme de texte (par exemple 2026-11-10T07:21:33).
 */
public class ResultatDao {

    private BaseDeDonnees base;

    public ResultatDao(BaseDeDonnees base) {
        if (base == null) {
            throw new IllegalArgumentException("Il faut une base de données.");
        }
        this.base = base;
    }

    public void enregistrer(Resultat resultat) {
        String sql = "INSERT INTO resultat (etudiant, matiere, lecon, score, nombre_questions, "
                + "nombre_non_repondues, date_quiz) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement requete = base.getConnexion().prepareStatement(sql)) {
            requete.setString(1, resultat.getEtudiant().getNom());
            requete.setString(2, resultat.getMatiere().getNom());
            requete.setString(3, resultat.getLecon().getTitre());
            requete.setInt(4, resultat.getScore());
            requete.setInt(5, resultat.getNombreQuestions());
            requete.setInt(6, resultat.getNombreNonRepondues());
            requete.setString(7, resultat.getDate().toString());
            requete.executeUpdate();
        } catch (SQLException e) {
            throw new ErreurBaseDeDonnees("Impossible d'enregistrer le résultat du quiz.", e);
        }
    }

    // Relit tous les résultats, du plus ancien au plus récent.
    // Il faut retrouver l'étudiant et la leçon à partir de leur nom : un résultat dont
    // l'étudiant ou la leçon n'existe plus, ou dont la date est illisible, est ignoré.
    public ArrayList<Resultat> lireTous(UtilisateurService utilisateurs, MatiereService matieres,
                                        ContenuService contenus) {
        ArrayList<Resultat> liste = new ArrayList<>();
        String sql = "SELECT etudiant, matiere, lecon, score, nombre_questions, "
                + "nombre_non_repondues, date_quiz FROM resultat ORDER BY id";
        try (PreparedStatement requete = base.getConnexion().prepareStatement(sql);
             ResultSet lignes = requete.executeQuery()) {
            while (lignes.next()) {
                Etudiant etudiant = utilisateurs.trouverParNom(lignes.getString("etudiant"));
                Matiere matiere = matieres.trouverParNom(lignes.getString("matiere"));
                if (etudiant == null || matiere == null) {
                    continue;
                }
                Cours lecon = contenus.trouverCours(matiere, lignes.getString("lecon"));
                if (lecon == null) {
                    continue;
                }
                try {
                    liste.add(new Resultat(etudiant, lecon, lignes.getInt("score"),
                            lignes.getInt("nombre_questions"), lignes.getInt("nombre_non_repondues"),
                            LocalDateTime.parse(lignes.getString("date_quiz"))));
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    continue;   // ligne incohérente : on l'ignore
                }
            }
        } catch (SQLException e) {
            throw new ErreurBaseDeDonnees("Impossible de lire les résultats.", e);
        }
        return liste;
    }
}
