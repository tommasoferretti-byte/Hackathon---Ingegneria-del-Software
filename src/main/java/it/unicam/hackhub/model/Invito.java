package it.unicam.hackhub.model;

import it.unicam.hackhub.model.stato.invito.InAttesaStato;
import it.unicam.hackhub.model.stato.invito.StatoInvito;
import it.unicam.hackhub.util.Orologio;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Invito di un membro del team a un altro utente. Contesto del pattern State: accettazione e
 * rifiuto sono delegati allo stato corrente ({@link StatoInvito}).
 */
public class Invito {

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
        return idInvito;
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
