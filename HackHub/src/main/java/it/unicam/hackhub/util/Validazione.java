package it.unicam.hackhub.util;

import it.unicam.hackhub.exception.HackHubException;

import java.util.regex.Pattern;

/**
 * Controlli sui dati inseriti dagli utenti, riusati da più controller (GRASP Pure Fabrication).
 */
public final class Validazione {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    public static final int LUNGHEZZA_MINIMA_PASSWORD = 8;

    private Validazione() {
    }

    public static void richiesto(String valore, String campo) {
        if (valore == null || valore.isBlank()) {
            throw new HackHubException("Il campo '" + campo + "' è obbligatorio");
        }
    }

    public static boolean isEmailValida(String email) {
        return email != null && EMAIL.matcher(email).matches();
    }

    public static boolean isPasswordValida(String password) {
        return password != null && password.length() >= LUNGHEZZA_MINIMA_PASSWORD;
    }

    public static void link(String valore, String campo) {
        richiesto(valore, campo);
        if (!valore.startsWith("http://") && !valore.startsWith("https://")) {
            throw new HackHubException("Il campo '" + campo + "' deve essere un link valido (http/https)");
        }
    }
}
