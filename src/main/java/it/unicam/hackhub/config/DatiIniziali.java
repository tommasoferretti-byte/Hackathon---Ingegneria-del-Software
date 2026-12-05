package it.unicam.hackhub.config;

import it.unicam.hackhub.model.Admin;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.util.Cifratura;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crea all'avvio gli account dimostrativi: l'Admin della piattaforma e alcuni membri dello staff,
 * così le API si possono provare subito. Tutti hanno la password {@value #PASSWORD}.
 * È attivo solo con la proprietà {@code hackhub.dati-iniziali=true}.
 */
@Component
@ConditionalOnProperty(name = "hackhub.dati-iniziali", havingValue = "true")
public class DatiIniziali implements CommandLineRunner {

    public static final String PASSWORD = "password123";
    private static final Logger LOG = LoggerFactory.getLogger(DatiIniziali.class);

    private final UtenteRepository utenti;

    public DatiIniziali(UtenteRepository utenti) {
        this.utenti = utenti;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (utenti.count() > 0) {
            return;
        }
        utenti.salva(new Admin("Anna", "Rossi", "admin", "admin@hackhub.it", Cifratura.hash(PASSWORD)));
        crea("Marco", "Bianchi", "marco", RuoloUtente.ORGANIZZATORE);
        crea("Giulia", "Verdi", "giulia", RuoloUtente.GIUDICE);
        crea("Luca", "Neri", "luca", RuoloUtente.MENTORE);
        crea("Sara", "Gallo", "sara", RuoloUtente.MENTORE);
        LOG.info("Account dimostrativi creati (admin, marco, giulia, luca, sara @hackhub.it - password {})", PASSWORD);
    }

    private void crea(String nome, String cognome, String username, RuoloUtente ruolo) {
        Utente utente = new Utente(nome, cognome, username, username + "@hackhub.it", Cifratura.hash(PASSWORD));
        utente.setRuolo(ruolo);
        utenti.salva(utente);
    }
}
