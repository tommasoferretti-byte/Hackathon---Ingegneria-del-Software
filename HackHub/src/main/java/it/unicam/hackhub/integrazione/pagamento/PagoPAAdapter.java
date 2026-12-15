package it.unicam.hackhub.integrazione.pagamento;

import it.unicam.hackhub.model.EsitoPagamento;
import it.unicam.hackhub.model.Pagamento;
import it.unicam.hackhub.model.Utente;
import org.springframework.stereotype.Component;

/**
 * Adapter: traduce l'erogazione del premio nelle due chiamate di PagoPA (creazione della
 * posizione e versamento) e ne restituisce l'esito come {@link Pagamento}.
 */
@Component
public class PagoPAAdapter implements PagamentoService {

    private final PagoPAAPI api;

    public PagoPAAdapter(PagoPAAPI api) {
        this.api = api;
    }

    @Override
    public Pagamento erogaPremio(Utente beneficiario, double importo) {
        String iuv = api.creaPosizione(beneficiario.getEmail(), importo, "Premio hackathon HackHub");
        boolean esito = api.eseguiVersamento(iuv);
        return new Pagamento(iuv, importo, esito ? EsitoPagamento.ESEGUITO : EsitoPagamento.RIFIUTATO);
    }
}
