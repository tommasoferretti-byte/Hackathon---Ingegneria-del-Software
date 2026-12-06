package it.unicam.hackhub.web;

import it.unicam.hackhub.controller.HackathonController;
import it.unicam.hackhub.controller.TeamController;
import it.unicam.hackhub.model.Pagamento;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.web.dto.Richieste;
import it.unicam.hackhub.web.dto.Risposte.HackathonDettaglio;
import it.unicam.hackhub.web.dto.Risposte.HackathonSintesi;
import it.unicam.hackhub.web.dto.Risposte.IscrizioneDto;
import it.unicam.hackhub.web.dto.Risposte.PagamentoDto;
import it.unicam.hackhub.web.dto.Risposte.ProclamazioneDto;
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
 * API dei casi d'uso sugli hackathon (sostituisce la HackathonView): elenco e dettagli pubblici,
 * creazione, mentori, stato, iscrizione dei team, proclamazione del vincitore ed eliminazione.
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

    @GetMapping
    public List<HackathonSintesi> elenco() {
        return controller.getElenco().stream().map(HackathonSintesi::da).toList();
    }

    @GetMapping("/{id}")
    public HackathonDettaglio dettagli(@PathVariable UUID id) {
        return HackathonDettaglio.da(controller.getDettagli(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HackathonDettaglio crea(@UtenteCorrente Utente organizzatore, @Valid @RequestBody Richieste.NuovoHackathon r) {
        return HackathonDettaglio.da(controller.creaHackathon(organizzatore, r.dati(), r.idGiudice(), r.idMentori()));
    }

    @PostMapping("/{id}/mentori")
    public HackathonDettaglio aggiungiMentore(@UtenteCorrente Utente organizzatore, @PathVariable UUID id,
                                              @Valid @RequestBody Richieste.Riferimento mentore) {
        return HackathonDettaglio.da(controller.aggiungiMentore(organizzatore, id, mentore.id()));
    }

    @PostMapping("/{id}/avanza")
    public HackathonDettaglio avanzaStato(@UtenteCorrente Utente organizzatore, @PathVariable UUID id) {
        return HackathonDettaglio.da(controller.avanzaStato(organizzatore, id));
    }

    /** Il Team leader iscrive il proprio team. */
    @PostMapping("/{id}/iscrizioni")
    @ResponseStatus(HttpStatus.CREATED)
    public IscrizioneDto iscriviTeam(@UtenteCorrente Utente leader, @PathVariable UUID id) {
        return IscrizioneDto.da(teamController.iscriviTeam(leader, id));
    }

    /** Proclama il team vincitore ed eroga il premio al suo Team leader. */
    @PostMapping("/{id}/vincitore")
    public ProclamazioneDto proclamaVincitore(@UtenteCorrente Utente organizzatore, @PathVariable UUID id,
                                              @Valid @RequestBody Richieste.Riferimento team) {
        Pagamento pagamento = controller.proclamaVincitore(organizzatore, id, team.id());
        return new ProclamazioneDto(HackathonDettaglio.da(controller.getDettagli(id)), PagamentoDto.da(pagamento));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void elimina(@UtenteCorrente Utente organizzatore, @PathVariable UUID id) {
        controller.eliminaHackathon(organizzatore, id);
    }
}
