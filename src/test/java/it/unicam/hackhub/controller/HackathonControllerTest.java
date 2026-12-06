package it.unicam.hackhub.controller;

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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HackathonControllerTest extends ControllerTestSupport {

    @Test
    void creaHackathonInIscrizioneConLoStaff() {
        Hackathon hackathon = creaHackathon();

        assertTrue(hackathon.isInIscrizione());
        assertSame(giudice, hackathon.getGiudice());
        assertTrue(hackathon.getMentori().contains(mentore));
        assertEquals(List.of(hackathon), hackathonController.getElenco());
        assertSame(hackathon, hackathonController.getDettagli(hackathon.getIdHackathon()));
        assertThrows(HackHubException.class, () -> hackathonController.getDettagli(UUID.randomUUID()));
    }

    @Test
    void creazioneRifiutaUtentiNonAutorizzatiDateIncoerentiEStaffErrato() {
        Utente alice = registra("alice");
        DatiHackathon dateInvertite = new DatiHackathon("H", "R", LocalDateTime.of(2026, 3, 20, 0, 0),
                LocalDate.of(2026, 3, 12), LocalDate.of(2026, 3, 14), "Camerino", 100, 3);
        UUID idGiudice = giudice.getIdUtente();
        List<UUID> idMentori = List.of(mentore.getIdUtente());

        assertThrows(AccessoNegatoException.class,
                () -> hackathonController.creaHackathon(alice, datiHackathon(), idGiudice, idMentori));
        assertThrows(HackHubException.class,
                () -> hackathonController.creaHackathon(organizzatore, dateInvertite, idGiudice, idMentori));
        assertThrows(HackHubException.class,
                () -> hackathonController.creaHackathon(organizzatore, datiHackathon(), idGiudice, List.of()));
        assertThrows(HackHubException.class,
                () -> hackathonController.creaHackathon(organizzatore, datiHackathon(), mentore.getIdUtente(), idMentori));
    }

    @Test
    void aggiungeMentoreSoloLOrganizzatoreDellHackathon() {
        Hackathon hackathon = creaHackathon();
        Utente nuovo = registra("nuovo", RuoloUtente.MENTORE);
        Utente altroOrg = registra("altroOrg", RuoloUtente.ORGANIZZATORE);

        assertThrows(AccessoNegatoException.class,
                () -> hackathonController.aggiungiMentore(altroOrg, hackathon.getIdHackathon(), nuovo.getIdUtente()));
        assertThrows(HackHubException.class,
                () -> hackathonController.aggiungiMentore(organizzatore, hackathon.getIdHackathon(), giudice.getIdUtente()));
        hackathonController.aggiungiMentore(organizzatore, hackathon.getIdHackathon(), nuovo.getIdUtente());

        assertTrue(hackathon.getMentori().contains(nuovo));
    }
}
