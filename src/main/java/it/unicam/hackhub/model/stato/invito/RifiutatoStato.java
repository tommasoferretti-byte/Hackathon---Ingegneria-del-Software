package it.unicam.hackhub.model.stato.invito;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Invito;

/**
 * Stato finale: l'invito è stato rifiutato, ogni ulteriore operazione viene rifiutata.
 */
public class RifiutatoStato implements StatoInvito {

    @Override
    public void accetta(Invito invito) {
        throw new HackHubException("Invito già rifiutato");
    }

    @Override
    public void rifiuta(Invito invito) {
        throw new HackHubException("Invito già rifiutato");
    }

    @Override
    public String getNome() {
        return "RIFIUTATO";
    }
}
