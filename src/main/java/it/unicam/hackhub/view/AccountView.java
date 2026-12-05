package it.unicam.hackhub.view;

import it.unicam.hackhub.controller.AccountController;
import it.unicam.hackhub.model.Utente;

import java.io.PrintStream;

/**
 * View dei casi d'uso Registrazione, Login, Logout e Gestisce il proprio profilo.
 */
public class AccountView extends View {

    private final AccountController controller;

    public AccountView(AccountController controller, PrintStream out) {
        super(out);
        this.controller = controller;
    }

    public Utente registra(String nome, String cognome, String username, String email, String password) {
        return esegui(() -> controller.registra(nome, cognome, username, email, password), "registrazione completata");
    }

    public Utente login(String email, String password) {
        return esegui(() -> controller.login(email, password), "accesso eseguito");
    }

    /** Il logout chiede conferma: se l'utente non conferma la sessione resta attiva. */
    public boolean logout(Utente utente, boolean confermato) {
        if (!confermato) {
            mostraConferma("sessione mantenuta");
            return false;
        }
        return esegui(() -> controller.logout(utente), "logout eseguito: torni all'elenco pubblico degli hackathon");
    }

    public Utente modificaProfilo(Utente utente, String nome, String cognome, String username,
                                  String passwordAttuale, String nuovaPassword) {
        return esegui(() -> controller.modificaProfilo(utente, nome, cognome, username, passwordAttuale, nuovaPassword),
                "profilo aggiornato");
    }
}
