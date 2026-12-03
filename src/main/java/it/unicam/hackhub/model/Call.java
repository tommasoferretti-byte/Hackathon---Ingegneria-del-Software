package it.unicam.hackhub.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Videochiamata tra un mentore e un team, prenotata sul calendario esterno.
 */
public class Call {

    private final UUID idCall;
    private final LocalDateTime dataOra;
    private final int durataMinuti;
    private final String link;

    public Call(LocalDateTime dataOra, int durataMinuti, String link) {
        this.idCall = UUID.randomUUID();
        this.dataOra = dataOra;
        this.durataMinuti = durataMinuti;
        this.link = link;
    }

    public UUID getIdCall() {
        return idCall;
    }

    public LocalDateTime getDataOra() {
        return dataOra;
    }

    public int getDurataMinuti() {
        return durataMinuti;
    }

    public String getLink() {
        return link;
    }

    @Override
    public String toString() {
        return "call del " + dataOra + " (" + durataMinuti + " minuti) " + link;
    }
}
