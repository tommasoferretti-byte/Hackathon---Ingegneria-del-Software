package it.unicam.hackhub.service;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.DatiHackathon;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Utente;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HackathonServiceTest extends ServiceTestSupport {

    @Test
    void creaHackathonInIscrizioneConLoStaff() {
        Hackathon hackathon = creaHackathon();

        assertTrue(hackathon.isInIscrizione());
        assertTrue(hackathon.isGiudice(giudice));
        assertTrue(hackathon.isMentore(mentore));
        assertEquals(List.of(hackathon), hackathonService.getElenco());
        assertSame(hackathon, hackathonService.getDettagli(hackathon.getIdHackathon()));
    }

    @Test
    void soloUnOrganizzatoreCreaHackathon() {
        Utente alice = registra("alice");

        assertThrows(AccessoNegatoException.class,
                () -> hackathonService.creaHackathon(alice, datiHackathon(), giudice, List.of(mentore)));
    }

    @Test
    void dateNonCoerentiOStaffIncompletoVengonoRifiutati() {
        DatiHackathon dateInvertite = new DatiHackathon("H", "R", LocalDateTime.of(2026, 3, 20, 0, 0),
                LocalDate.of(2026, 3, 12), LocalDate.of(2026, 3, 14), "Camerino", 100, 3);

        assertThrows(HackHubException.class,
                () -> hackathonService.creaHackathon(organizzatore, dateInvertite, giudice, List.of(mentore)));
        assertThrows(HackHubException.class,
                () -> hackathonService.creaHackathon(organizzatore, datiHackathon(), giudice, List.of()));
        assertThrows(HackHubException.class,
                () -> hackathonService.creaHackathon(organizzatore, datiHackathon(), mentore, List.of(mentore)));
    }

    @Test
    void aggiungeMentoreSoloLOrganizzatoreDellHackathon() {
        Hackathon hackathon = creaHackathon();
        Utente nuovo = registra("nuovo", RuoloUtente.MENTORE);
        Utente altroOrg = registra("altroOrg", RuoloUtente.ORGANIZZATORE);

        assertThrows(AccessoNegatoException.class, () -> hackathonService.aggiungiMentore(altroOrg, hackathon, nuovo));
        hackathonService.aggiungiMentore(organizzatore, hackathon, nuovo);
        assertTrue(hackathon.isMentore(nuovo));
    }
}
