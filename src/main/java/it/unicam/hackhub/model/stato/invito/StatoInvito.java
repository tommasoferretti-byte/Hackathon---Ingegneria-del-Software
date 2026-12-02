package it.unicam.hackhub.model.stato.invito;

import it.unicam.hackhub.model.Invito;

/**
 * Stato di un invito (pattern State). Ogni stato concreto decide come reagire all'accettazione
 * e al rifiuto, ed esegue eventualmente il passaggio allo stato successivo.
 */
public interface StatoInvito {

    void accetta(Invito invito);

    void rifiuta(Invito invito);

    String getNome();
}
