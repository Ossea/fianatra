package data;

/**
 * Erreur survenue en parlant à la base de données (pilote absent, fichier inaccessible,
 * requête refusée...). Elle étend RuntimeException : comme IllegalArgumentException,
 * elle n'oblige pas à écrire un try/catch partout. Elle garde la cause d'origine.
 */
public class ErreurBaseDeDonnees extends RuntimeException {

    // Numéro de version exigé par Java pour les exceptions (on peut l'ignorer)
    private static final long serialVersionUID = 1L;

    public ErreurBaseDeDonnees(String message) {
        super(message);
    }

    public ErreurBaseDeDonnees(String message, Throwable cause) {
        super(message, cause);
    }
}
