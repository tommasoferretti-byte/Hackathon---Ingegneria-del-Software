package it.unicam.hackhub.model.stato.invito;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Invito;

/**
 * Stato iniziale dell'invito: è l'unico in cui accettazione e rifiuto sono consentiti.
 */
public class InAttesaStato implements StatoInvito {

    @Override
    public void accetta(Invito invito) {
        if (invito.verificaScadenza()) {
            invito.setStato(new ScadutoStato());
            throw new HackHubException("L'invito è scaduto");
        }
        // Team controlla che l'utente sia libero e che ci sia posto (Information Expert)
        invito.getTeam().aggiungiMembro(invito.getDestinatario());
        invito.setStato(new AccettatoStato());
    }

    @Override
    public void rifiuta(Invito invito) {
        invito.setStato(new RifiutatoStato());
    }

    @Override
    public String getNome() {
        return "IN_ATTESA";
    }
}
