package it.unicam.hackhub.controller;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.exception.RisorsaNonTrovataException;
import it.unicam.hackhub.model.Admin;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.util.Cifratura;
import it.unicam.hackhub.util.Validazione;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Controller (GRASP) dei casi d'uso sugli account: Registrazione, Login e Gestisce privilegi account.
 */
@Service
@Transactional
public class AccountController {

    private final UtenteRepository utenteRepository;

    public AccountController(UtenteRepository utenteRepository) {
        this.utenteRepository = utenteRepository;
    }

    /** Caso d'uso Registrazione: il visitatore crea un account con ruolo UTENTE. */
    public Utente registra(String nome, String cognome, String username, String email, String password) {
        Validazione.richiesto(nome, "nome");
        Validazione.richiesto(cognome, "cognome");
        Validazione.richiesto(username, "username");
        if (!verificaDati(email, password)) {
            throw new HackHubException("Dati non validi: email non corretta o password di almeno "
                    + Validazione.LUNGHEZZA_MINIMA_PASSWORD + " caratteri mancante");
        }
        if (utenteRepository.trovaPerEmail(email).isPresent() || utenteRepository.esisteUsername(username)) {
            throw new HackHubException("Email o username già registrati");
        }
        Utente utente = new Utente(nome, cognome, username, email, cifraPassword(password));
        return utenteRepository.salva(utente);
    }

    /** Caso d'uso Login: l'utente si autentica con email e password. */
    public Utente login(String email, String password) {
        Utente utente = utenteRepository.trovaPerEmail(email == null ? "" : email)
                .orElseThrow(() -> new HackHubException("Credenziali errate"));
        if (!utente.verificaPassword(password)) {
            throw new HackHubException("Credenziali errate");
        }
        return utente;
    }

    /** Elenco degli account, consultabile dall'Admin. */
    public List<Utente> getAccount(Admin admin) {
        richiediAdmin(admin);
        return utenteRepository.trovaTutti();
    }

    /**
     * Caso d'uso Gestisce privilegi account: l'Admin assegna un ruolo. Un utente che fa parte di
     * un team non può ricevere un ruolo dello staff.
     */
    public Utente modificaRuolo(Admin admin, UUID idUtente, RuoloUtente ruolo) {
        richiediAdmin(admin);
        Utente utente = utenteRepository.trovaPerId(idUtente)
                .orElseThrow(() -> new RisorsaNonTrovataException("Utente non trovato"));
        if (utente instanceof Admin) {
            throw new HackHubException("Il ruolo di un Admin non può essere modificato");
        }
        if (ruolo == null) {
            throw new HackHubException("Ruolo non indicato");
        }
        if (!utente.isLibero() && ruolo.isStaff()) {
            throw new HackHubException("L'utente appartiene a un team: non può far parte dello staff");
        }
        admin.modificaRuolo(utente, ruolo);
        return utenteRepository.salva(utente);
    }

    private boolean verificaDati(String email, String password) {
        return Validazione.isEmailValida(email) && Validazione.isPasswordValida(password);
    }

    private String cifraPassword(String password) {
        return Cifratura.hash(password);
    }

    private static void richiediAdmin(Admin admin) {
        if (admin == null) {
            throw new AccessoNegatoException("Operazione riservata all'Admin");
        }
    }
}
