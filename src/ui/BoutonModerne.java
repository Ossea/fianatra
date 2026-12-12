package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JButton;

/**
 * Un bouton arrondi, aux couleurs de Fianatra, qui change d'aspect au survol,
 * au clic et quand il est désactivé.
 * Il étend JButton (héritage) et redéfinit seulement la façon de se dessiner.
 */
public class BoutonModerne extends JButton {

    private static final long serialVersionUID = 1L;

    public static final int PRIMAIRE = 0;     // plein, bleu : l'action principale
    public static final int SECONDAIRE = 1;   // blanc, bordure bleue : les autres actions

    private int style;

    public BoutonModerne(String texte, int style) {
        super(texte);
        this.style = style;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setFont(Theme.police(Font.BOLD, 15));
        setBorder(Theme.marge(11, 24, 11, 24));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // Version plus petite, pour l'en-tête
    public BoutonModerne compact() {
        setFont(Theme.police(Font.BOLD, 13));
        setBorder(Theme.marge(7, 16, 7, 16));
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color fond;
        Color texte;
        Color bord;
        if (!isEnabled()) {
            fond = new Color(0xE3, 0xE8, 0xF0);
            texte = new Color(0x9A, 0xA5, 0xB5);
            bord = fond;
        } else if (style == PRIMAIRE) {
            if (getModel().isPressed()) {
                fond = Theme.BLEU_FONCE;
            } else if (getModel().isRollover()) {
                fond = new Color(0x2A, 0x6F, 0xD6);
            } else {
                fond = Theme.BLEU;
            }
            texte = Color.WHITE;
            bord = fond;
        } else {
            fond = getModel().isRollover() ? Theme.BLEU_CLAIR : Color.WHITE;
            texte = Theme.BLEU;
            bord = Theme.BLEU;
        }

        int largeur = getWidth();
        int hauteur = getHeight();
        g2.setColor(fond);
        g2.fillRoundRect(0, 0, largeur - 1, hauteur - 1, 14, 14);
        g2.setColor(bord);
        g2.drawRoundRect(0, 0, largeur - 1, hauteur - 1, 14, 14);

        // Texte centré
        g2.setFont(getFont());
        FontMetrics mesures = g2.getFontMetrics();
        int x = (largeur - mesures.stringWidth(getText())) / 2;
        int y = (hauteur - mesures.getHeight()) / 2 + mesures.getAscent();
        g2.setColor(texte);
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
