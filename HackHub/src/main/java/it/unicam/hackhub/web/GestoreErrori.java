package it.unicam.hackhub.web;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.exception.NonAutenticatoException;
import it.unicam.hackhub.exception.RisorsaNonTrovataException;
import it.unicam.hackhub.web.dto.Risposte.Errore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * Traduce le eccezioni di dominio in risposte HTTP con un corpo JSON uniforme.
 * <p>
 * Ogni flusso alternativo dei casi d'uso diventa così una risposta con codice e messaggio:
 * 400 regola violata o dati non validi, 401 login necessario, 403 permessi insufficienti,
 * 404 risorsa inesistente.
 */
@RestControllerAdvice
public class GestoreErrori {

    @ExceptionHandler(RisorsaNonTrovataException.class)
    public ResponseEntity<Errore> nonTrovato(RisorsaNonTrovataException e) {
        return risposta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(NonAutenticatoException.class)
    public ResponseEntity<Errore> nonAutenticato(NonAutenticatoException e) {
        return risposta(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(AccessoNegatoException.class)
    public ResponseEntity<Errore> accessoNegato(AccessoNegatoException e) {
        return risposta(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(HackHubException.class)
    public ResponseEntity<Errore> regolaViolata(HackHubException e) {
        return risposta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Errore> datiNonValidi(MethodArgumentNotValidException e) {
        String campi = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return risposta(HttpStatus.BAD_REQUEST, "Dati non validi - " + campi);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Errore> richiestaMalformata(Exception e) {
        return risposta(HttpStatus.BAD_REQUEST, "Richiesta non leggibile: controllare il formato dei dati");
    }

    private static ResponseEntity<Errore> risposta(HttpStatus stato, String messaggio) {
        return ResponseEntity.status(stato).body(new Errore(stato.value(), stato.getReasonPhrase(), messaggio));
    }
}
