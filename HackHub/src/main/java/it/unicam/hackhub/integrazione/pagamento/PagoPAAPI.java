package it.unicam.hackhub.integrazione.pagamento;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulazione del Sistema di Pagamento PagoPA (Adaptee del pattern Adapter): prima si crea una
 * posizione identificata da un IUV, poi si esegue il versamento.
 */
public class PagoPAAPI {

    private final Map<String, Double> posizioni = new HashMap<>();

    /** Crea la posizione e restituisce lo IUV (Identificativo Univoco di Versamento). */
    public String creaPosizione(String beneficiario, double importo, String causale) {
        String iuv = String.format("%017d", ThreadLocalRandom.current().nextLong(1_000_000_000_000_000L));
        posizioni.put(iuv, importo);
        return iuv;
    }

    /** Esegue il versamento: riesce solo per una posizione esistente con importo positivo. */
    public boolean eseguiVersamento(String iuv) {
        Double importo = posizioni.remove(iuv);
        return importo != null && importo > 0;
    }
}
