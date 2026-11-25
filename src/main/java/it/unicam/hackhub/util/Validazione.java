package it.unicam.hackhub.util;

import it.unicam.hackhub.exception.HackHubException;

/**
 * Controlli sui dati inseriti dagli utenti, riusati da più servizi.
 */
public final class Validazione {

    private Validazione() {
    }

    public static void richiesto(String valore, String campo) {
        if (valore == null || valore.isBlank()) {
            throw new HackHubException("Il campo '" + campo + "' è obbligatorio");
        }
    }

    public static void link(String valore, String campo) {
        richiesto(valore, campo);
        if (!valore.startsWith("http://") && !valore.startsWith("https://")) {
            throw new HackHubException("Il campo '" + campo + "' deve essere un link valido (http/https)");
        }
    }
}
