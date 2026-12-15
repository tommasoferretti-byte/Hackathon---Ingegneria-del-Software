package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Orologio;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Esito dell'erogazione del premio tramite il Sistema di Pagamento. L'IUV è il codice univoco
 * della posizione debitoria creata su PagoPA.
 */
@Entity
@Table(name = "pagamenti")
public class Pagamento extends Entita {

    private String iuv;
    private double importo;
    private LocalDateTime data;

    @Enumerated(EnumType.STRING)
    private EsitoPagamento esito;

    protected Pagamento() {
        // richiesto da JPA
    }

    public Pagamento(String iuv, double importo, EsitoPagamento esito) {
        this.iuv = iuv;
        this.importo = importo;
        this.data = Orologio.adesso();
        this.esito = esito;
    }

    public boolean isEseguito() {
        return esito == EsitoPagamento.ESEGUITO;
    }

    public UUID getIdPagamento() {
        return getId();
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
