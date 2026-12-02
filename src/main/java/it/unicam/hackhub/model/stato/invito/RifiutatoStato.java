package it.unicam.hackhub.model.stato.invito;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Invito;

public class RifiutatoStato implements StatoInvito {

    @Override
    public void accetta(Invito invito) {
        throw new HackHubException("L'invito è stato rifiutato");
    }

    @Override
    public void rifiuta(Invito invito) {
        throw new HackHubException("L'invito è già stato rifiutato");
    }

    @Override
    public String getNome() {
        return "RIFIUTATO";
    }
}
