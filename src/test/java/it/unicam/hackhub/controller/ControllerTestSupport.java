package it.unicam.hackhub.controller;

import it.unicam.hackhub.model.Admin;
import it.unicam.hackhub.model.DatiHackathon;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.InvitoRepository;
import it.unicam.hackhub.repository.RichiestaSupportoRepository;
import it.unicam.hackhub.repository.SottomissioneRepository;
import it.unicam.hackhub.repository.TeamRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.util.Cifratura;
import it.unicam.hackhub.util.Orologio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Supporto comune ai test dei controller: contesto Spring con database H2, controller e repository
 * iniettati, attori dello staff già pronti e orologio simulato. Ogni test viene eseguito in una
 * transazione annullata al termine, così i test non si influenzano tra loro.
 */
@SpringBootTest
@Transactional
abstract class ControllerTestSupport {

    static final ZoneId ZONA = ZoneId.of("Europe/Rome");
    static final String PASSWORD = "password123";
    static final LocalDateTime DOPO_SCADENZA_ISCRIZIONI = LocalDateTime.of(2026, 3, 11, 9, 0);
    static final LocalDateTime DOPO_FINE = LocalDateTime.of(2026, 3, 15, 9, 0);

    @Autowired
    protected UtenteRepository utenti;
    @Autowired
    protected TeamRepository teams;
    @Autowired
    protected InvitoRepository inviti;
    @Autowired
    protected HackathonRepository hackathons;
    @Autowired
    protected SottomissioneRepository sottomissioni;
    @Autowired
    protected RichiestaSupportoRepository richieste;

    @Autowired
    protected AccountController account;
    @Autowired
    protected TeamController teamController;
    @Autowired
    protected HackathonController hackathonController;
    @Autowired
    protected SottomissioneController sottomissioneController;
    @Autowired
    protected SupportoController supportoController;

    protected Admin admin;
    protected Utente organizzatore;
    protected Utente giudice;
    protected Utente mentore;

    @BeforeEach
    void preparaAttori() {
        vaiA(LocalDateTime.of(2026, 3, 1, 10, 0));
        admin = new Admin("Admin", "Test", "admin", "admin@test.it", Cifratura.hash(PASSWORD));
        utenti.salva(admin);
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
        account.modificaRuolo(admin, utente.getIdUtente(), ruolo);
        return utente;
    }

    protected static DatiHackathon datiHackathon() {
        return new DatiHackathon("Hack", "Regolamento", LocalDateTime.of(2026, 3, 10, 23, 59),
                LocalDate.of(2026, 3, 12), LocalDate.of(2026, 3, 14), "Camerino", 1000, 3);
    }

    protected Hackathon creaHackathon() {
        return hackathonController.creaHackathon(organizzatore, datiHackathon(), giudice.getIdUtente(),
                List.of(mentore.getIdUtente()));
    }

    /** Crea un team con il leader indicato e i membri che accettano l'invito. */
    protected Team creaTeam(String nome, Utente leader, Utente... membri) {
        Team team = teamController.creaTeam(leader, nome, "desc");
        for (Utente membro : membri) {
            teamController.accettaInvito(membro, teamController.invitaUtente(leader, membro.getEmail()).getIdInvito());
        }
        return team;
    }

    /** Porta l'hackathon in corso con il team indicato iscritto. */
    protected Hackathon hackathonInCorso(Team team) {
        Hackathon hackathon = creaHackathon();
        teamController.iscriviTeam(team.getLeader(), hackathon.getIdHackathon());
        vaiA(DOPO_SCADENZA_ISCRIZIONI.plusDays(1));
        hackathonController.avanzaStato(organizzatore, hackathon.getIdHackathon());
        return hackathon;
    }
}
