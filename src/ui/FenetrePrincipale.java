package ui;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;

/**
 * La fenêtre de l'application. Elle ne fait presque rien : elle affiche le PanneauPrincipal
 * et prévient le programme quand on la ferme (pour refermer proprement la base de données).
 */
public class FenetrePrincipale extends JFrame {

    private static final long serialVersionUID = 1L;

    // surFermeture : ce qu'il faut faire quand l'utilisateur ferme la fenêtre
    public FenetrePrincipale(ContexteApplication contexte, Runnable surFermeture) {
        super("Fianatra · Réviser pour le BEPC");
        setIconImages(Logo.icones());   // le logo dans la barre de titre et la barre des tâches
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (surFermeture != null) {
                    surFermeture.run();
                }
                dispose();
            }
        });
        setContentPane(new PanneauPrincipal(contexte));
        // La fenêtre ne doit jamais dépasser la zone utilisable de l'écran (hors barre des tâches)
        Rectangle zoneUtile = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(900, zoneUtile.width), Math.min(540, zoneUtile.height)));
        setSize(Math.min(1120, zoneUtile.width), Math.min(760, zoneUtile.height));
        setLocationRelativeTo(null);   // au centre de l'écran
    }
}
