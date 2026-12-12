package data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * La base de données SQLite de Fianatra : un simple fichier sur l'ordinateur.
 * Elle ouvre la connexion, crée les tables au premier lancement et la referme.
 * Elle fonctionne hors ligne : aucun accès à Internet n'est nécessaire.
 *
 * On utilise JDBC (le paquet java.sql), l'outil standard de Java pour parler aux bases
 * de données. Le "pilote" SQLite (un fichier .jar du dossier lib) fait le lien.
 */
public class BaseDeDonnees {

    // Fichier de la base, à l'intérieur du dossier du projet
    public static final String FICHIER_PAR_DEFAUT = "donnees/fianatra.db";

    private String chemin;
    private Connection connexion;

    public BaseDeDonnees(String chemin) {
        if (chemin == null || chemin.trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin de la base de données ne peut pas être vide.");
        }
        this.chemin = chemin.trim();
    }

    // Ouvre la base (la crée si elle n'existe pas) et prépare les tables
    public void ouvrir() {
        if (estOuverte()) {
            return;
        }
        try {
            // Charge le pilote SQLite. S'il manque dans le dossier lib, on le dit clairement.
            Class.forName("org.sqlite.JDBC");

            // La base est un fichier : son dossier doit exister
            Path dossier = Path.of(chemin).toAbsolutePath().getParent();
            if (dossier != null) {
                Files.createDirectories(dossier);
            }

            connexion = DriverManager.getConnection("jdbc:sqlite:" + chemin);
            creerTables();
        } catch (ClassNotFoundException | LinkageError e) {
            // LinkageError : un fichier du pilote est introuvable (par exemple slf4j-api)
            throw new ErreurBaseDeDonnees("Pilote SQLite introuvable. Copiez sqlite-jdbc et slf4j-api "
                    + "(fichiers .jar) dans le dossier lib : voir lib/LISEZMOI.txt.", e);
        } catch (SQLException | IOException e) {
            throw new ErreurBaseDeDonnees("Impossible d'ouvrir la base de données (" + chemin + ").", e);
        }
    }

    public boolean estOuverte() {
        return connexion != null;
    }

    public String getChemin() {
        return chemin;
    }

    // La connexion, utilisée par les classes Dao
    public Connection getConnexion() {
        if (connexion == null) {
            throw new IllegalStateException("La base de données n'est pas ouverte.");
        }
        return connexion;
    }

    // Referme la base proprement (à faire en quittant)
    public void fermer() {
        if (connexion == null) {
            return;
        }
        try {
            connexion.close();
        } catch (SQLException e) {
            throw new ErreurBaseDeDonnees("Impossible de fermer la base de données.", e);
        } finally {
            connexion = null;
        }
    }

    // Crée les tables si elles n'existent pas encore.
    // "try (...)" ferme automatiquement le Statement à la fin du bloc.
    private void creerTables() throws SQLException {
        try (Statement ordre = connexion.createStatement()) {
            ordre.execute("CREATE TABLE IF NOT EXISTS etudiant ("
                    + "nom TEXT PRIMARY KEY, "
                    + "niveau TEXT NOT NULL)");
            ordre.execute("CREATE TABLE IF NOT EXISTS matiere ("
                    + "nom TEXT PRIMARY KEY, "
                    + "description TEXT NOT NULL)");
            ordre.execute("CREATE TABLE IF NOT EXISTS contenu ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "type TEXT NOT NULL, "
                    + "titre TEXT NOT NULL, "
                    + "texte TEXT NOT NULL, "
                    + "niveau TEXT NOT NULL, "
                    + "matiere TEXT NOT NULL, "
                    + "mots_cles TEXT, "
                    + "UNIQUE (type, matiere, titre))");
            ordre.execute("CREATE TABLE IF NOT EXISTS resultat ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "etudiant TEXT NOT NULL, "
                    + "matiere TEXT NOT NULL, "
                    + "lecon TEXT NOT NULL, "
                    + "score INTEGER NOT NULL, "
                    + "nombre_questions INTEGER NOT NULL, "
                    + "nombre_non_repondues INTEGER NOT NULL, "
                    + "date_quiz TEXT NOT NULL)");
        }
    }
}
