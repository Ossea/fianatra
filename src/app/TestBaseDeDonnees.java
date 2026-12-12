package app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import data.BaseDeDonnees;
import data.ContenuDao;
import data.ErreurBaseDeDonnees;
import data.EtudiantDao;
import data.MatiereDao;
import data.ResultatDao;
import model.Contenu;
import model.Cours;
import model.Etudiant;
import model.FicheRevision;
import model.Matiere;
import model.Resultat;
import service.ContenuService;
import service.MatiereService;
import service.ResultatService;
import service.UtilisateurService;

/**
 * Programme de test du Jour 10 : la sauvegarde dans la base SQLite.
 * Il simule deux lancements successifs de l'application sur une base de TEST
 * (donnees/test_fianatra.db, supprimée à la fin) : la vraie base n'est pas touchée.
 * Il exige que le pilote SQLite soit dans le dossier lib.
 * On peut supprimer ce fichier plus tard. Lancez-le avec Run As > Java Application.
 */
public class TestBaseDeDonnees {

    private static final String FICHIER_TEST = "donnees/test_fianatra.db";
    private static int echecs = 0;

    public static void main(String[] args) throws IOException {
        Files.deleteIfExists(Path.of(FICHIER_TEST));

        // ===== PREMIER LANCEMENT : on crée des données =====
        System.out.println("--- Premier lancement ---");
        BaseDeDonnees base = new BaseDeDonnees(FICHIER_TEST);
        try {
            base.ouvrir();
        } catch (ErreurBaseDeDonnees e) {
            System.out.println("Test impossible : " + e.getMessage());
            System.exit(2);   // code 2 : test ignoré faute de pilote
        }

        UtilisateurService utilisateurs = new UtilisateurService();
        MatiereService matieres = new MatiereService();
        ContenuService contenus = new ContenuService();
        ResultatService resultats = new ResultatService();
        new DonneesDeDepart().charger(matieres, contenus);   // données fournies : jamais sauvegardées
        branchement(base, utilisateurs, matieres, contenus, resultats);

        Etudiant rado = utilisateurs.ajouterEtudiant("Rado");
        Etudiant lala = utilisateurs.ajouterEtudiant("Lala");
        // Des noms "difficiles" : apostrophe, accents, point-virgule et une tentative d'attaque SQL
        String nomDifficile = "N'Diaye Éloïse; DROP TABLE etudiant;--";
        utilisateurs.ajouterEtudiant(nomDifficile);
        matieres.ajouter(new Matiere("SVT", "Sciences de la vie et de la Terre"));
        Matiere svt = matieres.trouverParNom("SVT");
        Cours cellule = new Cours("La cellule", "La cellule est l'unité de base du vivant.\n"
                + "Citation : \"l'être vivant\" ; accents : é è à ç ; symboles : ² × → ≈", "3ème", svt);
        contenus.ajouter(cellule);
        contenus.ajouter(new FicheRevision("La cellule", "Unité de base du vivant.", "3ème", svt, "cellule, noyau"));

        Matiere maths = matieres.trouverParNom("Mathématiques");
        Cours thales = contenus.trouverCours(maths, "Le théorème de Thalès et sa réciproque");
        resultats.enregistrer(new Resultat(rado, thales, 3, 4, 1));
        resultats.enregistrer(new Resultat(rado, cellule, 2, 2, 0));
        resultats.enregistrer(new Resultat(lala, thales, 4, 4, 0));

        try {
            utilisateurs.ajouterEtudiant("rado");   // même nom : refusé
            verifier("un nom déjà pris est refusé", false);
        } catch (IllegalArgumentException e) {
            verifier("un nom déjà pris est refusé", true);
        }
        base.fermer();
        System.out.println("Base fermée : on simule la fermeture de l'application.");

        // ===== SECOND LANCEMENT : on relit tout =====
        System.out.println();
        System.out.println("--- Second lancement ---");
        base = new BaseDeDonnees(FICHIER_TEST);
        base.ouvrir();
        utilisateurs = new UtilisateurService();
        matieres = new MatiereService();
        contenus = new ContenuService();
        resultats = new ResultatService();
        new DonneesDeDepart().charger(matieres, contenus);
        branchement(base, utilisateurs, matieres, contenus, resultats);
        matieres.chargerDepuisBase();
        contenus.chargerDepuisBase(matieres);
        utilisateurs.chargerDepuisBase();
        resultats.chargerDepuisBase(utilisateurs, matieres, contenus);

        verifier("3 profils retrouvés (dont un nom difficile)", utilisateurs.getNombreEtudiants() == 3);
        verifier("le nom difficile est retrouvé tel quel, la table existe toujours",
                utilisateurs.trouverParNom("N'Diaye Éloïse; DROP TABLE etudiant;--") != null);
        verifier("le profil Rado est retrouvé", utilisateurs.trouverParNom("Rado") != null);
        verifier("7 matières (6 fournies + SVT, sans doublon)", matieres.getNombreMatieres() == 7);
        verifier("la matière SVT est retrouvée", matieres.trouverParNom("SVT") != null);

        svt = matieres.trouverParNom("SVT");
        Cours celluleRelue = contenus.trouverCours(svt, "La cellule");
        verifier("le cours « La cellule » est retrouvé", celluleRelue != null);
        ArrayList<Contenu> deSvt = contenus.getContenusParMatiere(svt);
        verifier("2 contenus en SVT (cours + fiche)", deSvt.size() == 2);
        boolean motsCles = false;
        for (int i = 0; i < deSvt.size(); i++) {
            if (deSvt.get(i) instanceof FicheRevision) {
                motsCles = "cellule, noyau".equals(((FicheRevision) deSvt.get(i)).getMotsCles());
            }
        }
        verifier("les mots-clés de la fiche sont conservés", motsCles);
        verifier("le texte avec guillemets, retours à la ligne et symboles est conservé",
                celluleRelue != null && celluleRelue.getContenu().contains("\"l'être vivant\"")
                        && celluleRelue.getContenu().contains("é è à ç ; symboles : ² × → ≈")
                        && celluleRelue.getContenu().contains("\n"));
        verifier("les leçons fournies ne sont pas dupliquées",
                contenus.getCoursParMatiere(matieres.trouverParNom("Mathématiques")).size() == 2);

        verifier("3 résultats retrouvés", resultats.getNombreResultats() == 3);
        rado = utilisateurs.trouverParNom("Rado");
        ArrayList<Resultat> deRado = resultats.getResultatsParEtudiant(rado);
        verifier("2 résultats pour Rado", deRado.size() == 2);
        verifier("le premier résultat de Rado : 3 / 4, 1 sans réponse",
                deRado.get(0).getScore() == 3 && deRado.get(0).getNombreQuestions() == 4
                        && deRado.get(0).getNombreNonRepondues() == 1);
        verifier("la leçon du résultat est retrouvée",
                deRado.get(0).getLecon().getTitre().equals("Le théorème de Thalès et sa réciproque"));
        verifier("la date est conservée", deRado.get(0).getDate().getYear() >= 2026);

        double[] moyennes = resultats.calculerMoyennes(rado, matieres.getMatieres());
        double moyenneMaths = moyennes[0];   // Mathématiques est la première matière
        verifier("progression : moyenne de Rado en maths = 75 %", Math.round(moyenneMaths) == 75);
        verifier("progression : aucun quiz en Français", moyennes[1] < 0);

        // On enregistre un nouveau résultat, qui s'ajoute à l'historique
        resultats.enregistrer(new Resultat(rado, thales == null ? celluleRelue : celluleRelue, 1, 2, 0));
        base.fermer();

        base = new BaseDeDonnees(FICHIER_TEST);
        base.ouvrir();
        utilisateurs = new UtilisateurService();
        matieres = new MatiereService();
        contenus = new ContenuService();
        resultats = new ResultatService();
        new DonneesDeDepart().charger(matieres, contenus);
        branchement(base, utilisateurs, matieres, contenus, resultats);
        matieres.chargerDepuisBase();
        contenus.chargerDepuisBase(matieres);
        utilisateurs.chargerDepuisBase();
        resultats.chargerDepuisBase(utilisateurs, matieres, contenus);
        verifier("après un 3ème lancement : 4 résultats", resultats.getNombreResultats() == 4);
        base.fermer();

        Files.deleteIfExists(Path.of(FICHIER_TEST));
        System.out.println();
        if (echecs == 0) {
            System.out.println("=== TOUS LES TESTS DE LA BASE DE DONNÉES SONT RÉUSSIS ===");
        } else {
            System.out.println("=== " + echecs + " TEST(S) EN ÉCHEC ===");
        }
        System.exit(echecs == 0 ? 0 : 1);
    }

    // Branche les quatre services sur la base de données
    private static void branchement(BaseDeDonnees base, UtilisateurService utilisateurs,
                                    MatiereService matieres, ContenuService contenus,
                                    ResultatService resultats) {
        utilisateurs.utiliserDao(new EtudiantDao(base));
        matieres.utiliserDao(new MatiereDao(base));
        contenus.utiliserDao(new ContenuDao(base));
        resultats.utiliserDao(new ResultatDao(base));
    }

    private static void verifier(String libelle, boolean condition) {
        if (condition) {
            System.out.println("OK     : " + libelle);
        } else {
            System.out.println("ÉCHEC  : " + libelle);
            echecs++;
        }
    }
}
