package it.unicam.hackhub.service;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.integrazione.calendar.GoogleCalendarAPI;
import it.unicam.hackhub.integrazione.calendar.GoogleCalendarAdapter;
import it.unicam.hackhub.model.Call;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.RichiestaSupporto;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Segnalazione;
import it.unicam.hackhub.model.StatoIscrizione;
import it.unicam.hackhub.model.StatoRichiesta;
import it.unicam.hackhub.model.StatoSegnalazione;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupportoServiceTest extends ServiceTestSupport {

    private static final LocalDateTime SLOT = LocalDateTime.of(2026, 3, 12, 15, 0);

    private SupportoService supporto;
    private Hackathon hackathon;
    private Utente alice;
    private Team alfa;

    @BeforeEach
    void preparaHackathonInCorso() {
        supporto = new SupportoService(new GoogleCalendarAdapter(new GoogleCalendarAPI()));
        hackathon = creaHackathon();
        alice = registra("alice");
        alfa = teamService.creaTeam(alice, "Alfa", "desc");
        teamService.iscriviTeam(alice, hackathon);
    }

    @Test
    void leRichiesteSiInvianoSoloDuranteLHackathon() {
        assertThrows(HackHubException.class, () -> supporto.creaRichiesta(alice, "Aiuto"));
        avviaHackathon();
        assertThrows(HackHubException.class, () -> supporto.creaRichiesta(alice, " "));

        RichiestaSupporto richiesta = supporto.creaRichiesta(alice, "Aiuto con il database");

        assertEquals(List.of(richiesta), supporto.getRichiesteAperte(mentore, hackathon));
        assertTrue(mentore.getNotifiche().stream().anyMatch(n -> n.contains("Alfa")));
    }

    @Test
    void ilMentorePrendeInCaricoEPianificaUnaCall() {
        avviaHackathon();
        RichiestaSupporto richiesta = supporto.creaRichiesta(alice, "Aiuto con il database");

        assertThrows(HackHubException.class, () -> supporto.pianificaCall(mentore, richiesta, SLOT, 30));
        supporto.prendiInCarico(mentore, richiesta);
        Call call = supporto.pianificaCall(mentore, richiesta, SLOT, 30);

        assertEquals(StatoRichiesta.PRESA_IN_CARICO, richiesta.getStato());
        assertSame(call, richiesta.getCall());
        assertTrue(call.getLink().startsWith("https://"));
        assertTrue(supporto.getRichiesteAperte(mentore, hackathon).isEmpty());
    }

    @Test
    void unoSlotOccupatoNonVienePrenotato() {
        avviaHackathon();
        RichiestaSupporto prima = supporto.creaRichiesta(alice, "Prima richiesta");
        RichiestaSupporto seconda = supporto.creaRichiesta(alice, "Seconda richiesta");
        supporto.prendiInCarico(mentore, prima);
        supporto.prendiInCarico(mentore, seconda);
        supporto.pianificaCall(mentore, prima, SLOT, 60);

        assertThrows(HackHubException.class, () -> supporto.pianificaCall(mentore, seconda, SLOT.plusMinutes(30), 30));
        supporto.pianificaCall(mentore, seconda, SLOT.plusHours(1), 30);
    }

    @Test
    void unMentoreNonAssegnatoNonVedeLeRichieste() {
        avviaHackathon();
        Utente altroMentore = registra("altro", RuoloUtente.MENTORE);

        assertThrows(AccessoNegatoException.class, () -> supporto.getRichiesteAperte(altroMentore, hackathon));
    }

    @Test
    void segnalazioneESqualificaDelTeam() {
        avviaHackathon();
        assertThrows(HackHubException.class, () -> supporto.segnalaTeam(mentore, alfa, ""));

        Segnalazione segnalazione = supporto.segnalaTeam(mentore, alfa, "Codice copiato");
        assertEquals(List.of(segnalazione), supporto.getSegnalazioni(organizzatore, hackathon));
        assertThrows(AccessoNegatoException.class, () -> supporto.squalificaTeam(mentore, segnalazione));

        supporto.squalificaTeam(organizzatore, segnalazione);

        assertEquals(StatoSegnalazione.ACCOLTA, segnalazione.getStato());
        assertEquals(StatoIscrizione.SQUALIFICATA, alfa.getIscrizioni().get(0).getStato());
        assertTrue(hackathon.getIscrizioniConfermate().isEmpty());
    }

    @Test
    void unaSegnalazioneArchiviataNonHaConseguenze() {
        avviaHackathon();
        Segnalazione segnalazione = supporto.segnalaTeam(mentore, alfa, "Ritardo nella consegna");

        supporto.archiviaSegnalazione(organizzatore, segnalazione);

        assertEquals(StatoSegnalazione.ARCHIVIATA, segnalazione.getStato());
        assertEquals(StatoIscrizione.CONFERMATA, alfa.getIscrizioni().get(0).getStato());
        assertThrows(HackHubException.class, () -> supporto.squalificaTeam(organizzatore, segnalazione));
    }

    private void avviaHackathon() {
        vaiA(DOPO_SCADENZA_ISCRIZIONI);
        hackathonService.avanzaStato(organizzatore, hackathon);
    }
}
