package it.unicam.hackhub.integrazione.pagamento;

import it.unicam.hackhub.model.Pagamento;
import it.unicam.hackhub.model.Utente;

/**
 * Interfaccia attesa dalla piattaforma per erogare il premio (Target del pattern Adapter).
 */
public interface PagamentoService {

    Pagamento erogaPremio(Utente beneficiario, double importo);
}
