package service;

import java.util.ArrayList;

import data.MatiereDao;
import model.Matiere;

/**
 * Gère la liste des matières : ajout, recherche, consultation.
 * Données gardées en mémoire pour l'instant (SQLite au Jour 10).
 */
public class MatiereService {

    private ArrayList<Matiere> matieres = new ArrayList<>();
    private MatiereDao dao;   // null = pas de sauvegarde sur disque

    // Ajoute une matière ; refuse une matière absente ou un nom déjà utilisé
    public void ajouter(Matiere matiere) {
        if (matiere == null) {
            throw new IllegalArgumentException("La matière à ajouter est absente.");
        }
        if (trouverParNom(matiere.getNom()) != null) {
            throw new IllegalArgumentException("Cette matière existe déjà : " + matiere.getNom());
        }
        if (dao != null) {
            dao.enregistrer(matiere);   // d'abord la sauvegarde : si elle échoue, rien n'est ajouté
        }
        matieres.add(matiere);
    }

    // Cherche une matière par son nom ; renvoie null si elle n'existe pas
    // Branche la sauvegarde dans la base de données
    public void utiliserDao(MatiereDao dao) {
        this.dao = dao;
    }

    // Relit les matières enregistrées (sans les sauvegarder une seconde fois)
    public void chargerDepuisBase() {
        if (dao == null) {
            return;
        }
        ArrayList<Matiere> enregistrees = dao.lireToutes();
        for (int i = 0; i < enregistrees.size(); i++) {
            if (trouverParNom(enregistrees.get(i).getNom()) == null) {
                matieres.add(enregistrees.get(i));
            }
        }
    }

    public Matiere trouverParNom(String nom) {
        if (nom == null) {
            return null;
        }
        Matiere trouvee = null;
        for (int i = 0; i < matieres.size(); i++) {
            Matiere courante = matieres.get(i);
            if (courante.getNom().equalsIgnoreCase(nom.trim())) {
                trouvee = courante;
                break;
            }
        }
        return trouvee;
    }

    public ArrayList<Matiere> getMatieres() {
        return new ArrayList<>(matieres);
    }

    public int getNombreMatieres() {
        return matieres.size();
    }
}
