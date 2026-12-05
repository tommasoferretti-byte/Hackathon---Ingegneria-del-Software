package it.unicam.hackhub.model;

import it.unicam.hackhub.model.stato.invito.InAttesaStato;
import it.unicam.hackhub.model.stato.invito.StatoInvito;
import it.unicam.hackhub.model.stato.invito.StatoInvitoConverter;
import it.unicam.hackhub.util.Orologio;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Invito di un membro del team a un altro utente. Contesto del pattern State: accettazione e
 * rifiuto sono delegati allo stato corrente ({@link StatoInvito}), salvato come testo grazie a
 * {@link StatoInvitoConverter}.
 */
@Entity
@Table(name = "inviti")
public class Invito extends Entita {

    public static final int GIORNI_VALIDITA = 7;

    private LocalDateTime dataInvio;
    private LocalDateTime dataScadenza;

    @Convert(converter = StatoInvitoConverter.class)
    private StatoInvito stato;

    @ManyToOne(optional = false)
    private Utente mittente;

    @ManyToOne(optional = false)
    private Utente destinatario;

    @ManyToOne(optional = false)
    private Team team;

    protected Invito() {
        // richiesto da JPA
    }

    public Invito(Utente mittente, Utente destinatario, Team team) {
        this.dataInvio = Orologio.adesso();
        this.dataScadenza = dataInvio.plusDays(GIORNI_VALIDITA);
        this.stato = new InAttesaStato();
        this.mittente = mittente;
        this.destinatario = destinatario;
        this.team = team;
    }

    public void accetta() {
        stato.accetta(this);
    }

    public void rifiuta() {
        stato.rifiuta(this);
    }

    public boolean isScaduto() {
        return Orologio.adesso().isAfter(dataScadenza);
    }

    public boolean isInAttesa() {
        return stato instanceof InAttesaStato;
    }

    /** Usato dagli stati concreti per effettuare la transizione. */
    public void setStato(StatoInvito stato) {
        this.stato = stato;
    }

    public StatoInvito getStato() {
        return stato;
    }

    public UUID getIdInvito() {
        return getId();
    }

    public LocalDateTime getDataInvio() {
        return dataInvio;
    }

    public LocalDateTime getDataScadenza() {
        return dataScadenza;
    }

    public Utente getMittente() {
        return mittente;
    }

    public Utente getDestinatario() {
        return destinatario;
    }

    public Team getTeam() {
        return team;
    }

    @Override
    public String toString() {
        return "Invito da @" + mittente.getUsername() + " a @" + destinatario.getUsername()
                + " per il team " + team.getNome() + " [" + stato.getNome() + "]";
    }
}
