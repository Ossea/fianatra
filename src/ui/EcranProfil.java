package ui;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.util.ArrayList;

import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JOptionPane;

import data.ErreurBaseDeDonnees;
import model.Etudiant;

/**
 * Premier écran : l'étudiant entre son nom pour créer son profil ou retrouver le sien.
 */
public class EcranProfil extends JPanel {

    private static final long serialVersionUID = 1L;

    private ContexteApplication contexte;
    private PanneauPrincipal panneau;
    private JTextField champNom = new JTextField();
    private JLabel labelMessage = Theme.etiquette(" ", Font.PLAIN, 14, Theme.ROUGE);

    public EcranProfil(ContexteApplication contexte, PanneauPrincipal panneau) {
        this.contexte = contexte;
        this.panneau = panneau;
        setBackground(Theme.FOND);
        setLayout(new GridBagLayout());   // centre la carte au milieu de l'écran

        JPanel carte = new JPanel();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBackground(Theme.BLANC);
        carte.setBorder(Theme.bordureCarte());

        BufferedImage logoComplet = Logo.complet(110);
        if (logoComplet != null) {
            aligner(carte, new JLabel(new ImageIcon(logoComplet)));
            carte.add(Box.createVerticalStrut(10));
        }
        aligner(carte, Theme.titre("Bienvenue sur Fianatra"));
        carte.add(Box.createVerticalStrut(6));
        aligner(carte, Theme.sousTitre("<html><div style='width:480px'>Entre ton nom pour commencer. "
                + "Si ton profil existe déjà, tu retrouveras ton historique.</div></html>"));
        carte.add(Box.createVerticalStrut(22));
        aligner(carte, Theme.etiquette("Ton nom", Font.BOLD, 14, Theme.TEXTE));
        carte.add(Box.createVerticalStrut(6));

        champNom.setFont(Theme.police(Font.PLAIN, 18));
        champNom.setPreferredSize(new Dimension(480, 44));
        champNom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        champNom.addActionListener(e -> continuer());   // la touche Entrée fait aussi "Continuer"
        aligner(carte, champNom);
        carte.add(Box.createVerticalStrut(6));
        aligner(carte, labelMessage);
        carte.add(Box.createVerticalStrut(10));

        BoutonModerne boutonContinuer = new BoutonModerne("Continuer", BoutonModerne.PRIMAIRE);
        boutonContinuer.addActionListener(e -> continuer());
        aligner(carte, boutonContinuer);
        carte.add(Box.createVerticalStrut(26));

        aligner(carte, Theme.etiquette("Profils existants", Font.BOLD, 14, Theme.TEXTE));
        carte.add(Box.createVerticalStrut(8));
        aligner(carte, construireListeProfils());

        add(carte);
    }

    // Les profils déjà créés, sous forme de boutons sur lesquels on clique
    private JComponent construireListeProfils() {
        ArrayList<Etudiant> profils = contexte.getUtilisateurs().getEtudiants();
        if (profils.isEmpty()) {
            return Theme.sousTitre("Aucun profil pour le moment : crée le tien ci-dessus.");
        }
        JPanel grille = new JPanel(new GridLayout(0, 2, 8, 8));
        grille.setOpaque(false);
        for (int i = 0; i < profils.size(); i++) {
            final Etudiant profil = profils.get(i);
            BoutonModerne bouton = new BoutonModerne(profil.getNom(), BoutonModerne.SECONDAIRE).compact();
            bouton.addActionListener(e -> panneau.profilChoisi(profil));
            grille.add(bouton);
        }
        JPanel enveloppe = new JPanel(new BorderLayout());
        enveloppe.setOpaque(false);
        enveloppe.add(grille, BorderLayout.NORTH);
        JScrollPane defilement = Theme.defilementSansCadre(enveloppe);
        defilement.setPreferredSize(new Dimension(480, profils.size() > 6 ? 150 : 90));
        return defilement;
    }

    // Retrouve le profil du nom saisi, ou le crée s'il n'existe pas encore
    private void continuer() {
        String nom = champNom.getText().trim();
        if (nom.isEmpty()) {
            labelMessage.setText("Entre ton nom pour continuer.");
            return;
        }
        Etudiant profil = contexte.getUtilisateurs().trouverParNom(nom);
        if (profil == null) {
            try {
                profil = contexte.getUtilisateurs().ajouterEtudiant(nom);
            } catch (IllegalArgumentException e) {
                labelMessage.setText(e.getMessage());
                return;
            } catch (ErreurBaseDeDonnees e) {
                JOptionPane.showMessageDialog(this, "Le profil n'a pas pu être enregistré.\n" + e.getMessage(),
                        "Erreur de sauvegarde", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        panneau.profilChoisi(profil);
    }

    public String getMessage() {
        return labelMessage.getText();
    }

    public void saisirNom(String nom) {
        champNom.setText(nom);
    }

    public void valider() {
        continuer();
    }

    private void aligner(JPanel carte, JComponent composant) {
        composant.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        carte.add(composant);
    }
}
