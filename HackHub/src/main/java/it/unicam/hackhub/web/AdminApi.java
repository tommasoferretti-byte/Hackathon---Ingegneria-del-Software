package it.unicam.hackhub.web;

import it.unicam.hackhub.controller.AccountController;
import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.model.Admin;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.web.dto.Richieste;
import it.unicam.hackhub.web.dto.Risposte.UtenteDto;
import it.unicam.hackhub.web.sicurezza.UtenteCorrente;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * API dell'Admin per il caso d'uso Gestisce privilegi account (sostituisce l'AdminView).
 */
@RestController
@RequestMapping("/api/admin/account")
public class AdminApi {

    private final AccountController controller;

    public AdminApi(AccountController controller) {
        this.controller = controller;
    }

    @GetMapping
    public List<UtenteDto> account(@UtenteCorrente Utente utente) {
        return controller.getAccount(admin(utente)).stream().map(UtenteDto::da).toList();
    }

    @PutMapping("/{id}/ruolo")
    public UtenteDto modificaRuolo(@UtenteCorrente Utente utente, @PathVariable UUID id,
                                   @Valid @RequestBody Richieste.CambioRuolo r) {
        return UtenteDto.da(controller.modificaRuolo(admin(utente), id, r.ruolo()));
    }

    private static Admin admin(Utente utente) {
        if (utente instanceof Admin admin) {
            return admin;
        }
        throw new AccessoNegatoException("Operazione riservata all'Admin");
    }
}
