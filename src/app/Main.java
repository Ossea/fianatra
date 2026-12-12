package app;

import data.BaseDeDonnees;
import data.ContenuDao;
import data.ErreurBaseDeDonnees;
import data.EtudiantDao;
import data.MatiereDao;
import data.ResultatDao;
import ui.ContexteApplication;
import ui.FenetrePrincipale;
import ui.Theme;
import service.ContenuService;
import service.MatiereService;
import service.QuestionService;
import service.QuizService;
import service.ResultatService;
import service.UtilisateurService;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;

/**
 * Point d'entrée de l'application Fianatra.
 * Il crée les services, charge les données de départ, ouvre la base de données
 * puis lance la fenêtre de l'application.
 * Avec l'argument  console  il lance à la place le menu en mode texte (outil de test).
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== Fianatra : préparation du BEPC (3ème) ===");

        UtilisateurService utilisateurs = new UtilisateurService();
        MatiereService matieres = new MatiereService();
        ContenuService contenus = new ContenuService();
        QuestionService questions = new QuestionService();
        QuizService quizService = new QuizService(questions);
        ResultatService resultats = new ResultatService();

        new DonneesDeDepart().charger(matieres, contenus);
        new QuestionsDeDepart().charger(questions, matieres, contenus);

        // La base de données : profils, résultats et contenus ajoutés sont conservés.
        // Si le pilote SQLite est absent, l'application fonctionne quand même, sans sauvegarde.
        BaseDeDonnees base = ouvrirBase();
        if (base != null) {
            utilisateurs.utiliserDao(new EtudiantDao(base));
            matieres.utiliserDao(new MatiereDao(base));
            contenus.utiliserDao(new ContenuDao(base));
            resultats.utiliserDao(new ResultatDao(base));
            try {
                // Les données fournies sont déjà chargées : on ajoute celles de l'utilisateur
                matieres.chargerDepuisBase();
                contenus.chargerDepuisBase(matieres);
                utilisateurs.chargerDepuisBase();
                resultats.chargerDepuisBase(utilisateurs, matieres, contenus);
                System.out.println("Données enregistrées chargées : " + utilisateurs.getNombreEtudiants()
                        + " profil(s), " + resultats.getNombreResultats() + " résultat(s).");
            } catch (ErreurBaseDeDonnees e) {
                System.out.println("ATTENTION : " + e.getMessage());
            }
        }

        boolean modeConsole = args.length > 0 && args[0].equalsIgnoreCase("console");
        if (modeConsole) {
            MenuConsole menu = new MenuConsole(utilisateurs, matieres, contenus, questions, quizService, resultats);
            menu.lancer();
            if (base != null) {
                base.fermer();   // referme proprement la base en quittant
            }
            return;
        }

        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Aucun écran disponible : lancez  java app.Main console  pour le mode texte.");
            if (base != null) {
                base.fermer();
            }
            return;
        }

        // L'interface graphique. Tout ce qui touche aux fenêtres doit se faire dans le "fil" de Swing :
        // SwingUtilities.invokeLater demande à Swing d'exécuter ce bloc de code à son tour.
        ContexteApplication contexte = new ContexteApplication(utilisateurs, matieres, contenus,
                questions, quizService, resultats);
        SwingUtilities.invokeLater(() -> {
            Theme.appliquerStyleGlobal();
            FenetrePrincipale fenetre = new FenetrePrincipale(contexte, () -> {
                if (base != null) {
                    base.fermer();   // referme proprement la base quand on ferme la fenêtre
                }
            });
            fenetre.setVisible(true);
        });
    }

    // Ouvre la base de données ; renvoie null (avec un message) si c'est impossible
    private static BaseDeDonnees ouvrirBase() {
        BaseDeDonnees base = new BaseDeDonnees(BaseDeDonnees.FICHIER_PAR_DEFAUT);
        try {
            base.ouvrir();
            System.out.println("Base de données : " + base.getChemin());
            return base;
        } catch (ErreurBaseDeDonnees e) {
            System.out.println("ATTENTION : " + e.getMessage());
            System.out.println("L'application fonctionne, mais VOS DONNÉES NE SERONT PAS SAUVEGARDÉES.");
            return null;
        }
    }
}
