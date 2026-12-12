package ui;

import java.awt.Dimension;
import java.awt.Rectangle;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/**
 * Un panneau qui empile ses composants de haut en bas et qui, placé dans un JScrollPane,
 * prend toujours la largeur de la fenêtre (seule la hauteur défile).
 * Scrollable est une interface : elle dit comment le panneau se comporte dans un JScrollPane.
 */
public class PanneauVertical extends JPanel implements Scrollable {

    private static final long serialVersionUID = 1L;

    public PanneauVertical() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle zone, int orientation, int direction) {
        return 20;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle zone, int orientation, int direction) {
        return 120;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
