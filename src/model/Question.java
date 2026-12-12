package model;

import java.util.ArrayList;

/**
 * Une question à choix multiples d'un quiz.
 * Elle contient l'énoncé, les propositions de réponse, la position de la bonne réponse
 * et une courte explication affichée à la correction.
 * Chaque question appartient à UNE leçon (un Cours) : la matière et le niveau
 * de la question sont ceux de sa leçon.
 */
public class Question {

    private static final int MIN_PROPOSITIONS = 2;
    private static final int MAX_PROPOSITIONS = 6;

    private String enonce;
    private ArrayList<String> propositions = new ArrayList<>();
    private int indexBonneReponse;   // position de la bonne réponse : 0 = première proposition
    private String explication;
    private Cours lecon;

    public Question(String enonce, String[] propositions, int indexBonneReponse,
                    String explication, Cours lecon) {
        setEnonce(enonce);
        setPropositions(propositions);
        setIndexBonneReponse(indexBonneReponse);
        setExplication(explication);
        setLecon(lecon);
    }

    // ----- Getters -----
    public String getEnonce() {
        return enonce;
    }

    // Renvoie une COPIE : l'extérieur ne peut pas modifier la liste de la question
    public ArrayList<String> getPropositions() {
        return new ArrayList<>(propositions);
    }

    public int getNombrePropositions() {
        return propositions.size();
    }

    public int getIndexBonneReponse() {
        return indexBonneReponse;
    }

    // Le texte de la bonne réponse
    public String getBonneReponse() {
        return propositions.get(indexBonneReponse);
    }

    public String getExplication() {
        return explication;
    }

    public Cours getLecon() {
        return lecon;
    }

    // La matière et le niveau sont ceux de la leçon
    public Matiere getMatiere() {
        return lecon.getMatiere();
    }

    public String getNiveau() {
        return lecon.getNiveau();
    }

    // ----- Setters (avec contrôles) -----
    public void setEnonce(String enonce) {
        if (enonce == null || enonce.trim().isEmpty()) {
            throw new IllegalArgumentException("L'énoncé de la question ne peut pas être vide.");
        }
        this.enonce = enonce.trim();
    }

    // Remplace toutes les propositions. Si une règle n'est pas respectée,
    // l'ancienne liste est conservée (on ne modifie rien).
    public void setPropositions(String[] nouvelles) {
        if (nouvelles == null || nouvelles.length < MIN_PROPOSITIONS
                || nouvelles.length > MAX_PROPOSITIONS) {
            throw new IllegalArgumentException("Une question doit avoir entre "
                    + MIN_PROPOSITIONS + " et " + MAX_PROPOSITIONS + " propositions.");
        }
        ArrayList<String> copie = new ArrayList<>();
        for (int i = 0; i < nouvelles.length; i++) {
            if (nouvelles[i] == null || nouvelles[i].trim().isEmpty()) {
                throw new IllegalArgumentException("Une proposition ne peut pas être vide.");
            }
            copie.add(nouvelles[i].trim());
        }
        this.propositions = copie;
        // La bonne réponse doit rester dans la nouvelle liste
        if (indexBonneReponse >= propositions.size()) {
            indexBonneReponse = 0;
        }
    }

    public void setIndexBonneReponse(int indexBonneReponse) {
        if (indexBonneReponse < 0 || indexBonneReponse >= propositions.size()) {
            throw new IllegalArgumentException("La bonne réponse doit être l'une des propositions.");
        }
        this.indexBonneReponse = indexBonneReponse;
    }

    public void setExplication(String explication) {
        if (explication == null || explication.trim().isEmpty()) {
            throw new IllegalArgumentException("Une question doit avoir une explication.");
        }
        this.explication = explication.trim();
    }

    public void setLecon(Cours lecon) {
        if (lecon == null) {
            throw new IllegalArgumentException("Une question doit appartenir à une leçon.");
        }
        this.lecon = lecon;
    }

    // ----- Méthodes -----

    // Vrai si la proposition choisie (sa position) est la bonne
    public boolean estCorrecte(int indexChoisi) {
        return indexChoisi == indexBonneReponse;
    }

    // Vrai si cette question appartient à la leçon donnée (même matière et même titre)
    public boolean appartientA(Cours autreLecon) {
        if (autreLecon == null) {
            return false;
        }
        boolean memeMatiere = lecon.getMatiere().getNom()
                .equalsIgnoreCase(autreLecon.getMatiere().getNom());
        boolean memeTitre = lecon.getTitre().equalsIgnoreCase(autreLecon.getTitre());
        return memeMatiere && memeTitre;
    }

    public String resume() {
        return "[" + lecon.getMatiere().getNom() + " - " + lecon.getTitre() + "] " + enonce;
    }
}
