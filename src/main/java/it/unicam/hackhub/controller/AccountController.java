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
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Controller (GRASP) dei casi d'uso sugli account: Registrazione, Login, Logout,
 * Gestisce il proprio profilo e Gestisce privilegi account.
 */
@Service
@Transactional
public class AccountController {

    private final UtenteRepository utenteRepository;
    private final Set<Utente> sessioniAttive = ConcurrentHashMap.newKeySet();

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
        sessioniAttive.add(utente);
        return utente;
    }

    /** Caso d'uso Logout: la sessione dell'utente viene chiusa. */
    public void logout(Utente utente) {
        sessioniAttive.remove(utente);
    }

    public boolean isAutenticato(Utente utente) {
        return sessioniAttive.contains(utente);
    }

    /**
     * Caso d'uso Gestisce il proprio profilo: aggiorna nome, cognome e username e, se indicata,
     * la password (che richiede la password attuale).
     */
    public Utente modificaProfilo(Utente utente, String nome, String cognome, String username,
                                  String passwordAttuale, String nuovaPassword) {
        Validazione.richiesto(nome, "nome");
        Validazione.richiesto(cognome, "cognome");
        Validazione.richiesto(username, "username");
        verificaUsernameUnivoco(utente, username);
        boolean cambioPassword = nuovaPassword != null && !nuovaPassword.isBlank();
        if (cambioPassword) {
            if (!utente.verificaPassword(passwordAttuale)) {
                throw new HackHubException("Password attuale errata");
            }
            if (!Validazione.isPasswordValida(nuovaPassword)) {
                throw new HackHubException("La nuova password deve avere almeno "
                        + Validazione.LUNGHEZZA_MINIMA_PASSWORD + " caratteri");
            }
        }
        utente.aggiornaProfilo(nome, cognome, username);
        if (cambioPassword) {
            utente.setPassword(cifraPassword(nuovaPassword));
        }
        return utenteRepository.salva(utente);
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

    private void verificaUsernameUnivoco(Utente utente, String username) {
        if (!utente.getUsername().equalsIgnoreCase(username) && utenteRepository.esisteUsername(username)) {
            throw new HackHubException("Username già in uso");
        }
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
