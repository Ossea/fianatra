package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;

import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;

import model.Contenu;
import model.Cours;
import model.FicheRevision;
import model.Matiere;

/**
 * Les leçons d'une matière : les cours (avec leur quiz) et les fiches de révision.
 */
public class EcranLecons extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int HAUTEUR_LIGNE = 80;

    public EcranLecons(ContexteApplication contexte, PanneauPrincipal panneau, Matiere matiere) {
        setBackground(Theme.FOND);
        setLayout(new BorderLayout(0, 18));
        setBorder(Theme.marge(26, 36, 26, 36));

        add(new EnteteEcran("← Accueil", () -> panneau.afficherAccueil(), matiere.getNom(),
                matiere.getDescription()), BorderLayout.NORTH);

        // On sépare les cours et les fiches de révision
        ArrayList<Contenu> contenus = contexte.getContenus().getContenusParMatiere(matiere);
        ArrayList<Cours> cours = new ArrayList<>();
        ArrayList<FicheRevision> fiches = new ArrayList<>();
        for (int i = 0; i < contenus.size(); i++) {
            if (contenus.get(i) instanceof Cours) {
                cours.add((Cours) contenus.get(i));
            } else if (contenus.get(i) instanceof FicheRevision) {
                fiches.add((FicheRevision) contenus.get(i));
            }
        }

        PanneauVertical liste = new PanneauVertical();
        ajouterSection(liste, "Cours");
        if (cours.isEmpty()) {
            ajouter(liste, Theme.sousTitre("Aucun cours dans cette matière pour le moment."));
        }
        for (int i = 0; i < cours.size(); i++) {
            final Cours lecon = cours.get(i);
            int questions = contexte.getQuestions().getNombreQuestionsParLecon(lecon);
            String detail = questions == 0 ? "Cours · pas encore de quiz"
                    : "Cours · quiz de " + questions + " question" + (questions > 1 ? "s" : "");
            JPanel ligne = new JPanel(new BorderLayout(12, 0));
            ligne.setOpaque(false);
            ligne.add(new CarteCliquable(lecon.getTitre(), detail, () -> panneau.afficherLecture(lecon)),
                    BorderLayout.CENTER);
            if (questions > 0) {
                BoutonModerne boutonQuiz = new BoutonModerne("Faire le quiz", BoutonModerne.SECONDAIRE);
                boutonQuiz.addActionListener(e -> panneau.lancerQuiz(lecon));
                JPanel cote = new JPanel(new java.awt.GridBagLayout());
                cote.setOpaque(false);
                cote.add(boutonQuiz);
                ligne.add(cote, BorderLayout.EAST);
            }
            ajouterLigne(liste, ligne);
        }

        ajouterSection(liste, "Fiches de révision");
        if (fiches.isEmpty()) {
            ajouter(liste, Theme.sousTitre("Aucune fiche de révision dans cette matière pour le moment."));
        }
        for (int i = 0; i < fiches.size(); i++) {
            final FicheRevision fiche = fiches.get(i);
            JPanel ligne = new JPanel(new BorderLayout());
            ligne.setOpaque(false);
            ligne.add(new CarteCliquable(fiche.getTitre(),
                    "Fiche de révision · mots-clés : " + fiche.getMotsCles(),
                    () -> panneau.afficherLecture(fiche)), BorderLayout.CENTER);
            ajouterLigne(liste, ligne);
        }
        liste.add(Box.createVerticalGlue());

        add(Theme.defilementSansCadre(liste), BorderLayout.CENTER);
    }

    private void ajouterSection(PanneauVertical liste, String titre) {
        liste.add(Box.createVerticalStrut(8));
        ajouter(liste, Theme.etiquette(titre, Font.BOLD, 20, Theme.BLEU_FONCE));
        liste.add(Box.createVerticalStrut(10));
    }

    private void ajouter(PanneauVertical liste, JComponent composant) {
        composant.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        liste.add(composant);
    }

    // Une ligne de hauteur fixe qui occupe toute la largeur
    private void ajouterLigne(PanneauVertical liste, JPanel ligne) {
        ligne.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        ligne.setPreferredSize(new Dimension(100, HAUTEUR_LIGNE));
        ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, HAUTEUR_LIGNE));
        liste.add(ligne);
        liste.add(Box.createVerticalStrut(10));
    }
}
