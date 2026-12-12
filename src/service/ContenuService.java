package service;

import java.util.ArrayList;

import data.ContenuDao;
import model.Contenu;
import model.Cours;
import model.Matiere;

/**
 * Gère les contenus pédagogiques (cours et fiches de révision) :
 * ajout, consultation, classement par matière et par niveau.
 * Données gardées en mémoire pour l'instant (SQLite au Jour 10).
 */
public class ContenuService {

    private ArrayList<Contenu> contenus = new ArrayList<>();
    private ContenuDao dao;   // null = pas de sauvegarde sur disque

    // Ajoute un cours ou une fiche. Refuse un contenu absent
    // ou un contenu du même type, de même titre, dans la même matière.
    public void ajouter(Contenu contenu) {
        if (contenu == null) {
            throw new IllegalArgumentException("Le contenu à ajouter est absent.");
        }
        if (existeDeja(contenu)) {
            throw new IllegalArgumentException(
                    "Ce contenu existe déjà dans la matière " + contenu.getMatiere().getNom() + ".");
        }
        if (dao != null) {
            dao.enregistrer(contenu);   // d'abord la sauvegarde : si elle échoue, rien n'est ajouté
        }
        contenus.add(contenu);
    }

    // Branche la sauvegarde dans la base de données
    public void utiliserDao(ContenuDao dao) {
        this.dao = dao;
    }

    // Relit les cours et fiches enregistrés (sans les sauvegarder une seconde fois)
    public void chargerDepuisBase(MatiereService matieres) {
        if (dao == null) {
            return;
        }
        ArrayList<Contenu> enregistres = dao.lireTous(matieres);
        for (int i = 0; i < enregistres.size(); i++) {
            if (!existeDeja(enregistres.get(i))) {
                contenus.add(enregistres.get(i));
            }
        }
    }

    // Vrai s'il existe déjà un contenu du même type, de même titre, dans la même matière
    private boolean existeDeja(Contenu contenu) {
        for (int i = 0; i < contenus.size(); i++) {
            Contenu existant = contenus.get(i);
            boolean memeType = existant.getType().equals(contenu.getType());
            boolean memeMatiere = existant.getMatiere().getNom()
                    .equalsIgnoreCase(contenu.getMatiere().getNom());
            boolean memeTitre = existant.getTitre().equalsIgnoreCase(contenu.getTitre());
            if (memeType && memeMatiere && memeTitre) {
                return true;
            }
        }
        return false;
    }

    // Tous les contenus d'une matière (tous niveaux confondus)
    public ArrayList<Contenu> getContenusParMatiere(Matiere matiere) {
        ArrayList<Contenu> resultat = new ArrayList<>();
        if (matiere == null) {
            return resultat;
        }
        for (int i = 0; i < contenus.size(); i++) {
            Contenu courant = contenus.get(i);
            if (!courant.getMatiere().getNom().equalsIgnoreCase(matiere.getNom())) {
                continue;            // ce contenu n'est pas de la bonne matière : on passe au suivant
            }
            resultat.add(courant);
        }
        return resultat;
    }

    // Les contenus d'une matière pour un niveau donné
    public ArrayList<Contenu> getContenusParMatiereEtNiveau(Matiere matiere, String niveau) {
        ArrayList<Contenu> resultat = new ArrayList<>();
        if (matiere == null || niveau == null) {
            return resultat;
        }
        for (int i = 0; i < contenus.size(); i++) {
            Contenu courant = contenus.get(i);
            if (!courant.getMatiere().getNom().equalsIgnoreCase(matiere.getNom())) {
                continue;
            }
            if (!courant.getNiveau().equalsIgnoreCase(niveau.trim())) {
                continue;
            }
            resultat.add(courant);
        }
        return resultat;
    }

    // Les leçons (cours) d'une matière, sans les fiches de révision.
    // « instanceof Cours » vérifie qu'un contenu est bien un cours ;
    // « (Cours) » permet ensuite de le traiter comme un Cours.
    public ArrayList<Cours> getCoursParMatiere(Matiere matiere) {
        ArrayList<Cours> resultat = new ArrayList<>();
        ArrayList<Contenu> deLaMatiere = getContenusParMatiere(matiere);
        for (int i = 0; i < deLaMatiere.size(); i++) {
            Contenu courant = deLaMatiere.get(i);
            if (courant instanceof Cours) {
                resultat.add((Cours) courant);
            }
        }
        return resultat;
    }

    // Cherche un cours par son titre dans une matière ; renvoie null s'il n'existe pas
    public Cours trouverCours(Matiere matiere, String titre) {
        if (titre == null) {
            return null;
        }
        ArrayList<Cours> cours = getCoursParMatiere(matiere);
        Cours trouve = null;
        for (int i = 0; i < cours.size(); i++) {
            if (cours.get(i).getTitre().equalsIgnoreCase(titre.trim())) {
                trouve = cours.get(i);
                break;
            }
        }
        return trouve;
    }

    public ArrayList<Contenu> getContenus() {
        return new ArrayList<>(contenus);
    }

    public int getNombreContenus() {
        return contenus.size();
    }
}
