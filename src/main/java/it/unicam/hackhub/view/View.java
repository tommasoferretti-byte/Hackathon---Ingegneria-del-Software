package it.unicam.hackhub.view;

import it.unicam.hackhub.exception.HackHubException;

import java.io.PrintStream;
import java.util.function.Supplier;

/**
 * Base comune delle view a riga di comando: inoltra le richieste dell'attore al controller e
 * mostra la conferma o, nei flussi alternativi, il messaggio di errore.
 */
public abstract class View {

    protected final PrintStream out;

    protected View(PrintStream out) {
        this.out = out;
    }

    public void mostraConferma(String messaggio) {
        out.println("  OK  " + messaggio);
    }

    public void mostraErrore(String messaggio) {
        out.println("  x   " + messaggio);
    }

    protected void mostra(String riga) {
        out.println("      " + riga);
    }

    /** Esegue l'operazione: in caso di successo mostra la conferma e restituisce il risultato, altrimenti l'errore e {@code null}. */
    protected <T> T esegui(Supplier<T> operazione, String conferma) {
        try {
            T risultato = operazione.get();
            mostraConferma(conferma);
            return risultato;
        } catch (HackHubException e) {
            mostraErrore(e.getMessage());
            return null;
        }
    }

    protected boolean esegui(Runnable operazione, String conferma) {
        try {
            operazione.run();
            mostraConferma(conferma);
            return true;
        } catch (HackHubException e) {
            mostraErrore(e.getMessage());
            return false;
        }
    }
}
