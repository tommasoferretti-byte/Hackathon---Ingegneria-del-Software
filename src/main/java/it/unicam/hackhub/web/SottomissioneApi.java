package it.unicam.hackhub.web;

import it.unicam.hackhub.controller.SottomissioneController;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.web.dto.Richieste;
import it.unicam.hackhub.web.dto.Risposte.SottomissioneDto;
import it.unicam.hackhub.web.dto.Risposte.ValutazioneDto;
import it.unicam.hackhub.web.sicurezza.UtenteCorrente;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * API dei casi d'uso sulle sottomissioni (sostituisce la SottomissioneView).
 */
@RestController
public class SottomissioneApi {

    private final SottomissioneController controller;

    public SottomissioneApi(SottomissioneController controller) {
        this.controller = controller;
    }

    @PostMapping("/api/sottomissioni")
    @ResponseStatus(HttpStatus.CREATED)
    public SottomissioneDto invia(@UtenteCorrente Utente utente, @Valid @RequestBody Richieste.DatiSottomissione r) {
        return SottomissioneDto.da(controller.inviaSottomissione(utente, r.titolo(), r.descrizione(), r.linkRepository()));
    }

    @PutMapping("/api/sottomissioni")
    public SottomissioneDto modifica(@UtenteCorrente Utente utente, @Valid @RequestBody Richieste.DatiSottomissione r) {
        return SottomissioneDto.da(controller.modificaSottomissione(utente, r.titolo(), r.descrizione(),
                r.linkRepository()));
    }

    @GetMapping("/api/sottomissioni/{id}")
    public SottomissioneDto visualizza(@UtenteCorrente Utente utente, @PathVariable UUID id) {
        return SottomissioneDto.da(controller.visualizza(utente, id));
    }

    /** Sottomissioni dei team iscritti, riservate allo staff dell'hackathon. */
    @GetMapping("/api/hackathon/{id}/sottomissioni")
    public List<SottomissioneDto> sottomissioniHackathon(@UtenteCorrente Utente utente, @PathVariable UUID id) {
        return controller.getSottomissioni(utente, id).stream().map(SottomissioneDto::da).toList();
    }

    @PostMapping("/api/sottomissioni/{id}/valutazione")
    @ResponseStatus(HttpStatus.CREATED)
    public ValutazioneDto valuta(@UtenteCorrente Utente giudice, @PathVariable UUID id,
                                 @Valid @RequestBody Richieste.NuovaValutazione r) {
        return ValutazioneDto.da(controller.valutaSottomissione(giudice, id, r.giudizio(), r.punteggio()));
    }
}
