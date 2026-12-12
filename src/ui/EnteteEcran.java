package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * L'en-tête commun aux écrans : un bouton de retour (facultatif), un titre et un sous-titre.
 */
public class EnteteEcran extends JPanel {

    private static final long serialVersionUID = 1L;

    public EnteteEcran(String texteRetour, Runnable retour, String titre, String sousTitre) {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        if (texteRetour != null) {
            BoutonModerne boutonRetour = new BoutonModerne(texteRetour, BoutonModerne.SECONDAIRE).compact();
            boutonRetour.addActionListener(e -> retour.run());
            JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            haut.setOpaque(false);
            haut.add(boutonRetour);
            add(haut, BorderLayout.NORTH);
        }

        JPanel textes = new JPanel();
        textes.setOpaque(false);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        JLabel labelTitre = Theme.titre(titre);
        labelTitre.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        textes.add(labelTitre);
        if (sousTitre != null) {
            JLabel labelSousTitre = Theme.sousTitre(sousTitre);
            labelSousTitre.setAlignmentX(JComponent.LEFT_ALIGNMENT);
            textes.add(Box.createVerticalStrut(4));
            textes.add(labelSousTitre);
        }
        add(textes, BorderLayout.CENTER);
    }
}
