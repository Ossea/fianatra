package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.Timer;

import model.Cours;
import model.Question;
import model.Quiz;
import service.DeroulementQuiz;

/**
 * L'écran du quiz : une question à la fois, avec son chronomètre, ses propositions
 * et le bouton de validation. C'est ici que la règle du quiz est appliquée à l'écran :
 *  - on choisit une proposition (on peut encore changer) ;
 *  - on valide : la réponse est définitive et on passe à la question suivante ;
 *  - si le temps est écoulé avant la validation, la question est comptée "non répondue".
 * Les corrections ne s'affichent qu'à la fin du quiz.
 *
 * Le chronomètre est un javax.swing.Timer : il "tape" toutes les 100 millisecondes et
 * l'écran se met à jour sans jamais se bloquer.
 */
public class EcranQuiz extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int INTERVALLE_MS = 100;
    private static final int PAUSE_TEMPS_ECOULE_MS = 1800;

    private ContexteApplication contexte;
    private PanneauPrincipal panneau;
    private Quiz quiz;
    private DeroulementQuiz deroulement;
    private Timer minuteur;       // met à jour le temps restant
    private Timer pause;          // laisse lire "Temps écoulé" avant la question suivante
    private boolean verrouille = false;   // vrai quand la question affichée est terminée

    private JLabel labelTitre = Theme.etiquette(" ", Font.BOLD, 22, Theme.TEXTE);
    private JLabel labelNumero = Theme.etiquette(" ", Font.BOLD, 16, Theme.BLEU);
    private JLabel labelTemps = Theme.etiquette(" ", Font.BOLD, 20, Theme.BLEU);
    private JLabel labelMessage = Theme.etiquette(" ", Font.BOLD, 15, Theme.ORANGE);
    private BarreCouleur barre = new BarreCouleur();
    private JTextArea zoneEnonce = Theme.zoneTexte(23, Font.BOLD, Theme.TEXTE);
    private JPanel zoneChoix = new JPanel(new GridLayout(0, 1, 0, 8));
    private ArrayList<CarteCliquable> cartes = new ArrayList<>();
    private BoutonModerne boutonValider = new BoutonModerne("Valider ma réponse", BoutonModerne.PRIMAIRE);

    public EcranQuiz(ContexteApplication contexte, PanneauPrincipal panneau) {
        this.contexte = contexte;
        this.panneau = panneau;
        setBackground(Theme.FOND);
        setLayout(new BorderLayout(0, 10));
        setBorder(Theme.marge(16, 32, 12, 32));
        construireInterface();
        installerRaccourcis();
    }

    private void construireInterface() {
        // Haut : titre du quiz, numéro de la question, temps restant et barre de temps
        JPanel ligneTitre = new JPanel(new BorderLayout());
        ligneTitre.setOpaque(false);
        ligneTitre.add(labelTitre, BorderLayout.CENTER);
        ligneTitre.add(labelNumero, BorderLayout.EAST);

        JPanel ligneTemps = new JPanel(new BorderLayout(14, 0));
        ligneTemps.setOpaque(false);
        ligneTemps.add(barre, BorderLayout.CENTER);
        labelTemps.setPreferredSize(new Dimension(70, 24));
        ligneTemps.add(labelTemps, BorderLayout.EAST);

        JPanel haut = new JPanel(new BorderLayout(0, 12));
        haut.setOpaque(false);
        haut.add(ligneTitre, BorderLayout.NORTH);
        haut.add(ligneTemps, BorderLayout.CENTER);
        add(haut, BorderLayout.NORTH);

        // Centre : l'énoncé (hauteur fixe) puis les propositions
        JScrollPane defilementEnonce = Theme.defilementSansCadre(zoneEnonce);
        defilementEnonce.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        defilementEnonce.setPreferredSize(new Dimension(100, 78));

        // Les propositions sont dans une zone qui défile : sur un écran peu haut, aucune n'est coupée
        zoneChoix.setOpaque(false);
        PanneauVertical contenuChoix = new PanneauVertical();
        contenuChoix.setLayout(new BorderLayout());
        contenuChoix.add(zoneChoix, BorderLayout.NORTH);

        JPanel centre = new JPanel(new BorderLayout(0, 12));
        centre.setOpaque(false);
        centre.add(defilementEnonce, BorderLayout.NORTH);
        centre.add(Theme.defilementSansCadre(contenuChoix), BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);

        // Bas : message, aide et bouton de validation
        boutonValider.setFocusable(false);
        boutonValider.setEnabled(false);
        boutonValider.addActionListener(e -> valider());
        JLabel aide = Theme.etiquette("Astuce : touches 1 à 4 pour choisir, Entrée pour valider.",
                Font.PLAIN, 13, Theme.TEXTE_DISCRET);
        JPanel zoneBouton = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        zoneBouton.setOpaque(false);
        zoneBouton.add(boutonValider);
        JPanel messages = new JPanel(new BorderLayout(0, 4));
        messages.setOpaque(false);
        messages.add(labelMessage, BorderLayout.NORTH);
        messages.add(aide, BorderLayout.SOUTH);
        JPanel bas = new JPanel(new BorderLayout());
        bas.setOpaque(false);
        bas.add(messages, BorderLayout.CENTER);
        bas.add(zoneBouton, BorderLayout.EAST);
        add(bas, BorderLayout.SOUTH);
    }

    // Touches 1 à 6 pour choisir une proposition, Entrée pour valider
    private void installerRaccourcis() {
        for (int i = 0; i < 6; i++) {
            final int index = i;
            String nom = "choix" + i;
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), nom);
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD1 + i, 0), nom);
            getActionMap().put(nom, new AbstractAction() {
                private static final long serialVersionUID = 1L;

                @Override
                public void actionPerformed(ActionEvent e) {
                    selectionner(index);
                }
            });
        }
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "valider");
        getActionMap().put("valider", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                valider();
            }
        });
    }

    // ----- Démarrage et arrêt -----

    // Prépare le quiz de la leçon (toutes ses questions, dans un ordre aléatoire) et lance le chronomètre.
    // dureeImposee : 0 = durée normale du quiz ; sinon une durée en secondes (utile pour les tests).
    // Lève IllegalArgumentException si la leçon n'a aucune question.
    public void demarrer(Cours lecon, int dureeImposee) {
        int disponibles = contexte.getQuestions().getNombreQuestionsParLecon(lecon);
        quiz = contexte.getQuizService().creerQuiz(lecon, disponibles);
        if (dureeImposee > 0) {
            deroulement = new DeroulementQuiz(quiz, dureeImposee);
        } else {
            deroulement = new DeroulementQuiz(quiz);
        }
        labelTitre.setText(quiz.getTitre());
        afficherQuestion();
        minuteur = new Timer(INTERVALLE_MS, e -> tic());
        minuteur.start();
    }

    // Arrête les chronomètres (quand on quitte l'écran)
    public void arreter() {
        if (minuteur != null) {
            minuteur.stop();
        }
        if (pause != null) {
            pause.stop();
        }
    }

    // ----- Affichage d'une question -----

    private void afficherQuestion() {
        verrouille = false;
        Question question = deroulement.getQuestionCourante();
        labelNumero.setText("Question " + (deroulement.getNumeroCourant() + 1)
                + " / " + deroulement.getNombreQuestions());
        zoneEnonce.setText(question.getEnonce());
        zoneEnonce.setCaretPosition(0);

        zoneChoix.removeAll();
        cartes.clear();
        ArrayList<String> propositions = question.getPropositions();
        // Les cartes ont toutes la même hauteur : plus grande si une proposition est longue
        int plusLongue = 0;
        for (int i = 0; i < propositions.size(); i++) {
            plusLongue = Math.max(plusLongue, propositions.get(i).length());
        }
        int hauteurCarte = plusLongue > 80 ? 84 : 58;
        for (int i = 0; i < propositions.size(); i++) {
            final int index = i;
            String lettre = String.valueOf((char) ('A' + i));
            CarteCliquable carte = new CarteCliquable(null, lettre + ".   " + propositions.get(i),
                    () -> selectionner(index));
            carte.setPreferredSize(new Dimension(100, hauteurCarte));
            cartes.add(carte);
            zoneChoix.add(carte);
        }
        zoneChoix.revalidate();
        zoneChoix.repaint();

        boutonValider.setEnabled(false);
        labelMessage.setText(" ");
        mettreAJourTemps();
    }

    private void mettreAJourTemps() {
        long restantMs = deroulement.getTempsRestantMillis();
        double proportion = restantMs / (deroulement.getDureeParQuestion() * 1000.0);
        barre.setProportion(proportion);
        if (proportion > 0.5) {
            barre.setCouleur(Theme.BLEU);
        } else if (proportion > 0.25) {
            barre.setCouleur(Theme.ORANGE);
        } else {
            barre.setCouleur(Theme.ROUGE);
        }
        labelTemps.setText(deroulement.getTempsRestant() + " s");
    }

    // ----- Actions de l'étudiant -----

    // Choisir (ou changer) la proposition numéro index (0 = la première)
    public void selectionner(int index) {
        if (verrouille || deroulement == null || index >= cartes.size()) {
            return;
        }
        try {
            deroulement.selectionner(index);
        } catch (IllegalStateException e) {
            tic();   // le temps vient peut-être de s'écouler
            return;
        }
        for (int i = 0; i < cartes.size(); i++) {
            cartes.get(i).setSelectionnee(i == index);
        }
        boutonValider.setEnabled(true);
    }

    // Valider définitivement la proposition choisie
    public void valider() {
        if (verrouille || deroulement == null) {
            return;
        }
        if (quiz.getSelection(deroulement.getNumeroCourant()) == Quiz.NON_REPONDUE) {
            return;   // rien n'est choisi : on ne peut pas valider
        }
        boolean validee;
        try {
            validee = deroulement.valider();
        } catch (IllegalStateException e) {
            return;
        }
        if (!validee) {
            tempsEcoule();   // le temps était déjà écoulé
            return;
        }
        verrouille = true;
        suivante();
    }

    // Appelé toutes les 100 ms par le chronomètre
    private void tic() {
        if (verrouille || deroulement == null) {
            return;
        }
        if (deroulement.verifierTemps()) {
            tempsEcoule();
        } else {
            mettreAJourTemps();
        }
    }

    // Le temps est écoulé : la question est verrouillée comme "non répondue"
    private void tempsEcoule() {
        verrouille = true;
        minuteur.stop();
        mettreAJourTemps();
        boutonValider.setEnabled(false);
        for (int i = 0; i < cartes.size(); i++) {
            cartes.get(i).setEnabled(false);
        }
        labelMessage.setText("Temps écoulé ! Cette question est comptée comme non répondue.");
        pause = new Timer(PAUSE_TEMPS_ECOULE_MS, e -> suivante());
        pause.setRepeats(false);
        pause.start();
    }

    // Passe à la question suivante, ou termine le quiz après la dernière
    private void suivante() {
        if (pause != null) {
            pause.stop();
        }
        if (deroulement.estDerniereQuestion()) {
            arreter();
            panneau.afficherResultat(quiz);
        } else {
            deroulement.passerALaSuivante();
            afficherQuestion();
            minuteur.start();
        }
    }

    // ----- Pour les tests -----

    public int getNumeroCourant() {
        return deroulement.getNumeroCourant();
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public String getTexteMessage() {
        return labelMessage.getText();
    }

    public String getTexteNumero() {
        return labelNumero.getText();
    }

    public boolean isBoutonValiderActif() {
        return boutonValider.isEnabled();
    }

    public JComponent getZoneChoix() {
        return zoneChoix;
    }

    public Color getCouleurMessage() {
        return labelMessage.getForeground();
    }
}
