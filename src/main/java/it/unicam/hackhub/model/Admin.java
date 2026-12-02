package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Orologio;

import java.time.LocalDate;

/**
 * Amministratore della piattaforma: un utente che può gestire i privilegi degli altri account.
 */
public class Admin extends Utente {

    private final LocalDate dataNomina;

    public Admin(String nome, String cognome, String username, String email, String passwordHash) {
        super(nome, cognome, username, email, passwordHash);
        this.dataNomina = Orologio.oggi();
    }

    /** Assegna a un utente un nuovo ruolo (caso d'uso Gestisce privilegi account). */
    public void modificaRuolo(Utente utente, RuoloUtente ruolo) {
        utente.setRuolo(ruolo);
    }

    public LocalDate getDataNomina() {
        return dataNomina;
    }

    @Override
    public String toString() {
        return "@" + getUsername() + " (" + getNome() + " " + getCognome() + ", ADMIN)";
    }
}
