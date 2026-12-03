package it.unicam.hackhub.view;

import it.unicam.hackhub.controller.AccountController;
import it.unicam.hackhub.model.Admin;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Utente;

import java.io.PrintStream;
import java.util.List;
import java.util.UUID;

/**
 * View dell'Admin per il caso d'uso Gestisce privilegi account.
 */
public class AdminView extends View {

    private final AccountController controller;

    public AdminView(AccountController controller, PrintStream out) {
        super(out);
        this.controller = controller;
    }

    public List<Utente> mostraAccount(Admin admin) {
        List<Utente> account = esegui(() -> controller.getAccount(admin), "elenco degli account");
        if (account != null) {
            account.forEach(u -> mostra(u.toString()));
        }
        return account;
    }

    public Utente modificaRuolo(Admin admin, UUID idUtente, RuoloUtente ruolo) {
        return esegui(() -> controller.modificaRuolo(admin, idUtente, ruolo), "privilegi aggiornati");
    }
}
