package service;

/**
 * Un chronomètre à rebours : il compte le temps écoulé depuis son démarrage
 * et indique le temps restant ou si le temps est écoulé.
 * Il ne bloque jamais le programme : il ne fait que mesurer. C'est le programme
 * qui l'interroge quand il en a besoin (la console maintenant, l'interface
 * graphique avec un Timer Swing au Jour 11).
 */
public class Chronometre {

    private int dureeSecondes;
    private long debutNanos;      // moment du démarrage
    private long arretNanos;      // moment de l'arrêt
    private boolean demarre = false;
    private boolean arrete = false;

    public Chronometre(int dureeSecondes) {
        if (dureeSecondes < 1) {
            throw new IllegalArgumentException("La durée du chronomètre doit être d'au moins 1 seconde.");
        }
        this.dureeSecondes = dureeSecondes;
    }

    // Démarre (ou redémarre) le chronomètre.
    // System.nanoTime() est une horloge faite pour mesurer des durées : elle ne
    // change pas si l'utilisateur modifie l'heure de l'ordinateur.
    public void demarrer() {
        debutNanos = System.nanoTime();
        demarre = true;
        arrete = false;
    }

    // Arrête le chronomètre : le temps écoulé est alors figé
    public void arreter() {
        if (demarre && !arrete) {
            arretNanos = System.nanoTime();
            arrete = true;
        }
    }

    public int getDureeSecondes() {
        return dureeSecondes;
    }

    // Temps écoulé en millisecondes (0 si le chronomètre n'a pas démarré)
    public long getTempsEcouleMillis() {
        if (!demarre) {
            return 0;
        }
        long fin = arrete ? arretNanos : System.nanoTime();
        return (fin - debutNanos) / 1_000_000;
    }

    // Temps restant en secondes, arrondi vers le haut : il reste 24,3 s -> on affiche 25
    public int getTempsRestantSecondes() {
        long restantMillis = dureeSecondes * 1000L - getTempsEcouleMillis();
        if (restantMillis <= 0) {
            return 0;
        }
        return (int) ((restantMillis + 999) / 1000);
    }

    // Vrai si la durée est dépassée
    public boolean estExpire() {
        return demarre && getTempsEcouleMillis() >= dureeSecondes * 1000L;
    }

    public boolean estDemarre() {
        return demarre;
    }

    public boolean estEnCours() {
        return demarre && !arrete && !estExpire();
    }
}
