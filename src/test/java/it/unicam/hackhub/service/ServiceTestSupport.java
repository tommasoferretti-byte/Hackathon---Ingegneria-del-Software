package it.unicam.hackhub.service;

import it.unicam.hackhub.model.DatiHackathon;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.memoria.HackathonRepositoryInMemoria;
import it.unicam.hackhub.repository.memoria.InvitoRepositoryInMemoria;
import it.unicam.hackhub.repository.memoria.TeamRepositoryInMemoria;
import it.unicam.hackhub.repository.memoria.UtenteRepositoryInMemoria;
import it.unicam.hackhub.util.Orologio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Base dei test sui servizi: collega servizi e repository in memoria e prepara gli attori principali.
 */
public abstract class ServiceTestSupport {

    protected static final ZoneId ZONA = ZoneId.of("Europe/Rome");
    protected static final String PASSWORD = "password123";
    protected static final LocalDateTime DOPO_SCADENZA_ISCRIZIONI = LocalDateTime.of(2026, 3, 12, 9, 0);
    protected static final LocalDateTime DOPO_FINE = LocalDateTime.of(2026, 3, 15, 9, 0);

    protected AccountService account;
    protected TeamService teamService;
    protected HackathonService hackathonService;

    protected Utente admin;
    protected Utente organizzatore;
    protected Utente giudice;
    protected Utente mentore;

    @BeforeEach
    void preparaPiattaforma() {
        vaiA(LocalDateTime.of(2026, 3, 1, 10, 0));
        UtenteRepositoryInMemoria utenti = new UtenteRepositoryInMemoria();
        account = new AccountService(utenti);
        teamService = new TeamService(new TeamRepositoryInMemoria(), new InvitoRepositoryInMemoria(), utenti);
        hackathonService = new HackathonService(new HackathonRepositoryInMemoria());

        admin = registra("admin");
        admin.setRuolo(RuoloUtente.ADMIN);
        organizzatore = registra("org", RuoloUtente.ORGANIZZATORE);
        giudice = registra("giudice", RuoloUtente.GIUDICE);
        mentore = registra("mentore", RuoloUtente.MENTORE);
    }

    @AfterEach
    void ripristinaOrologio() {
        Orologio.ripristina();
    }

    protected static void vaiA(LocalDateTime data) {
        Orologio.imposta(Clock.fixed(data.atZone(ZONA).toInstant(), ZONA));
    }

    protected Utente registra(String username) {
        return account.registra(username, "Test", username, username + "@test.it", PASSWORD);
    }

    protected Utente registra(String username, RuoloUtente ruolo) {
        Utente utente = registra(username);
        utente.setRuolo(ruolo);
        return utente;
    }

    protected static DatiHackathon datiHackathon() {
        return new DatiHackathon("Test Hack", "Regolamento", LocalDateTime.of(2026, 3, 10, 23, 59),
                LocalDate.of(2026, 3, 12), LocalDate.of(2026, 3, 14), "Camerino", 1000, 3);
    }

    protected Hackathon creaHackathon() {
        return hackathonService.creaHackathon(organizzatore, datiHackathon(), giudice, List.of(mentore));
    }
}
