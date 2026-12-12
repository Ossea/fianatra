package service;

import java.util.ArrayList;

import data.ResultatDao;
import model.Etudiant;
import model.Matiere;
import model.Quiz;
import model.Resultat;

/**
 * Crée, garde et analyse les résultats des quiz (l'historique).
 * Si une base de données est branchée, les résultats sont aussi enregistrés sur disque
 * et relus au prochain lancement : l'historique est conservé.
 */
public class ResultatService {

    private ArrayList<Resultat> resultats = new ArrayList<>();
    private ResultatDao dao;   // null = pas de sauvegarde sur disque

    // ----- Sauvegarde -----

    // Branche la sauvegarde dans la base de données
    public void utiliserDao(ResultatDao dao) {
        this.dao = dao;
    }

    public boolean estSauvegardeActive() {
        return dao != null;
    }

    // Relit les résultats enregistrés (sans les sauvegarder une seconde fois)
    public void chargerDepuisBase(UtilisateurService utilisateurs, MatiereService matieres,
                                  ContenuService contenus) {
        if (dao == null) {
            return;
        }
        resultats.addAll(dao.lireTous(utilisateurs, matieres, contenus));
    }

    // ----- Création et enregistrement des résultats -----

    // Calcule le résultat d'un quiz TERMINÉ, sans l'enregistrer
    public Resultat creerResultat(Etudiant etudiant, Quiz quiz) {
        if (etudiant == null) {
            throw new IllegalArgumentException("Il faut un étudiant pour enregistrer un résultat.");
        }
        if (quiz == null) {
            throw new IllegalArgumentException("Il faut un quiz pour calculer un résultat.");
        }
        if (!quiz.estTermine()) {
            throw new IllegalStateException(
                    "Le quiz n'est pas terminé : le résultat ne peut pas encore être calculé.");
        }
        return new Resultat(etudiant, quiz.getLecon(), quiz.calculerScore(),
                quiz.getNombreQuestions(), quiz.getNombreNonRepondues());
    }

    // Enregistre un résultat (en mémoire, et dans la base si elle est branchée)
    public void enregistrer(Resultat resultat) {
        if (resultat == null) {
            throw new IllegalArgumentException("Le résultat à enregistrer est absent.");
        }
        if (dao != null) {
            dao.enregistrer(resultat);   // d'abord la sauvegarde : si elle échoue, rien n'est ajouté
        }
        resultats.add(resultat);
    }

    // Raccourci : calcule le résultat d'un quiz terminé, l'enregistre et le renvoie
    public Resultat enregistrer(Etudiant etudiant, Quiz quiz) {
        Resultat resultat = creerResultat(etudiant, quiz);
        enregistrer(resultat);
        return resultat;
    }

    // ----- Historique et progression -----

    // Les résultats d'un étudiant (copie de la liste), du plus ancien au plus récent
    public ArrayList<Resultat> getResultatsParEtudiant(Etudiant etudiant) {
        ArrayList<Resultat> liste = new ArrayList<>();
        if (etudiant == null) {
            return liste;
        }
        for (int i = 0; i < resultats.size(); i++) {
            Resultat courant = resultats.get(i);
            if (!courant.getEtudiant().getNom().equalsIgnoreCase(etudiant.getNom())) {
                continue;   // résultat d'un autre étudiant : on passe au suivant
            }
            liste.add(courant);
        }
        return liste;
    }

    // Nombre de quiz faits par un étudiant dans une matière
    public int compterResultats(Etudiant etudiant, Matiere matiere) {
        ArrayList<Resultat> siens = getResultatsParEtudiant(etudiant);
        int total = 0;
        for (int i = 0; i < siens.size(); i++) {
            if (siens.get(i).getMatiere().getNom().equalsIgnoreCase(matiere.getNom())) {
                total++;
            }
        }
        return total;
    }

    // Progression : pour CHAQUE matière, la moyenne (en %) des quiz de l'étudiant.
    // Le tableau renvoyé suit l'ordre de la liste des matières ; la valeur -1 signifie
    // « aucun quiz dans cette matière ». Deux boucles imbriquées : matières, puis résultats.
    public double[] calculerMoyennes(Etudiant etudiant, ArrayList<Matiere> matieres) {
        ArrayList<Resultat> siens = getResultatsParEtudiant(etudiant);
        double[] moyennes = new double[matieres.size()];
        for (int m = 0; m < matieres.size(); m++) {
            double total = 0;
            int nombre = 0;
            for (int r = 0; r < siens.size(); r++) {
                if (siens.get(r).getMatiere().getNom().equalsIgnoreCase(matieres.get(m).getNom())) {
                    total += siens.get(r).getPourcentage();
                    nombre++;
                }
            }
            if (nombre == 0) {
                moyennes[m] = -1;
            } else {
                moyennes[m] = total / nombre;
            }
        }
        return moyennes;
    }

    public int getNombreResultats() {
        return resultats.size();
    }
}
