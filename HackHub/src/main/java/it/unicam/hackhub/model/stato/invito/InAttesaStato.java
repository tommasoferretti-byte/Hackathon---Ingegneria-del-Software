package it.unicam.hackhub.model.stato.invito;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Invito;

/**
 * Unico stato in cui l'invito può essere accettato o rifiutato. Se la scadenza è trascorsa,
 * un tentativo di accettazione porta l'invito nello stato Scaduto.
 */
public class InAttesaStato implements StatoInvito {

    @Override
    public void accetta(Invito invito) {
        if (invito.isScaduto()) {
            invito.setStato(new ScadutoStato());
            throw new HackHubException("Invito scaduto");
        }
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
