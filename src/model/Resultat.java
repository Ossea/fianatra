package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Le résultat d'un étudiant à un quiz : sa leçon, son score, la date.
 * Un Resultat est créé à la fin d'un quiz et ne change plus ensuite : il n'a donc
 * pas de setters (on le lit, on ne le modifie pas).
 * LocalDateTime est la classe de Java qui représente une date et une heure.
 */
public class Resultat {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Etudiant etudiant;
    private Cours lecon;
    private int score;                 // nombre de bonnes réponses
    private int nombreQuestions;
    private int nombreNonRepondues;
    private LocalDateTime date;

    // Résultat daté d'aujourd'hui (le cas normal, à la fin d'un quiz)
    public Resultat(Etudiant etudiant, Cours lecon, int score, int nombreQuestions,
                    int nombreNonRepondues) {
        this(etudiant, lecon, score, nombreQuestions, nombreNonRepondues, LocalDateTime.now());
    }

    // Résultat avec une date donnée (servira à relire les résultats enregistrés au Jour 10)
    public Resultat(Etudiant etudiant, Cours lecon, int score, int nombreQuestions,
                    int nombreNonRepondues, LocalDateTime date) {
        if (etudiant == null) {
            throw new IllegalArgumentException("Un résultat doit appartenir à un étudiant.");
        }
        if (lecon == null) {
            throw new IllegalArgumentException("Un résultat doit porter sur une leçon.");
        }
        if (nombreQuestions < 1) {
            throw new IllegalArgumentException("Un résultat doit porter sur au moins une question.");
        }
        if (score < 0 || nombreNonRepondues < 0 || score + nombreNonRepondues > nombreQuestions) {
            throw new IllegalArgumentException("Le score et le nombre de questions sans réponse sont incohérents.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Un résultat doit avoir une date.");
        }
        this.etudiant = etudiant;
        this.lecon = lecon;
        this.score = score;
        this.nombreQuestions = nombreQuestions;
        this.nombreNonRepondues = nombreNonRepondues;
        this.date = date;
    }

    // ----- Getters -----
    public Etudiant getEtudiant() {
        return etudiant;
    }

    public Cours getLecon() {
        return lecon;
    }

    public Matiere getMatiere() {
        return lecon.getMatiere();
    }

    public int getScore() {
        return score;
    }

    public int getNombreQuestions() {
        return nombreQuestions;
    }

    public int getNombreNonRepondues() {
        return nombreNonRepondues;
    }

    public LocalDateTime getDate() {
        return date;
    }

    // ----- Calculs -----

    // Questions auxquelles l'étudiant a répondu faux
    public int getNombreMauvaises() {
        return nombreQuestions - score - nombreNonRepondues;
    }

    // Score en pourcentage (0 à 100)
    public double getPourcentage() {
        return score * 100.0 / nombreQuestions;
    }

    public String getDateTexte() {
        return date.format(FORMAT_DATE);
    }

    public String resume() {
        return getDateTexte() + " | " + lecon.getMatiere().getNom() + " | " + lecon.getTitre()
                + " | " + score + " / " + nombreQuestions
                + " (" + Math.round(getPourcentage()) + " %)";
    }
}
