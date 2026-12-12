package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.util.ArrayList;

import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;

import model.Question;
import model.Quiz;
import model.Resultat;

/**
 * Le résultat final d'un quiz : le score, puis la correction détaillée de TOUTES les questions
 * (verdict, bonne réponse et explication). Elle n'apparaît qu'une fois le quiz terminé.
 */
public class EcranResultat extends JPanel {

    private static final long serialVersionUID = 1L;

    public EcranResultat(ContexteApplication contexte, PanneauPrincipal panneau, Quiz quiz,
                         Resultat resultat, String statutSauvegarde) {
        setBackground(Theme.FOND);
        setLayout(new BorderLayout(0, 16));
        setBorder(Theme.marge(26, 36, 26, 36));

        add(new EnteteEcran(null, null, "Résultat du quiz", quiz.getLecon().getTitre()),
                BorderLayout.NORTH);

        // À gauche : le score. À droite : la correction détaillée, sur toute la hauteur disponible
        JPanel colonneScore = new JPanel(new BorderLayout());
        colonneScore.setOpaque(false);
        colonneScore.add(construireScore(resultat, statutSauvegarde), BorderLayout.NORTH);

        JTextPane corrections = new JTextPane();
        corrections.setEditable(false);
        corrections.setBackground(Theme.BLANC);
        corrections.setMargin(new Insets(18, 26, 18, 26));
        remplirCorrections(corrections, quiz);
        JScrollPane defilement = new JScrollPane(corrections);
        defilement.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));

        JPanel colonneCorrection = new JPanel(new BorderLayout(0, 8));
        colonneCorrection.setOpaque(false);
        colonneCorrection.add(Theme.etiquette("Correction détaillée", Font.BOLD, 20, Theme.BLEU_FONCE),
                BorderLayout.NORTH);
        colonneCorrection.add(defilement, BorderLayout.CENTER);

        JPanel centre = new JPanel(new BorderLayout(22, 0));
        centre.setOpaque(false);
        centre.add(colonneScore, BorderLayout.WEST);
        centre.add(colonneCorrection, BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);

        // Bas : où aller ensuite
        BoutonModerne refaire = new BoutonModerne("Refaire le quiz", BoutonModerne.SECONDAIRE);
        refaire.addActionListener(e -> panneau.lancerQuiz(quiz.getLecon()));
        BoutonModerne retourLecons = new BoutonModerne("Retour aux leçons", BoutonModerne.SECONDAIRE);
        retourLecons.addActionListener(e -> panneau.afficherLecons(quiz.getMatiere()));
        BoutonModerne accueil = new BoutonModerne("Accueil", BoutonModerne.PRIMAIRE);
        accueil.addActionListener(e -> panneau.afficherAccueil());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        bas.setOpaque(false);
        bas.add(refaire);
        bas.add(retourLecons);
        bas.add(accueil);
        add(bas, BorderLayout.SOUTH);
    }

    // La carte du score : le résultat en grand, puis le détail
    private JPanel construireScore(Resultat resultat, String statutSauvegarde) {
        JPanel carte = new JPanel();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBackground(Theme.BLANC);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDURE), Theme.marge(18, 24, 18, 24)));
        carte.setPreferredSize(new Dimension(290, 250));

        alignerGauche(carte, Theme.etiquette(resultat.getScore() + " / " + resultat.getNombreQuestions(),
                Font.BOLD, 44, Theme.BLEU));
        alignerGauche(carte, Theme.etiquette(Math.round(resultat.getPourcentage()) + " %",
                Font.BOLD, 22, Theme.TEXTE_DISCRET));
        carte.add(Box.createVerticalStrut(14));
        alignerGauche(carte, Theme.etiquette("Bonnes réponses : " + resultat.getScore(),
                Font.BOLD, 16, Theme.VERT));
        alignerGauche(carte, Theme.etiquette("Mauvaises réponses : " + resultat.getNombreMauvaises(),
                Font.BOLD, 16, Theme.ROUGE));
        alignerGauche(carte, Theme.etiquette("Sans réponse : " + resultat.getNombreNonRepondues(),
                Font.BOLD, 16, Theme.ORANGE));
        carte.add(Box.createVerticalStrut(12));
        // Le statut peut être long : il passe à la ligne dans la largeur de la carte (240 pixels)
        JTextArea statut = Theme.zoneTexte(13, Font.ITALIC, Theme.TEXTE_DISCRET);
        statut.setText(statutSauvegarde);
        statut.setSize(new Dimension(240, 1));                 // on fixe la largeur...
        Dimension taille = new Dimension(240, statut.getPreferredSize().height);   // ...pour calculer la hauteur
        statut.setPreferredSize(taille);
        statut.setMaximumSize(taille);
        alignerGauche(carte, statut);
        return carte;
    }

    private void alignerGauche(JPanel carte, JComponent composant) {
        composant.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        carte.add(composant);
    }

    // Écrit, pour chaque question : l'énoncé, le verdict, la bonne réponse et l'explication
    private void remplirCorrections(JTextPane zone, Quiz quiz) {
        for (int i = 0; i < quiz.getNombreQuestions(); i++) {
            Question question = quiz.getQuestion(i);
            ArrayList<String> propositions = question.getPropositions();

            Theme.inserer(zone, "Question " + (i + 1) + " / " + quiz.getNombreQuestions() + "\n",
                    Theme.style(true, false, Theme.TEXTE_DISCRET, 14));
            Theme.inserer(zone, question.getEnonce() + "\n", Theme.style(true, false, Theme.TEXTE, 17));

            if (quiz.estNonRepondue(i)) {
                Theme.inserer(zone, "Vous n'avez pas répondu à cette question.\n",
                        Theme.style(true, false, Theme.ORANGE, 16));
            } else if (quiz.estBonneReponse(i)) {
                Theme.inserer(zone, "Bonne réponse !\n", Theme.style(true, false, Theme.VERT, 16));
            } else {
                int validee = quiz.getReponse(i);
                Theme.inserer(zone, "Mauvaise réponse.\n", Theme.style(true, false, Theme.ROUGE, 16));
                Theme.inserer(zone, "Votre réponse : ", Theme.style(true, false, Theme.TEXTE, 16));
                Theme.inserer(zone, (validee + 1) + ". " + propositions.get(validee) + "\n",
                        Theme.style(false, false, Theme.TEXTE, 16));
            }
            Theme.inserer(zone, "La bonne réponse : ", Theme.style(true, false, Theme.TEXTE, 16));
            Theme.inserer(zone, (question.getIndexBonneReponse() + 1) + ". " + question.getBonneReponse() + "\n",
                    Theme.style(false, false, Theme.TEXTE, 16));
            Theme.inserer(zone, "Explication : ", Theme.style(true, false, Theme.BLEU_FONCE, 16));
            Theme.inserer(zone, question.getExplication() + "\n\n",
                    Theme.style(false, true, Theme.TEXTE, 16));
        }
        Theme.interligne(zone);
        zone.setCaretPosition(0);
    }
}
