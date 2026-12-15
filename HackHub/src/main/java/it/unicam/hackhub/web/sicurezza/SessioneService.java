package it.unicam.hackhub.web.sicurezza;

import it.unicam.hackhub.exception.NonAutenticatoException;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.UtenteRepository;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestisce le sessioni degli utenti autenticati (casi d'uso Login e Logout).
 * <p>
 * Al login viene generato un token casuale che il client invia nelle richieste successive
 * nell'intestazione {@code Authorization: Bearer <token>}. È una soluzione volutamente semplice,
 * adatta al progetto didattico; in produzione si userebbe Spring Security con token firmati.
 */
@Service
public class SessioneService {

    private final Map<String, UUID> sessioni = new ConcurrentHashMap<>();
    private final UtenteRepository utenti;

    public SessioneService(UtenteRepository utenti) {
        this.utenti = utenti;
    }

    /** Avvia la sessione dell'utente e restituisce il token. */
    public String apri(Utente utente) {
        String token = UUID.randomUUID().toString();
        sessioni.put(token, utente.getId());
        return token;
    }

    /** Caso d'uso Logout: il token non è più valido. */
    public void chiudi(String token) {
        if (token != null) {
            sessioni.remove(token);
        }
    }

    /** Utente associato al token; vuoto se il token manca (visitatore), errore se non è valido. */
    public Optional<Utente> utenteDa(String token) {
        if (token == null) {
            return Optional.empty();
        }
        UUID id = sessioni.get(token);
        if (id == null) {
            throw new NonAutenticatoException("Sessione non valida o scaduta: effettuare di nuovo il login");
        }
        return utenti.findById(id);
    }
}
