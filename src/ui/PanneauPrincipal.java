package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.ImageIcon;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import data.ErreurBaseDeDonnees;
import model.Contenu;
import model.Cours;
import model.Etudiant;
import model.Matiere;
import model.Quiz;
import model.Resultat;

/**
 * Le contenu de la fenêtre : un bandeau en haut (nom de l'application, profil, boutons)
 * et, dessous, l'écran affiché. Naviguer, c'est remplacer l'écran affiché par un autre.
 * Chaque écran appelle les méthodes de cette classe pour aller vers un autre écran.
 */
public class PanneauPrincipal extends JPanel {

    private static final long serialVersionUID = 1L;

    private ContexteApplication contexte;
    private JPanel zoneEcran = new JPanel(new BorderLayout());
    private JLabel labelProfil = Theme.etiquette(" ", Font.BOLD, 15, Color.WHITE);
    private BoutonModerne boutonAccueil = new BoutonModerne("Accueil", BoutonModerne.SECONDAIRE).compact();
    private BoutonModerne boutonChanger = new BoutonModerne("Changer de profil", BoutonModerne.SECONDAIRE).compact();
    private EcranQuiz quizEnCours;
    private JComponent ecranCourant;

    public PanneauPrincipal(ContexteApplication contexte) {
        this.contexte = contexte;
        setLayout(new BorderLayout());
        setBackground(Theme.FOND);

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(construireBandeau(), BorderLayout.NORTH);
        if (!contexte.getResultats().estSauvegardeActive()) {
            haut.add(construireAvertissement(), BorderLayout.SOUTH);
        }
        add(haut, BorderLayout.NORTH);

        zoneEcran.setBackground(Theme.FOND);
        add(zoneEcran, BorderLayout.CENTER);
        afficherProfil();
    }

    private JPanel construireBandeau() {
        JPanel bandeau = new JPanel(new BorderLayout());
        bandeau.setBackground(Theme.BLEU_FONCE);
        bandeau.setBorder(Theme.marge(10, 36, 10, 36));

        JPanel nom = new JPanel();
        nom.setOpaque(false);
        nom.setLayout(new BoxLayout(nom, BoxLayout.Y_AXIS));
        nom.add(Theme.etiquette("Fianatra", Font.BOLD, 26, Color.WHITE));
        nom.add(Theme.etiquette("Préparation du BEPC · 3ème", Font.PLAIN, 13, new Color(0xC9, 0xD8, 0xF2)));
        // Le logo à gauche du nom de l'application
        JPanel marque = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        marque.setOpaque(false);
        JLabel logo = new JLabel(new ImageIcon(Logo.creer(48)));
        logo.setBorder(Theme.marge(0, 0, 0, 14));
        marque.add(logo);
        marque.add(nom);
        bandeau.add(marque, BorderLayout.WEST);

        boutonAccueil.addActionListener(e -> afficherAccueil());
        boutonChanger.addActionListener(e -> afficherProfil());
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        droite.setOpaque(false);
        droite.add(labelProfil);
        droite.add(boutonAccueil);
        droite.add(boutonChanger);
        bandeau.add(droite, BorderLayout.EAST);
        return bandeau;
    }

    // Bandeau orange affiché quand les résultats ne peuvent pas être sauvegardés
    private JPanel construireAvertissement() {
        JPanel avertissement = new JPanel(new BorderLayout());
        avertissement.setBackground(new Color(0xFF, 0xF4, 0xDB));
        avertissement.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE8, 0xCF, 0x9A)),
                Theme.marge(8, 36, 8, 36)));
        avertissement.add(Theme.etiquette("La sauvegarde est désactivée (pilote SQLite absent) : "
                + "vos résultats seront perdus à la fermeture.", Font.PLAIN, 14, new Color(0x7A, 0x4B, 0x00)),
                BorderLayout.CENTER);
        return avertissement;
    }

    // Remplace l'écran affiché. Le bandeau montre le profil et les boutons seulement si quelqu'un est connecté.
    private void montrer(JComponent ecran, boolean navigationActive) {
        if (quizEnCours != null) {
            quizEnCours.arreter();
            quizEnCours = null;
        }
        zoneEcran.removeAll();
        ecranCourant = ecran;
        zoneEcran.add(ecran, BorderLayout.CENTER);

        boolean connecte = contexte.getEtudiantActif() != null;
        labelProfil.setVisible(connecte);
        boutonAccueil.setVisible(connecte);
        boutonChanger.setVisible(connecte);
        boutonAccueil.setEnabled(navigationActive);
        boutonChanger.setEnabled(navigationActive);

        zoneEcran.revalidate();
        zoneEcran.repaint();
    }

    // ----- Navigation -----

    public void afficherProfil() {
        contexte.setEtudiantActif(null);
        labelProfil.setText(" ");
        montrer(new EcranProfil(contexte, this), false);
    }

    public void profilChoisi(Etudiant etudiant) {
        contexte.setEtudiantActif(etudiant);
        labelProfil.setText("Profil : " + etudiant.getNom());
        afficherAccueil();
    }

    public void afficherAccueil() {
        montrer(new EcranAccueil(contexte, this), true);
    }

    public void afficherLecons(Matiere matiere) {
        montrer(new EcranLecons(contexte, this, matiere), true);
    }

    public void afficherLecture(Contenu contenu) {
        montrer(new EcranLecture(contexte, this, contenu), true);
    }

    public void afficherHistorique() {
        montrer(new EcranHistorique(contexte, this), true);
    }

    public void lancerQuiz(Cours lecon) {
        lancerQuiz(lecon, 0);
    }

    // dureeImposee : 0 = durée normale ; sinon une durée en secondes par question (pour les tests)
    public void lancerQuiz(Cours lecon, int dureeImposee) {
        EcranQuiz ecran = new EcranQuiz(contexte, this);
        try {
            ecran.demarrer(lecon, dureeImposee);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Quiz impossible", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        montrer(ecran, false);   // pendant le quiz, les boutons du bandeau sont désactivés
        quizEnCours = ecran;
    }

    // Appelé à la fin d'un quiz : calcule le résultat, l'affiche, puis l'enregistre
    public void afficherResultat(Quiz quiz) {
        Resultat resultat = contexte.getResultats().creerResultat(contexte.getEtudiantActif(), quiz);
        String statut;
        try {
            contexte.getResultats().enregistrer(resultat);
            if (contexte.getResultats().estSauvegardeActive()) {
                statut = "Résultat enregistré.";
            } else {
                statut = "Résultat gardé pour cette session seulement.";
            }
        } catch (ErreurBaseDeDonnees e) {
            statut = "Résultat non enregistré : " + e.getMessage();
        }
        montrer(new EcranResultat(contexte, this, quiz, resultat, statut), true);
    }

    // ----- Pour les tests -----

    public JComponent getEcranCourant() {
        return ecranCourant;
    }

    public ContexteApplication getContexte() {
        return contexte;
    }
}
