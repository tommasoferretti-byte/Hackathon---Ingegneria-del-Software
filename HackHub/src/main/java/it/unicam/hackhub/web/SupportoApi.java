package it.unicam.hackhub.web;

import it.unicam.hackhub.controller.SupportoController;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.web.dto.Richieste;
import it.unicam.hackhub.web.dto.Risposte.CallDto;
import it.unicam.hackhub.web.dto.Risposte.IscrizioneDto;
import it.unicam.hackhub.web.dto.Risposte.RichiestaDto;
import it.unicam.hackhub.web.dto.Risposte.SegnalazioneDto;
import it.unicam.hackhub.web.sicurezza.UtenteCorrente;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * API dei casi d'uso di supporto e segnalazione (sostituisce la SupportoView).
 */
@RestController
public class SupportoApi {

    private final SupportoController controller;

    public SupportoApi(SupportoController controller) {
        this.controller = controller;
    }

    @PostMapping("/api/richieste")
    @ResponseStatus(HttpStatus.CREATED)
    public RichiestaDto creaRichiesta(@UtenteCorrente Utente leader, @Valid @RequestBody Richieste.NuovaRichiesta r) {
        return RichiestaDto.da(controller.creaRichiesta(leader, r.descrizione()));
    }

    @GetMapping("/api/hackathon/{id}/richieste")
    public List<RichiestaDto> richiesteAperte(@UtenteCorrente Utente mentore, @PathVariable UUID id) {
        return controller.getRichiesteAperte(mentore, id).stream().map(RichiestaDto::da).toList();
    }

    @PostMapping("/api/richieste/{id}/call")
    @ResponseStatus(HttpStatus.CREATED)
    public CallDto pianificaCall(@UtenteCorrente Utente mentore, @PathVariable UUID id,
                                 @Valid @RequestBody Richieste.NuovaCall r) {
        return CallDto.da(controller.pianificaCall(mentore, id, r.dataOra(), r.durataMinuti()));
    }

    @PostMapping("/api/hackathon/{id}/segnalazioni")
    @ResponseStatus(HttpStatus.CREATED)
    public SegnalazioneDto segnala(@UtenteCorrente Utente mentore, @PathVariable UUID id,
                                   @Valid @RequestBody Richieste.NuovaSegnalazione r) {
        return SegnalazioneDto.da(controller.segnalaTeam(mentore, id, r.idTeam(), r.motivazione()));
    }

    @GetMapping("/api/hackathon/{id}/segnalazioni")
    public List<SegnalazioneDto> segnalazioni(@UtenteCorrente Utente organizzatore, @PathVariable UUID id) {
        return controller.getSegnalazioni(organizzatore, id).stream().map(SegnalazioneDto::da).toList();
    }

    @PostMapping("/api/hackathon/{id}/segnalazioni/{idSegnalazione}/squalifica")
    public IscrizioneDto squalifica(@UtenteCorrente Utente organizzatore, @PathVariable UUID id,
                                    @PathVariable UUID idSegnalazione) {
        return IscrizioneDto.da(controller.squalificaTeam(organizzatore, id, idSegnalazione));
    }

    @PostMapping("/api/hackathon/{id}/segnalazioni/{idSegnalazione}/archiviazione")
    public SegnalazioneDto archivia(@UtenteCorrente Utente organizzatore, @PathVariable UUID id,
                                    @PathVariable UUID idSegnalazione) {
        return SegnalazioneDto.da(controller.archiviaSegnalazione(organizzatore, id, idSegnalazione));
    }
}
