package it.unicam.hackhub.web;

import it.unicam.hackhub.controller.HackathonController;
import it.unicam.hackhub.controller.TeamController;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.web.dto.Richieste;
import it.unicam.hackhub.web.dto.Risposte.HackathonDettaglio;
import it.unicam.hackhub.web.dto.Risposte.IscrizioneDto;
import it.unicam.hackhub.web.sicurezza.UtenteCorrente;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * API dei casi d'uso Crea hackathon e Iscrive team (sostituisce la HackathonView).
 */
@RestController
@RequestMapping("/api/hackathon")
public class HackathonApi {

    private final HackathonController controller;
    private final TeamController teamController;

    public HackathonApi(HackathonController controller, TeamController teamController) {
        this.controller = controller;
        this.teamController = teamController;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HackathonDettaglio crea(@UtenteCorrente Utente organizzatore, @Valid @RequestBody Richieste.NuovoHackathon r) {
        return HackathonDettaglio.da(controller.creaHackathon(organizzatore, r.dati(), r.idGiudice(), r.idMentori()));
    }

    /** Il Team leader iscrive il proprio team. */
    @PostMapping("/{id}/iscrizioni")
    @ResponseStatus(HttpStatus.CREATED)
    public IscrizioneDto iscriviTeam(@UtenteCorrente Utente leader, @PathVariable UUID id) {
        return IscrizioneDto.da(teamController.iscriviTeam(leader, id));
    }
}
