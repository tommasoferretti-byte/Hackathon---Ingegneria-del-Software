package it.unicam.hackhub.controller;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Call;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.RichiestaSupporto;
import it.unicam.hackhub.model.Segnalazione;
import it.unicam.hackhub.model.StatoIscrizione;
import it.unicam.hackhub.model.StatoRichiesta;
import it.unicam.hackhub.model.StatoSegnalazione;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Il calendario esterno simulato ricorda gli eventi prenotati: il contesto viene ricreato dopo ogni test
 * perché gli slot occupati da un test non influenzino gli altri.
 */
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SupportoControllerTest extends ControllerTestSupport {

    private static final LocalDateTime ORA_CALL = LocalDateTime.of(2026, 3, 12, 15, 0);

    private Utente alice;
    private Utente bruno;
    private Team alfa;

    @BeforeEach
    void preparaTeam() {
        alice = registra("alice");
        bruno = registra("bruno");
        alfa = creaTeam("Alfa", alice, bruno);
    }

    @Test
    void soloIlLeaderChiedeSupportoEdSoloConLHackathonInCorso() {
        Hackathon hackathon = creaHackathon();
        teamController.iscriviTeam(alice, hackathon.getIdHackathon());

        assertThrows(HackHubException.class, () -> supportoController.creaRichiesta(alice, "Aiuto"));
        vaiA(DOPO_SCADENZA_ISCRIZIONI);
        hackathonController.avanzaStato(organizzatore, hackathon.getIdHackathon());
        assertThrows(AccessoNegatoException.class, () -> supportoController.creaRichiesta(bruno, "Aiuto"));
        RichiestaSupporto richiesta = supportoController.creaRichiesta(alice, "Problemi con il deploy");

        assertTrue(richiesta.isAperta());
        assertEquals(List.of(richiesta), supportoController.getRichiesteAperte(mentore, hackathon.getIdHackathon()));
        assertThrows(AccessoNegatoException.class,
                () -> supportoController.getRichiesteAperte(giudice, hackathon.getIdHackathon()));
    }

    @Test
    void ilMentorePianificaLaCallTramiteIlCalendario() {
        Hackathon hackathon = hackathonInCorso(alfa);
        RichiestaSupporto richiesta = supportoController.creaRichiesta(alice, "Problemi con il deploy");

        Call call = supportoController.pianificaCall(mentore, richiesta.getIdRichiesta(), ORA_CALL, 30);

        assertTrue(call.getLink().startsWith("https://meet.google.com/"));
        assertEquals(StatoRichiesta.CHIUSA, richiesta.getStato());
        assertEquals(mentore, richiesta.getMentore());
        assertTrue(supportoController.getRichiesteAperte(mentore, hackathon.getIdHackathon()).isEmpty());
        assertThrows(HackHubException.class,
                () -> supportoController.pianificaCall(mentore, richiesta.getIdRichiesta(), ORA_CALL.plusHours(2), 30));
    }

    @Test
    void unoSlotOccupatoONelPassatoNonVienePrenotato() {
        hackathonInCorso(alfa);
        Utente carla = registra("carla");
        Team beta = teamController.creaTeam(carla, "Beta", "desc");
        RichiestaSupporto prima = supportoController.creaRichiesta(alice, "Prima richiesta");
        supportoController.pianificaCall(mentore, prima.getIdRichiesta(), ORA_CALL, 60);
        RichiestaSupporto seconda = supportoController.creaRichiesta(alice, "Seconda richiesta");

        assertThrows(HackHubException.class,
                () -> supportoController.pianificaCall(mentore, seconda.getIdRichiesta(), ORA_CALL.plusMinutes(30), 30));
        assertTrue(seconda.isAperta());
        assertThrows(HackHubException.class,
                () -> supportoController.pianificaCall(mentore, seconda.getIdRichiesta(), ORA_CALL.minusDays(5), 30));
        assertThrows(AccessoNegatoException.class,
                () -> supportoController.pianificaCall(giudice, seconda.getIdRichiesta(), ORA_CALL.plusHours(3), 30));
        assertFalse(beta.haIscrizioneAttiva());
    }

    @Test
    void ilMentoreSegnalaUnTeamIscrittoELOrganizzatoreLoSqualifica() {
        Hackathon hackathon = hackathonInCorso(alfa);
        UUID id = hackathon.getIdHackathon();

        assertThrows(AccessoNegatoException.class, () -> supportoController.segnalaTeam(giudice, id, alfa.getIdTeam(), "x"));
        assertThrows(HackHubException.class, () -> supportoController.segnalaTeam(mentore, id, alfa.getIdTeam(), " "));
        Segnalazione segnalazione = supportoController.segnalaTeam(mentore, id, alfa.getIdTeam(), "Codice copiato");
        assertThrows(AccessoNegatoException.class, () -> supportoController.getSegnalazioni(mentore, id));
        assertEquals(List.of(segnalazione), supportoController.getSegnalazioni(organizzatore, id));

        Iscrizione iscrizione = supportoController.squalificaTeam(organizzatore, id, segnalazione.getIdSegnalazione());

        assertEquals(StatoSegnalazione.ACCOLTA, segnalazione.getStato());
        assertEquals(StatoIscrizione.SQUALIFICATA, iscrizione.getStato());
        assertFalse(alfa.haIscrizioneAttiva());
        assertThrows(HackHubException.class,
                () -> supportoController.squalificaTeam(organizzatore, id, segnalazione.getIdSegnalazione()));
    }

    @Test
    void unaSegnalazioneInfondataVieneArchiviataENonSiSegnalaUnTeamNonIscritto() {
        Hackathon hackathon = hackathonInCorso(alfa);
        UUID id = hackathon.getIdHackathon();
        Team beta = teamController.creaTeam(registra("carla"), "Beta", "desc");
        Segnalazione segnalazione = supportoController.segnalaTeam(mentore, id, alfa.getIdTeam(), "Sospetto");

        supportoController.archiviaSegnalazione(organizzatore, id, segnalazione.getIdSegnalazione());

        assertEquals(StatoSegnalazione.ARCHIVIATA, segnalazione.getStato());
        assertTrue(alfa.haIscrizioneAttiva());
        assertThrows(HackHubException.class, () -> supportoController.segnalaTeam(mentore, id, beta.getIdTeam(), "x"));
    }
}
