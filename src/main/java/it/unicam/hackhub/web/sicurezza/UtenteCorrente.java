package it.unicam.hackhub.web.sicurezza;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Indica il parametro di un metodo delle API che riceve l'utente autenticato. Le operazioni
 * consentite ai visitatori non hanno questo parametro: se è presente, senza un login valido
 * la richiesta riceve la risposta 401.
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface UtenteCorrente {
}
