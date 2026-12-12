package ui;

import java.awt.BorderLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;

import model.Contenu;
import model.Cours;

/**
 * Lecture d'un cours ou d'une fiche de révision.
 * Après un cours, un seul chemin mène plus loin : le quiz de la leçon, qui est obligatoire.
 */
public class EcranLecture extends JPanel {

    private static final long serialVersionUID = 1L;

    private JTextPane zoneTexte = new JTextPane();

    public EcranLecture(ContexteApplication contexte, PanneauPrincipal panneau, Contenu contenu) {
        setBackground(Theme.FOND);
        setLayout(new BorderLayout(0, 16));
        setBorder(Theme.marge(26, 36, 26, 36));

        String type = (contenu instanceof Cours) ? "Cours" : "Fiche de révision";
        add(new EnteteEcran("← Retour aux leçons", () -> panneau.afficherLecons(contenu.getMatiere()),
                contenu.getTitre(), contenu.getMatiere().getNom() + " · " + type + " · " + contenu.getNiveau()),
                BorderLayout.NORTH);

        // Le texte, mis en forme : titres en bleu, sous-titres en gras
        zoneTexte.setEditable(false);
        zoneTexte.setBackground(Theme.BLANC);
        zoneTexte.setMargin(new Insets(20, 28, 20, 28));
        remplir(contenu.getContenu());
        JScrollPane defilement = new JScrollPane(zoneTexte);
        defilement.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));
        add(defilement, BorderLayout.CENTER);

        // En bas : pour un cours, le quiz de la leçon
        if (contenu instanceof Cours) {
            Cours lecon = (Cours) contenu;
            int questions = contexte.getQuestions().getNombreQuestionsParLecon(lecon);
            JPanel bas = new JPanel(new BorderLayout(16, 0));
            bas.setOpaque(false);
            if (questions > 0) {
                bas.add(Theme.sousTitre("Le quiz de cette leçon est obligatoire : " + questions
                        + " question" + (questions > 1 ? "s" : "") + ", chronométrées."), BorderLayout.CENTER);
                BoutonModerne boutonQuiz = new BoutonModerne("J'ai terminé la leçon : commencer le quiz",
                        BoutonModerne.PRIMAIRE);
                boutonQuiz.addActionListener(e -> panneau.lancerQuiz(lecon));
                bas.add(boutonQuiz, BorderLayout.EAST);
            } else {
                bas.add(Theme.sousTitre("Il n'y a pas encore de quiz pour cette leçon."), BorderLayout.CENTER);
            }
            add(bas, BorderLayout.SOUTH);
        }
    }

    // Écrit le texte ligne par ligne, avec un style selon le type de ligne
    private void remplir(String texte) {
        String[] lignes = texte.split("\n", -1);
        for (int i = 0; i < lignes.length; i++) {
            String ligne = lignes[i];
            if (estTitre(ligne)) {
                Theme.inserer(zoneTexte, ligne + "\n", Theme.style(true, false, Theme.BLEU, 20));
            } else if (estSousTitre(ligne)) {
                Theme.inserer(zoneTexte, ligne + "\n", Theme.style(true, false, Theme.TEXTE, 17));
            } else {
                Theme.inserer(zoneTexte, ligne + "\n", Theme.style(false, false, Theme.TEXTE, 17));
            }
        }
        Theme.interligne(zoneTexte);
        zoneTexte.setCaretPosition(0);   // on démarre en haut du texte
    }

    // Un titre : "1. Résumer une série", "2.1 Les cas", ou un mot en majuscules ; il ne finit pas par un point
    private boolean estTitre(String ligne) {
        String t = ligne.trim();
        if (t.isEmpty() || t.length() > 90 || t.endsWith(".") || t.endsWith(":")) {
            return false;
        }
        boolean numerote = t.matches("^\\d+(\\.\\d+)*\\.?\\s+\\S.*");
        boolean majuscules = t.length() > 3 && t.equals(t.toUpperCase()) && t.matches(".*\\p{L}.*");
        return numerote || majuscules;
    }

    // Un sous-titre : "a) Le présent"
    private boolean estSousTitre(String ligne) {
        return ligne.trim().matches("^[a-e]\\)\\s.{1,60}$");
    }
}
