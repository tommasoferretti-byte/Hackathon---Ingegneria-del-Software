package it.unicam.hackhub.view;

import it.unicam.hackhub.controller.AccountController;
import it.unicam.hackhub.model.Utente;

import java.io.PrintStream;

/**
 * View dei casi d'uso Registrazione e Login.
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
}
