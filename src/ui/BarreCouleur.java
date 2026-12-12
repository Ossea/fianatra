package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JComponent;

/**
 * Une barre horizontale arrondie, remplie selon une proportion de 0 à 1.
 * Elle sert de barre de temps dans les quiz et de barre de progression dans l'historique.
 */
public class BarreCouleur extends JComponent {

    private static final long serialVersionUID = 1L;

    private double proportion = 0;
    private Color couleur = Theme.BLEU;

    public BarreCouleur() {
        setPreferredSize(new Dimension(200, 14));
        setOpaque(false);
    }

    // 0 = vide, 1 = pleine
    public void setProportion(double proportion) {
        this.proportion = Math.max(0, Math.min(1, proportion));
        repaint();
    }

    public void setCouleur(Color couleur) {
        this.couleur = couleur;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int largeur = getWidth();
        int hauteur = getHeight();
        g2.setColor(new Color(0xE3, 0xE8, 0xF0));
        g2.fillRoundRect(0, 0, largeur, hauteur, hauteur, hauteur);
        int rempli = (int) Math.round(largeur * proportion);
        if (rempli > 0) {
            g2.setColor(couleur);
            g2.fillRoundRect(0, 0, Math.max(rempli, hauteur), hauteur, hauteur, hauteur);
        }
        g2.dispose();
    }
}
