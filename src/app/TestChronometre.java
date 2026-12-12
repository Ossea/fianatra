package app;

import service.Chronometre;

/**
 * Programme de test du Jour 8 : la classe Chronometre.
 * Il dure environ 5 secondes. Thread.sleep(ms) met le programme en pause pendant
 * ms millisecondes : on s'en sert ici seulement pour laisser le temps s'écouler.
 * On peut supprimer ce fichier plus tard. Lancez-le avec Run As > Java Application.
 */
public class TestChronometre {

    public static void main(String[] args) throws InterruptedException {
        Chronometre chrono = new Chronometre(2);
        System.out.println("Avant le démarrage : démarré ? " + chrono.estDemarre()
                + " | temps écoulé : " + chrono.getTempsEcouleMillis() + " ms | expiré ? " + chrono.estExpire());

        chrono.demarrer();
        System.out.println("Juste après le démarrage : temps restant = " + chrono.getTempsRestantSecondes()
                + " s | en cours ? " + chrono.estEnCours() + " | expiré ? " + chrono.estExpire());

        Thread.sleep(1200);
        System.out.println("Après 1,2 s : temps restant = " + chrono.getTempsRestantSecondes()
                + " s | expiré ? " + chrono.estExpire());

        Thread.sleep(1000);
        System.out.println("Après 2,2 s : temps restant = " + chrono.getTempsRestantSecondes()
                + " s | expiré ? " + chrono.estExpire() + " | en cours ? " + chrono.estEnCours());

        // Arrêt : le temps écoulé est figé
        Chronometre autre = new Chronometre(3);
        autre.demarrer();
        Thread.sleep(500);
        autre.arreter();
        long figeAvant = autre.getTempsEcouleMillis();
        Thread.sleep(500);
        long figeApres = autre.getTempsEcouleMillis();
        System.out.println();
        System.out.println("Chrono arrêté : le temps est figé ? " + (figeAvant == figeApres)
                + " | expiré ? " + autre.estExpire());

        // Refus
        System.out.println();
        try {
            new Chronometre(0);
            System.out.println("(Cette ligne ne devrait jamais s'afficher)");
        } catch (IllegalArgumentException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
    }
}
