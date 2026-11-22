package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Cifratura;
import it.unicam.hackhub.util.Orologio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Base dei test sul modello di dominio: crea oggetti di prova e controlla l'orologio simulato.
 */
abstract class ModelloTestSupport {

    static final ZoneId ZONA = ZoneId.of("Europe/Rome");
    static final LocalDateTime INIZIO_TEST = LocalDateTime.of(2026, 3, 1, 10, 0);

    @BeforeEach
    void impostaOrologio() {
        vaiA(INIZIO_TEST);
    }

    @AfterEach
    void ripristinaOrologio() {
        Orologio.ripristina();
    }

    static void vaiA(LocalDateTime data) {
        Orologio.imposta(Clock.fixed(data.atZone(ZONA).toInstant(), ZONA));
    }

    static Utente utente(String username) {
        return new Utente(username, "Test", username, username + "@test.it", Cifratura.hash("password123"));
    }

    static Utente utente(String username, RuoloUtente ruolo) {
        Utente u = utente(username);
        u.setRuolo(ruolo);
        return u;
    }

    /** Hackathon con iscrizioni fino al 10/03, svolgimento dal 12/03 al 14/03, team di massimo 3 membri. */
    static Hackathon hackathon() {
        DatiHackathon dati = new DatiHackathon("Test Hack", "Regolamento", LocalDateTime.of(2026, 3, 10, 23, 59),
                LocalDate.of(2026, 3, 12), LocalDate.of(2026, 3, 14), "Camerino", 1000, 3);
        Hackathon h = new Hackathon(dati, utente("org", RuoloUtente.ORGANIZZATORE));
        h.assegnaStaff(utente("giudice", RuoloUtente.GIUDICE), List.of(utente("mentore", RuoloUtente.MENTORE)));
        return h;
    }
}
