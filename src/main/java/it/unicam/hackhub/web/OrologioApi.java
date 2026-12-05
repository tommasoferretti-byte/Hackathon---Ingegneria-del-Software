package it.unicam.hackhub.web;

import it.unicam.hackhub.util.Orologio;
import it.unicam.hackhub.web.dto.Richieste;
import jakarta.validation.Valid;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

/**
 * Strumento dimostrativo: permette di spostare la data corrente del sistema per mostrare il ciclo
 * di vita completo di un hackathon (chiusura delle iscrizioni, fine dell'evento) senza attendere
 * giorni reali. È attivo solo con la proprietà {@code hackhub.demo.orologio=true}.
 */
@RestController
@RequestMapping("/api/demo/orologio")
@ConditionalOnProperty(name = "hackhub.demo.orologio", havingValue = "true")
public class OrologioApi {

    @GetMapping
    public Map<String, LocalDateTime> adesso() {
        return Map.of("dataOra", Orologio.adesso());
    }

    @PutMapping
    public Map<String, LocalDateTime> imposta(@Valid @RequestBody Richieste.DataSimulata r) {
        ZoneId zona = ZoneId.systemDefault();
        Orologio.imposta(Clock.fixed(r.dataOra().atZone(zona).toInstant(), zona));
        return adesso();
    }

    @DeleteMapping
    public Map<String, LocalDateTime> ripristina() {
        Orologio.ripristina();
        return adesso();
    }
}
