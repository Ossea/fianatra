package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import model.Etudiant;
import model.Matiere;
import model.Resultat;

/**
 * L'historique des quiz de l'étudiant (le plus récent en premier)
 * et sa progression : la moyenne de chaque matière.
 */
public class EcranHistorique extends JPanel {

    private static final long serialVersionUID = 1L;

    public EcranHistorique(ContexteApplication contexte, PanneauPrincipal panneau) {
        setBackground(Theme.FOND);
        setLayout(new BorderLayout(0, 18));
        setBorder(Theme.marge(26, 36, 26, 36));

        Etudiant etudiant = contexte.getEtudiantActif();
        add(new EnteteEcran("← Accueil", () -> panneau.afficherAccueil(),
                "Mon historique et ma progression", "Profil de " + etudiant.getNom()),
                BorderLayout.NORTH);

        // Toute la page défile : sur un écran peu haut, on peut toujours tout voir
        PanneauVertical page = new PanneauVertical();
        JPanel progression = construireProgression(contexte, etudiant);
        progression.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        page.add(progression);
        page.add(Box.createVerticalStrut(18));
        JPanel historique = construireHistorique(contexte, etudiant);
        historique.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        page.add(historique);
        add(Theme.defilementSansCadre(page), BorderLayout.CENTER);
    }

    // Une ligne par matière : son nom, une barre et la moyenne
    private JPanel construireProgression(ContexteApplication contexte, Etudiant etudiant) {
        ArrayList<Matiere> matieres = contexte.getMatieres().getMatieres();
        double[] moyennes = contexte.getResultats().calculerMoyennes(etudiant, matieres);

        JPanel carte = new JPanel(new BorderLayout(0, 10));
        carte.setBackground(Theme.BLANC);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDURE), Theme.marge(16, 22, 16, 22)));
        carte.add(Theme.etiquette("Progression par matière", Font.BOLD, 20, Theme.BLEU_FONCE),
                BorderLayout.NORTH);

        JPanel lignes = new JPanel(new GridLayout(0, 1, 0, 9));
        lignes.setOpaque(false);
        for (int i = 0; i < matieres.size(); i++) {
            JPanel ligne = new JPanel(new BorderLayout(16, 0));
            ligne.setOpaque(false);
            JLabel nom = Theme.etiquette(matieres.get(i).getNom(), Font.BOLD, 15, Theme.TEXTE);
            nom.setPreferredSize(new Dimension(190, 22));
            ligne.add(nom, BorderLayout.WEST);

            BarreCouleur barre = new BarreCouleur();
            String detail;
            if (moyennes[i] < 0) {
                barre.setProportion(0);
                detail = "aucun quiz";
            } else {
                barre.setProportion(moyennes[i] / 100.0);
                detail = contexte.getResultats().compterResultats(etudiant, matieres.get(i))
                        + " quiz · moyenne " + Math.round(moyennes[i]) + " %";
            }
            ligne.add(barre, BorderLayout.CENTER);
            JLabel labelDetail = Theme.etiquette(detail, Font.PLAIN, 14, Theme.TEXTE_DISCRET);
            labelDetail.setPreferredSize(new Dimension(190, 22));
            ligne.add(labelDetail, BorderLayout.EAST);
            lignes.add(ligne);
        }
        carte.add(lignes, BorderLayout.CENTER);
        return carte;
    }

    // Le tableau des quiz faits, du plus récent au plus ancien
    private JPanel construireHistorique(ContexteApplication contexte, Etudiant etudiant) {
        JPanel bloc = new JPanel(new BorderLayout(0, 8));
        bloc.setOpaque(false);
        bloc.add(Theme.etiquette("Mes quiz", Font.BOLD, 20, Theme.BLEU_FONCE), BorderLayout.NORTH);

        ArrayList<Resultat> resultats = contexte.getResultats().getResultatsParEtudiant(etudiant);
        if (resultats.isEmpty()) {
            JPanel vide = new JPanel(new BorderLayout());
            vide.setBackground(Theme.BLANC);
            vide.setBorder(Theme.bordureCarte());
            vide.add(Theme.sousTitre("Aucun quiz pour le moment. Lis un cours, puis fais son quiz !"),
                    BorderLayout.NORTH);
            bloc.add(vide, BorderLayout.CENTER);
            return bloc;
        }

        String[] colonnes = { "Date", "Matière", "Leçon", "Score", "Résultat" };
        DefaultTableModel modele = new DefaultTableModel(colonnes, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;   // le tableau est en lecture seule
            }
        };
        for (int i = resultats.size() - 1; i >= 0; i--) {   // du plus récent au plus ancien
            Resultat r = resultats.get(i);
            modele.addRow(new Object[] { r.getDateTexte(), r.getMatiere().getNom(), r.getLecon().getTitre(),
                    r.getScore() + " / " + r.getNombreQuestions(), Math.round(r.getPourcentage()) + " %" });
        }

        JTable tableau = new JTable(modele);
        tableau.setRowHeight(34);
        tableau.setFont(Theme.police(Font.PLAIN, 15));
        tableau.getTableHeader().setFont(Theme.police(Font.BOLD, 14));
        tableau.getTableHeader().setReorderingAllowed(false);
        tableau.setShowVerticalLines(false);
        tableau.setGridColor(Theme.BORDURE);
        tableau.getColumnModel().getColumn(0).setPreferredWidth(150);
        tableau.getColumnModel().getColumn(1).setPreferredWidth(170);
        tableau.getColumnModel().getColumn(2).setPreferredWidth(380);
        tableau.getColumnModel().getColumn(3).setPreferredWidth(80);
        tableau.getColumnModel().getColumn(4).setPreferredWidth(80);
        DefaultTableCellRenderer centre = new DefaultTableCellRenderer();
        centre.setHorizontalAlignment(SwingConstants.CENTER);
        tableau.getColumnModel().getColumn(3).setCellRenderer(centre);
        tableau.getColumnModel().getColumn(4).setCellRenderer(centre);

        JPanel tableauComplet = new JPanel(new BorderLayout());
        tableauComplet.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));
        tableauComplet.add(tableau.getTableHeader(), BorderLayout.NORTH);
        tableauComplet.add(tableau, BorderLayout.CENTER);
        bloc.add(tableauComplet, BorderLayout.CENTER);
        return bloc;
    }
}
