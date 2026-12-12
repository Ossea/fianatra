package ui;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

/**
 * Le logo de Fianatra. Il est chargé depuis les images logo_icone.png (le bonhomme seul)
 * et logo_complet.png (avec le nom), placées dans le package ui.
 * Si une image est introuvable, un logo de secours est dessiné en Java (un livre ouvert avec un F).
 */
public class Logo {

    // Lit une image rangée à côté de cette classe ; renvoie null si elle est introuvable
    private static BufferedImage charger(String nom) {
        URL adresse = Logo.class.getResource(nom);
        if (adresse == null) {
            return null;
        }
        try {
            return ImageIO.read(adresse);
        } catch (IOException e) {
            return null;
        }
    }

    // Réduit une image à la largeur voulue, en gardant ses proportions et sa netteté
    private static BufferedImage reduire(BufferedImage source, int largeur) {
        int hauteur = Math.round(source.getHeight() * (float) largeur / source.getWidth());
        Image petit = source.getScaledInstance(largeur, hauteur, Image.SCALE_SMOOTH);
        BufferedImage resultat = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = resultat.createGraphics();
        g.drawImage(petit, 0, 0, null);
        g.dispose();
        return resultat;
    }

    // Le logo carré (icône) de "taille" pixels de côté
    public static BufferedImage creer(int taille) {
        BufferedImage source = charger("logo_icone.png");
        if (source != null) {
            return reduire(source, taille);
        }
        return dessinerSecours(taille);
    }

    // Le logo complet avec le nom FIANATRA, de "largeur" pixels (null si l'image est absente)
    public static BufferedImage complet(int largeur) {
        BufferedImage source = charger("logo_complet.png");
        if (source == null) {
            return null;
        }
        return reduire(source, largeur);
    }

    // Logo de secours dessiné en Java dans une image carrée de "taille" pixels
    private static BufferedImage dessinerSecours(int taille) {
        BufferedImage image = new BufferedImage(taille, taille, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(taille / 100.0, taille / 100.0);   // on dessine toujours sur une grille de 100 x 100

        // Le fond : un carré bleu aux coins arrondis
        g.setColor(Theme.BLEU);
        g.fillRoundRect(0, 0, 100, 100, 24, 24);

        // Les deux pages blanches du livre
        g.setColor(Theme.BLANC);
        g.fill(page(48, 10));
        g.fill(page(52, 90));

        // La lettre F sur la page de gauche (trois traits)
        g.setColor(Theme.BLEU_FONCE);
        g.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(21, 35, 21, 65);
        g.drawLine(21, 35, 37, 35);
        g.drawLine(21, 49, 33, 49);

        // Deux lignes de texte sur la page de droite
        g.setColor(Theme.BORDURE);
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(62, 40, 80, 36);
        g.drawLine(62, 54, 80, 50);

        g.dispose();
        return image;
    }

    // Une page : elle part de la reliure (au centre) et va vers le bord extérieur
    private static Path2D page(int reliure, int bord) {
        Path2D forme = new Path2D.Double();
        forme.moveTo(reliure, 28);
        forme.quadTo((reliure + bord) / 2.0, 14, bord, 22);
        forme.lineTo(bord, 74);
        forme.quadTo((reliure + bord) / 2.0, 68, reliure, 82);
        forme.closePath();
        return forme;
    }

    // Plusieurs tailles : Windows choisit la plus nette pour la barre de titre et la barre des tâches
    public static List<Image> icones() {
        List<Image> liste = new ArrayList<>();
        int[] tailles = {16, 24, 32, 48, 64, 128, 256};
        for (int taille : tailles) {
            liste.add(creer(taille));
        }
        return liste;
    }
}
