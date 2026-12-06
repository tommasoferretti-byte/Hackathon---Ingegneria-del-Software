package it.unicam.hackhub.web;

import it.unicam.hackhub.controller.AccountController;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.web.dto.Richieste;
import it.unicam.hackhub.web.dto.Risposte.SessioneDto;
import it.unicam.hackhub.web.dto.Risposte.UtenteDto;
import it.unicam.hackhub.web.sicurezza.SessioneService;
import it.unicam.hackhub.web.sicurezza.UtenteCorrente;
import it.unicam.hackhub.web.sicurezza.UtenteCorrenteResolver;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * API dei casi d'uso Registrazione, Login, Logout e Gestisce il proprio profilo
 * (sostituisce l'AccountView della versione Java).
 */
@RestController
@RequestMapping("/api/account")
public class AccountApi {

    private final AccountController controller;
    private final SessioneService sessioni;

    public AccountApi(AccountController controller, SessioneService sessioni) {
        this.controller = controller;
        this.sessioni = sessioni;
    }

    @PostMapping("/registrazione")
    @ResponseStatus(HttpStatus.CREATED)
    public UtenteDto registra(@Valid @RequestBody Richieste.Registrazione r) {
        return UtenteDto.da(controller.registra(r.nome(), r.cognome(), r.username(), r.email(), r.password()));
    }

    /** Restituisce il token da inviare nelle richieste successive ({@code Authorization: Bearer <token>}). */
    @PostMapping("/login")
    public SessioneDto login(@Valid @RequestBody Richieste.Login r) {
        Utente utente = controller.login(r.email(), r.password());
        return new SessioneDto(sessioni.apri(utente), UtenteDto.da(utente));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@UtenteCorrente Utente utente, @RequestHeader(HttpHeaders.AUTHORIZATION) String intestazione) {
        controller.logout(utente);
        sessioni.chiudi(UtenteCorrenteResolver.token(intestazione));
    }

    @GetMapping("/profilo")
    public UtenteDto profilo(@UtenteCorrente Utente utente) {
        return UtenteDto.da(utente);
    }

    @PutMapping("/profilo")
    public UtenteDto modificaProfilo(@UtenteCorrente Utente utente, @Valid @RequestBody Richieste.Profilo r) {
        return UtenteDto.da(controller.modificaProfilo(utente, r.nome(), r.cognome(), r.username(),
                r.passwordAttuale(), r.nuovaPassword()));
    }
}
