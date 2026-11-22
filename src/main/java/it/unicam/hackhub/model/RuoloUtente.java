package it.unicam.hackhub.model;

/**
 * Qualifica dell'account: determina quali casi d'uso l'utente può avviare.
 */
public enum RuoloUtente {
    UTENTE,
    ORGANIZZATORE,
    GIUDICE,
    MENTORE,
    ADMIN;

    /** Vero per le qualifiche che permettono di far parte dello staff di un hackathon. */
    public boolean isStaff() {
        return this == ORGANIZZATORE || this == GIUDICE || this == MENTORE;
    }
}
