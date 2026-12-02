package it.unicam.hackhub.model;

/**
 * Ruoli assegnabili a un account. Un utente registrato parte come UTENTE; i ruoli dello staff
 * (organizzatore, giudice, mentore) vengono assegnati dall'Admin.
 */
public enum RuoloUtente {
    UTENTE,
    ORGANIZZATORE,
    GIUDICE,
    MENTORE;

    public boolean isStaff() {
        return this != UTENTE;
    }
}
