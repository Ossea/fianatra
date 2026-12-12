package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;

/**
 * Le thème graphique de Fianatra : couleurs, polices et petits outils de style.
 * Tous les écrans l'utilisent, pour que l'application reste cohérente
 * (mêmes couleurs, mêmes polices, mêmes espacements).
 */
public final class Theme {

    // Couleurs : bleu et blanc, sobres et lisibles
    public static final Color BLEU = new Color(0x1F, 0x5F, 0xBF);
    public static final Color BLEU_FONCE = new Color(0x14, 0x40, 0x7F);
    public static final Color BLEU_CLAIR = new Color(0xE8, 0xF0, 0xFC);
    public static final Color FOND = new Color(0xF4, 0xF7, 0xFC);
    public static final Color BLANC = Color.WHITE;
    public static final Color TEXTE = new Color(0x1F, 0x29, 0x37);
    public static final Color TEXTE_DISCRET = new Color(0x5B, 0x67, 0x7A);
    public static final Color BORDURE = new Color(0xD3, 0xDC, 0xEB);
    public static final Color VERT = new Color(0x1E, 0x8E, 0x5A);
    public static final Color ROUGE = new Color(0xC0, 0x39, 0x2B);
    public static final Color ORANGE = new Color(0xD9, 0x82, 0x00);

    // Police des écrans de Windows 11 (si elle manque, Java en choisit une équivalente)
    private static final String POLICE = "Segoe UI";

    // Classe d'outils : on ne crée jamais d'objet Theme (le constructeur est privé)
    private Theme() {
    }

    public static Font police(int style, int taille) {
        return new Font(POLICE, style, taille);
    }

    // À appeler UNE fois, avant de créer les fenêtres : apparence Nimbus aux couleurs de Fianatra
    public static void appliquerStyleGlobal() {
        UIManager.put("nimbusBase", BLEU_FONCE);
        UIManager.put("nimbusBlueGrey", new Color(0x8F, 0xA3, 0xC2));
        UIManager.put("nimbusFocus", BLEU);
        UIManager.put("nimbusSelectionBackground", BLEU);
        UIManager.put("control", FOND);
        UIManager.put("defaultFont", new FontUIResource(police(Font.PLAIN, 15)));
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // Nimbus indisponible : on garde l'apparence par défaut, l'application fonctionne quand même
        }
    }

    // ----- Fabrication de composants -----

    public static JLabel etiquette(String texte, int style, int taille, Color couleur) {
        JLabel label = new JLabel(texte);
        label.setFont(police(style, taille));
        label.setForeground(couleur);
        return label;
    }

    public static JLabel titre(String texte) {
        return etiquette(texte, Font.BOLD, 28, TEXTE);
    }

    public static JLabel sousTitre(String texte) {
        return etiquette(texte, Font.PLAIN, 16, TEXTE_DISCRET);
    }

    // Zone de texte qui passe à la ligne toute seule, sans cadre ni fond
    public static JTextArea zoneTexte(int taille, int style, Color couleur) {
        JTextArea zone = new JTextArea();
        zone.setEditable(false);
        zone.setLineWrap(true);
        zone.setWrapStyleWord(true);
        zone.setOpaque(false);
        zone.setBackground(new Color(0, 0, 0, 0));   // Nimbus l'exige pour un fond vraiment transparent
        zone.setFocusable(false);
        zone.setFont(police(style, taille));
        zone.setForeground(couleur);
        zone.setBorder(null);
        return zone;
    }

    // Un JScrollPane sans cadre, au fond transparent (le cadre par défaut est peu élégant)
    public static JScrollPane defilementSansCadre(Component contenu) {
        JScrollPane defilement = new JScrollPane(contenu);
        defilement.setBorder(null);
        defilement.setViewportBorder(null);
        defilement.setOpaque(false);
        defilement.getViewport().setOpaque(false);
        return defilement;
    }

    // Remplace les caractères spéciaux du HTML, pour afficher un texte tel quel dans une étiquette
    public static String echapperHtml(String texte) {
        return texte.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static Border marge(int haut, int gauche, int bas, int droite) {
        return BorderFactory.createEmptyBorder(haut, gauche, bas, droite);
    }

    // Bordure d'une "carte" blanche : un fin trait gris-bleu et de l'espace à l'intérieur
    public static Border bordureCarte() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), marge(22, 26, 22, 26));
    }

    // ----- Texte mis en forme (cours et corrections) -----

    public static SimpleAttributeSet style(boolean gras, boolean italique, Color couleur, int taille) {
        SimpleAttributeSet attributs = new SimpleAttributeSet();
        StyleConstants.setFontFamily(attributs, POLICE);
        StyleConstants.setBold(attributs, gras);
        StyleConstants.setItalic(attributs, italique);
        StyleConstants.setForeground(attributs, couleur);
        StyleConstants.setFontSize(attributs, taille);
        return attributs;
    }

    // Ajoute du texte à la fin d'un JTextPane, avec le style demandé
    public static void inserer(JTextPane zone, String texte, SimpleAttributeSet attributs) {
        try {
            zone.getStyledDocument().insertString(zone.getStyledDocument().getLength(), texte, attributs);
        } catch (BadLocationException e) {
            // ne peut pas arriver : on écrit toujours à la fin du document
        }
    }

    // Aère le texte : un peu d'espace entre les lignes
    public static void interligne(JTextPane zone) {
        SimpleAttributeSet attributs = new SimpleAttributeSet();
        StyleConstants.setLineSpacing(attributs, 0.25f);
        zone.getStyledDocument().setParagraphAttributes(0,
                zone.getStyledDocument().getLength(), attributs, false);
    }
}
