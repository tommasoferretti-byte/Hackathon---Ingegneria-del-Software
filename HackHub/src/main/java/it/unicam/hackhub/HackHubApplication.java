package it.unicam.hackhub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Avvio dell'applicazione Spring Boot. Il container crea e collega automaticamente servizi,
 * repository e adapter (dependency injection), sostituendo la classe Piattaforma della versione Java.
 */
@SpringBootApplication
public class HackHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(HackHubApplication.class, args);
    }
}
