package it.unicam.hackhub.model.stato.invito;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Invito;

public class AccettatoStato implements StatoInvito {

    @Override
    public void accetta(Invito invito) {
        throw new HackHubException("L'invito è già stato accettato");
    }

    @Override
    public void rifiuta(Invito invito) {
        throw new HackHubException("L'invito è già stato accettato");
    }

    @Override
    public String getNome() {
        return "ACCETTATO";
    }
}
