package service;

import java.util.ArrayList;

import data.EtudiantDao;
import model.Etudiant;

/**
 * Gère la liste des étudiants : inscription, recherche, consultation.
 * Pour l'instant les données sont gardées en mémoire (elles seront
 * enregistrées dans SQLite au Jour 10).
 */
public class UtilisateurService {

    // Fianatra s'adresse aux élèves de 3ème qui préparent le BEPC
    private String niveauParDefaut = "3ème";

    private ArrayList<Etudiant> etudiants = new ArrayList<>();
    private EtudiantDao dao;   // null = pas de sauvegarde sur disque

    // Inscrit un nouvel étudiant ; refuse un nom déjà utilisé ou vide
    public Etudiant ajouterEtudiant(String nom) {
        if (trouverParNom(nom) != null) {
            throw new IllegalArgumentException("Un étudiant portant ce nom existe déjà.");
        }
        Etudiant nouveau = new Etudiant(nom, niveauParDefaut);   // refuse aussi un nom vide
        if (dao != null) {
            dao.enregistrer(nouveau);   // d'abord la sauvegarde : si elle échoue, rien n'est ajouté
        }
        etudiants.add(nouveau);
        return nouveau;
    }

    // Cherche un étudiant par son nom (sans tenir compte des majuscules).
    // Renvoie null s'il n'existe pas.
    // Branche la sauvegarde dans la base de données
    public void utiliserDao(EtudiantDao dao) {
        this.dao = dao;
    }

    // Relit les étudiants enregistrés (sans les sauvegarder une seconde fois)
    public void chargerDepuisBase() {
        if (dao == null) {
            return;
        }
        ArrayList<Etudiant> enregistres = dao.lireTous();
        for (int i = 0; i < enregistres.size(); i++) {
            if (trouverParNom(enregistres.get(i).getNom()) == null) {
                etudiants.add(enregistres.get(i));
            }
        }
    }

    public Etudiant trouverParNom(String nom) {
        if (nom == null) {
            return null;
        }
        Etudiant trouve = null;
        for (int i = 0; i < etudiants.size(); i++) {
            Etudiant courant = etudiants.get(i);
            if (courant.getNom().equalsIgnoreCase(nom.trim())) {
                trouve = courant;
                break;               // inutile de continuer à chercher
            }
        }
        return trouve;
    }

    // Renvoie une COPIE de la liste : l'extérieur ne peut pas modifier notre liste
    public ArrayList<Etudiant> getEtudiants() {
        return new ArrayList<>(etudiants);
    }

    public int getNombreEtudiants() {
        return etudiants.size();
    }
}
