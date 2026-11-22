package it.unicam.hackhub.model;

import it.unicam.hackhub.model.stato.invito.InAttesaStato;
import it.unicam.hackhub.model.stato.invito.StatoInvito;
import it.unicam.hackhub.util.Orologio;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Invito a unirsi a un team.
 * <p>
 * Contesto del pattern State: il comportamento di {@link #accetta()} e {@link #rifiuta()} dipende
 * dallo stato corrente, a cui l'invito delega la richiesta.
 */
public class Invito {

    /** Giorni a disposizione del destinatario per rispondere. */
    public static final int GIORNI_VALIDITA = 7;

    private final UUID idInvito;
    private final LocalDateTime dataInvio;
    private final LocalDateTime dataScadenza;
    private StatoInvito stato;
    private final Utente mittente;
    private final Utente destinatario;
    private final Team team;

    public Invito(Utente mittente, Utente destinatario, Team team) {
        this.idInvito = UUID.randomUUID();
        this.mittente = mittente;
        this.destinatario = destinatario;
        this.team = team;
        this.dataInvio = Orologio.adesso();
        this.dataScadenza = dataInvio.plusDays(GIORNI_VALIDITA);
        this.stato = new InAttesaStato();
    }

    public void accetta() {
        stato.accetta(this);
    }

    public void rifiuta() {
        stato.rifiuta(this);
    }

    /** Vero se il termine per rispondere è trascorso. */
    public boolean verificaScadenza() {
        return Orologio.adesso().isAfter(dataScadenza);
    }

    public boolean isInAttesa() {
        return stato instanceof InAttesaStato;
    }

    /** Usato dagli stati concreti per effettuare la transizione. */
    public void setStato(StatoInvito stato) {
        this.stato = stato;
    }

    public UUID getIdInvito() {
        return idInvito;
    }

    public LocalDateTime getDataInvio() {
        return dataInvio;
    }

    public LocalDateTime getDataScadenza() {
        return dataScadenza;
    }

    public StatoInvito getStato() {
        return stato;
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
        return "Invito al team " + team.getNome() + " da @" + mittente.getUsername() + " [" + stato.getNome() + "]";
    }
}
