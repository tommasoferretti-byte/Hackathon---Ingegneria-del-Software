package it.unicam.hackhub.model.stato.invito;

import it.unicam.hackhub.model.Invito;

/**
 * Interfaccia State del pattern State applicato all'invito: ogni stato concreto decide come
 * reagire alle richieste di accettazione e di rifiuto.
 */
public interface StatoInvito {

    void accetta(Invito invito);

    void rifiuta(Invito invito);

    String getNome();
}
