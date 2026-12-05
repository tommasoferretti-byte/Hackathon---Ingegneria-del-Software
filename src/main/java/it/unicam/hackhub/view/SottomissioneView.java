package it.unicam.hackhub.view;

import it.unicam.hackhub.controller.SottomissioneController;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.model.Valutazione;

import java.io.PrintStream;
import java.util.List;
import java.util.UUID;

/**
 * View dei casi d'uso sulle sottomissioni.
 */
public class SottomissioneView extends View {

    private final SottomissioneController controller;

    public SottomissioneView(SottomissioneController controller, PrintStream out) {
        super(out);
        this.controller = controller;
    }

    public Sottomissione inviaSottomissione(Utente utente, String titolo, String descrizione, String link) {
        return esegui(() -> controller.inviaSottomissione(utente, titolo, descrizione, link), "sottomissione inviata");
    }

    public Sottomissione modificaSottomissione(Utente utente, String titolo, String descrizione, String link) {
        return esegui(() -> controller.modificaSottomissione(utente, titolo, descrizione, link),
                "sottomissione aggiornata");
    }

    /** Per ogni sottomissione: titolo, team e link. */
    public List<Sottomissione> mostraSottomissioni(Utente utente, UUID idHackathon) {
        List<Sottomissione> sottomissioni = esegui(() -> controller.getSottomissioni(utente, idHackathon),
                "sottomissioni dell'hackathon");
        if (sottomissioni != null) {
            sottomissioni.forEach(s -> mostra("- " + s));
        }
        return sottomissioni;
    }

    public Valutazione valutaSottomissione(Utente giudice, UUID idSottomissione, String giudizio, int punteggio) {
        return esegui(() -> controller.valutaSottomissione(giudice, idSottomissione, giudizio, punteggio),
                "valutazione registrata");
    }
}
