package it.unicam.hackhub.web;

import it.unicam.hackhub.controller.TeamController;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.web.dto.Richieste;
import it.unicam.hackhub.web.dto.Risposte.InvitoDto;
import it.unicam.hackhub.web.dto.Risposte.TeamDto;
import it.unicam.hackhub.web.sicurezza.UtenteCorrente;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * API dei casi d'uso sui team (sostituisce la TeamView). L'iscrizione a un hackathon è
 * esposta da {@link HackathonApi}.
 */
@RestController
@RequestMapping("/api/team")
public class TeamApi {

    private final TeamController controller;

    public TeamApi(TeamController controller) {
        this.controller = controller;
    }

    @GetMapping
    public List<TeamDto> elenco() {
        return controller.getTeam().stream().map(TeamDto::da).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TeamDto crea(@UtenteCorrente Utente utente, @Valid @RequestBody Richieste.NuovoTeam r) {
        return TeamDto.da(controller.creaTeam(utente, r.nome(), r.descrizione()));
    }

    /** Il Team leader elimina il proprio team. */
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void elimina(@UtenteCorrente Utente leader) {
        controller.eliminaTeam(leader);
    }

    @PostMapping("/lascia")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void lascia(@UtenteCorrente Utente utente) {
        controller.lasciaTeam(utente);
    }

    @PostMapping("/inviti")
    @ResponseStatus(HttpStatus.CREATED)
    public InvitoDto invita(@UtenteCorrente Utente mittente, @Valid @RequestBody Richieste.NuovoInvito r) {
        return InvitoDto.da(controller.invitaUtente(mittente, r.emailDestinatario()));
    }

    @GetMapping("/inviti")
    public List<InvitoDto> invitiRicevuti(@UtenteCorrente Utente utente) {
        return controller.getInvitiRicevuti(utente).stream().map(InvitoDto::da).toList();
    }

    @PostMapping("/inviti/{id}/accetta")
    public TeamDto accetta(@UtenteCorrente Utente utente, @PathVariable UUID id) {
        return TeamDto.da(controller.accettaInvito(utente, id));
    }

    @PostMapping("/inviti/{id}/rifiuta")
    public InvitoDto rifiuta(@UtenteCorrente Utente utente, @PathVariable UUID id) {
        return InvitoDto.da(controller.rifiutaInvito(utente, id));
    }
}
