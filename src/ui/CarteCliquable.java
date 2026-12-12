package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * Une "carte" blanche aux coins arrondis, avec un titre et un texte, sur laquelle on clique.
 * Elle sert à présenter les matières, les leçons et les propositions de réponse des quiz.
 * Au survol, son contour devient bleu ; une carte "sélectionnée" a un fond bleu clair.
 * L'action à effectuer au clic est donnée par un Runnable : un petit morceau de code.
 */
public class CarteCliquable extends JPanel {

    private static final long serialVersionUID = 1L;

    private Runnable action;
    private boolean survol = false;
    private boolean selectionnee = false;

    // titre peut être null (propositions de quiz : seulement un texte)
    public CarteCliquable(String titre, String detail, Runnable action) {
        this.action = action;
        setLayout(new BorderLayout(0, 4));
        setOpaque(false);
        setBorder(Theme.marge(14, 18, 14, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (titre != null) {
            add(Theme.etiquette(titre, Font.BOLD, 18, Theme.TEXTE), BorderLayout.NORTH);
        }
        JTextArea zoneDetail = Theme.zoneTexte(15, Font.PLAIN, Theme.TEXTE_DISCRET);
        if (titre == null) {
            zoneDetail = Theme.zoneTexte(17, Font.PLAIN, Theme.TEXTE);   // proposition de quiz
            setBorder(Theme.marge(22, 18, 14, 18));                       // texte centré dans la carte
        }
        zoneDetail.setText(detail == null ? "" : detail);
        add(zoneDetail, BorderLayout.CENTER);

        // Le survol et le clic doivent marcher sur toute la carte, y compris sur son texte
        MouseAdapter souris = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                survol = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                survol = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (isEnabled() && CarteCliquable.this.action != null) {
                    CarteCliquable.this.action.run();
                }
            }
        };
        installerSouris(this, souris);
    }

    // Branche l'écouteur de souris sur la carte et sur tous les composants qu'elle contient
    private void installerSouris(Component composant, MouseAdapter souris) {
        composant.addMouseListener(souris);
        if (composant instanceof Container) {
            Component[] enfants = ((Container) composant).getComponents();
            for (int i = 0; i < enfants.length; i++) {
                installerSouris(enfants[i], souris);
            }
        }
    }

    public void setSelectionnee(boolean selectionnee) {
        this.selectionnee = selectionnee;
        repaint();
    }

    public boolean isSelectionnee() {
        return selectionnee;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int largeur = getWidth();
        int hauteur = getHeight();

        Color fond = selectionnee ? Theme.BLEU_CLAIR : (isEnabled() ? Color.WHITE : Theme.FOND);
        g2.setColor(fond);
        g2.fillRoundRect(0, 0, largeur - 1, hauteur - 1, 16, 16);

        if (selectionnee) {
            g2.setColor(Theme.BLEU);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawRoundRect(1, 1, largeur - 3, hauteur - 3, 16, 16);
        } else {
            g2.setColor(survol && isEnabled() ? Theme.BLEU : Theme.BORDURE);
            g2.drawRoundRect(0, 0, largeur - 1, hauteur - 1, 16, 16);
        }
        g2.dispose();
    }
}
