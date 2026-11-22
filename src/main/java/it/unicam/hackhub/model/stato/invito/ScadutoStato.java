package it.unicam.hackhub.model.stato.invito;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Invito;

/**
 * Stato finale: l'invito è scaduto, ogni ulteriore operazione viene rifiutata.
 */
public class ScadutoStato implements StatoInvito {

    @Override
    public void accetta(Invito invito) {
        throw new HackHubException("Invito scaduto");
    }

    @Override
    public void rifiuta(Invito invito) {
        throw new HackHubException("Invito scaduto");
    }

    @Override
    public String getNome() {
        return "SCADUTO";
    }
}
