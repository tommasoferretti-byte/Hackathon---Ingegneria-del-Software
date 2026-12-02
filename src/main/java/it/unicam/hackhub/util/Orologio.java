package it.unicam.hackhub.util;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Punto unico da cui il sistema legge la data e l'ora correnti (GRASP Pure Fabrication).
 * Nei test e nella demo l'orologio può essere sostituito per simulare il passare del tempo
 * (scadenza delle iscrizioni, fine dell'hackathon, scadenza degli inviti).
 */
public final class Orologio {

    private static Clock clock = Clock.systemDefaultZone();

    private Orologio() {
    }

    public static LocalDateTime adesso() {
        return LocalDateTime.now(clock);
    }

    public static LocalDate oggi() {
        return LocalDate.now(clock);
    }

    public static void imposta(Clock nuovoClock) {
        clock = nuovoClock;
    }

    public static void ripristina() {
        clock = Clock.systemDefaultZone();
    }
}
