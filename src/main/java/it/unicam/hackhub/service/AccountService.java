package it.unicam.hackhub.service;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.util.Cifratura;
import it.unicam.hackhub.util.Validazione;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Controller (GRASP) dei casi d'uso sugli account: Registrazione, Login e Gestisce il proprio profilo.
 */
public class AccountService {

    public static final int LUNGHEZZA_MINIMA_PASSWORD = 8;
    private static final Pattern FORMATO_EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final UtenteRepository utenti;

    public AccountService(UtenteRepository utenti) {
        this.utenti = utenti;
    }

    /** Caso d'uso Registrazione: crea un account con ruolo UTENTE. */
    public Utente registra(String nome, String cognome, String username, String email, String password) {
        Validazione.richiesto(nome, "nome");
        Validazione.richiesto(cognome, "cognome");
        Validazione.richiesto(username, "username");
        verificaDati(email, password);
        verificaEmailUnivoca(email);
        if (utenti.trovaPerUsername(username).isPresent()) {
            throw new HackHubException("Lo username " + username + " è già associato a un account");
        }
        Utente utente = new Utente(nome, cognome, username, email, cifraPassword(password));
        return utenti.salva(utente);
    }

    /** Caso d'uso Login: restituisce l'utente se le credenziali sono corrette. */
    public Utente login(String email, String password) {
        return utenti.trovaPerEmail(email)
                .filter(u -> u.verificaPassword(password))
                .orElseThrow(() -> new HackHubException("Credenziali non valide"));
    }

    /** Caso d'uso Gestisce il proprio profilo. */
    public void aggiornaProfilo(Utente utente, String nome, String cognome, String username) {
        Permessi.richiediAutenticato(utente);
        Validazione.richiesto(nome, "nome");
        Validazione.richiesto(cognome, "cognome");
        Validazione.richiesto(username, "username");
        utenti.trovaPerUsername(username)
                .filter(altro -> !altro.equals(utente))
                .ifPresent(altro -> {
                    throw new HackHubException("Lo username " + username + " è già in uso");
                });
        utente.aggiornaProfilo(nome, cognome, username);
    }

    public Utente cercaPerEmail(String email) {
        return utenti.trovaPerEmail(email)
                .orElseThrow(() -> new HackHubException("Nessun utente con email " + email));
    }

    public List<Utente> getAccount() {
        return utenti.trovaTutti();
    }

    public List<Utente> getUtentiConRuolo(RuoloUtente ruolo) {
        return utenti.trovaPerRuolo(ruolo);
    }

    void verificaDati(String email, String password) {
        Validazione.richiesto(email, "email");
        if (!FORMATO_EMAIL.matcher(email).matches()) {
            throw new HackHubException("Formato dell'email non valido");
        }
        if (password == null || password.length() < LUNGHEZZA_MINIMA_PASSWORD) {
            throw new HackHubException("La password deve avere almeno " + LUNGHEZZA_MINIMA_PASSWORD + " caratteri");
        }
    }

    void verificaEmailUnivoca(String email) {
        if (utenti.trovaPerEmail(email).isPresent()) {
            throw new HackHubException("L'email " + email + " è già associata a un account");
        }
    }

    String cifraPassword(String password) {
        return Cifratura.hash(password);
    }
}
