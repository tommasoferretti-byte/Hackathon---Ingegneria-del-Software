package it.unicam.hackhub.service;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;

/**
 * Controlli di autorizzazione condivisi dai servizi.
 */
final class Permessi {

    private Permessi() {
    }

    static void richiediAutenticato(Utente utente) {
        if (utente == null) {
            throw new AccessoNegatoException("Operazione riservata agli utenti registrati: effettuare il login");
        }
    }

    static void richiediRuolo(Utente utente, RuoloUtente ruolo) {
        richiediAutenticato(utente);
        if (!utente.haRuolo(ruolo)) {
            throw new AccessoNegatoException("Operazione riservata al ruolo " + ruolo);
        }
    }

    static void richiediOrganizzatore(Utente utente, Hackathon hackathon) {
        richiediAutenticato(utente);
        if (!hackathon.isOrganizzatore(utente)) {
            throw new AccessoNegatoException("Solo l'organizzatore dell'hackathon può eseguire l'operazione");
        }
    }

    static void richiediMentore(Utente utente, Hackathon hackathon) {
        richiediAutenticato(utente);
        if (!hackathon.isMentore(utente)) {
            throw new AccessoNegatoException("Solo i mentori dell'hackathon possono eseguire l'operazione");
        }
    }

    static Team richiediTeam(Utente utente) {
        richiediAutenticato(utente);
        if (utente.isLibero()) {
            throw new AccessoNegatoException("L'utente non appartiene a nessun team");
        }
        return utente.getTeam();
    }

    static Team richiediLeader(Utente utente) {
        Team team = richiediTeam(utente);
        if (!team.isLeader(utente)) {
            throw new AccessoNegatoException("Operazione riservata al Team leader");
        }
        return team;
    }
}
