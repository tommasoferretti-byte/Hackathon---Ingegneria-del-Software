package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Orologio;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Esito dell'erogazione del premio tramite il Sistema di Pagamento. L'IUV è il codice univoco
 * della posizione debitoria creata su PagoPA.
 */
public class Pagamento {

    private final UUID idPagamento;
    private final String iuv;
    private final double importo;
    private final LocalDateTime data;
    private final EsitoPagamento esito;

    public Pagamento(String iuv, double importo, EsitoPagamento esito) {
        this.idPagamento = UUID.randomUUID();
        this.iuv = iuv;
        this.importo = importo;
        this.data = Orologio.adesso();
        this.esito = esito;
    }

    public boolean isEseguito() {
        return esito == EsitoPagamento.ESEGUITO;
    }

    public UUID getIdPagamento() {
        return idPagamento;
    }

    public String getIuv() {
        return iuv;
    }

    public double getImporto() {
        return importo;
    }

    public LocalDateTime getData() {
        return data;
    }

    public EsitoPagamento getEsito() {
        return esito;
    }

    @Override
    public String toString() {
        return String.format("%.2f", importo) + " EUR, IUV " + iuv + " [" + esito + "]";
    }
}
