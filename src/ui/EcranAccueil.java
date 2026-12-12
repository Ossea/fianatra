package ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.util.ArrayList;

import javax.swing.JPanel;

import model.Matiere;

/**
 * Écran d'accueil : les matières sous forme de cartes, et l'accès à l'historique.
 */
public class EcranAccueil extends JPanel {

    private static final long serialVersionUID = 1L;

    public EcranAccueil(ContexteApplication contexte, PanneauPrincipal panneau) {
        setBackground(Theme.FOND);
        setLayout(new BorderLayout(0, 18));
        setBorder(Theme.marge(26, 36, 26, 36));

        String nom = contexte.getEtudiantActif().getNom();
        add(new EnteteEcran(null, null, "Bonjour " + nom + " !",
                "Choisis une matière pour lire tes cours, puis fais le quiz de chaque leçon."),
                BorderLayout.NORTH);

        // Une carte par matière, avec le nombre de leçons et la moyenne de l'étudiant
        ArrayList<Matiere> matieres = contexte.getMatieres().getMatieres();
        double[] moyennes = contexte.getResultats().calculerMoyennes(contexte.getEtudiantActif(), matieres);

        JPanel grille = new JPanel(new GridLayout(0, 3, 18, 18));
        grille.setOpaque(false);
        for (int i = 0; i < matieres.size(); i++) {
            final Matiere matiere = matieres.get(i);
            int nombreLecons = contexte.getContenus().getCoursParMatiere(matiere).size();
            String lecons = nombreLecons + (nombreLecons > 1 ? " leçons" : " leçon");
            String progression = moyennes[i] < 0 ? "aucun quiz fait"
                    : "moyenne " + Math.round(moyennes[i]) + " %";
            CarteCliquable carte = new CarteCliquable(matiere.getNom(),
                    lecons + " · " + progression, () -> panneau.afficherLecons(matiere));
            carte.setPreferredSize(new Dimension(300, 112));
            grille.add(carte);
        }
        PanneauVertical contenu = new PanneauVertical();
        contenu.setLayout(new BorderLayout());
        contenu.add(grille, BorderLayout.NORTH);
        add(Theme.defilementSansCadre(contenu), BorderLayout.CENTER);

        BoutonModerne boutonHistorique = new BoutonModerne("Mon historique et ma progression",
                BoutonModerne.PRIMAIRE);
        boutonHistorique.setFont(Theme.police(Font.BOLD, 15));
        boutonHistorique.addActionListener(e -> panneau.afficherHistorique());
        JPanel bas = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        bas.setOpaque(false);
        bas.add(boutonHistorique);
        add(bas, BorderLayout.SOUTH);
    }
}
