package it.unicam.hackhub.model;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Videochiamata tra un mentore e un team, prenotata sul calendario esterno.
 */
@Entity
@Table(name = "chiamate")
public class Call extends Entita {

    private LocalDateTime dataOra;
    private int durataMinuti;
    private String link;

    protected Call() {
        // richiesto da JPA
    }

    public Call(LocalDateTime dataOra, int durataMinuti, String link) {
        this.dataOra = dataOra;
        this.durataMinuti = durataMinuti;
        this.link = link;
    }

    public UUID getIdCall() {
        return getId();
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
