package it.unicam.hackhub.cli;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.DatiHackathon;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.util.Orologio;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Strato di presentazione a riga di comando.
 * <p>
 * Esegue uno scenario completo che attraversa tutti i casi d'uso dell'iterazione 1, mostrando
 * sia i flussi principali sia alcuni flussi alternativi (errori attesi). Il tempo è simulato
 * con {@link Orologio} per far scattare la scadenza delle iscrizioni.
 */
public class HackHubApp {

    private static final ZoneId ZONA = ZoneId.of("Europe/Rome");
    private static final String PASSWORD = "password123";

    private final Piattaforma hub = new Piattaforma();

    public static void main(String[] args) {
        new HackHubApp().esegui();
    }

    void esegui() {
        impostaData(LocalDateTime.of(2026, 3, 1, 10, 0));

        titolo("Registrazione e Login");
        Utente admin = registra("Anna", "Rossi", "admin");
        admin.setRuolo(RuoloUtente.ADMIN); // account amministratore iniziale della piattaforma
        Utente org = registra("Marco", "Bianchi", "marco");
        Utente giudice = registra("Giulia", "Verdi", "giulia");
        Utente mentore1 = registra("Luca", "Neri", "luca");
        Utente mentore2 = registra("Sara", "Gallo", "sara");
        Utente mentore3 = registra("Paolo", "Riva", "paolo");
        Utente alice = registra("Alice", "Conti", "alice");
        Utente bruno = registra("Bruno", "Fabbri", "bruno");
        Utente carla = registra("Carla", "Marini", "carla");
        Utente dario = registra("Dario", "Greco", "dario");
        Utente elena = registra("Elena", "Costa", "elena");
        tenta("Registrazione con email già usata", () -> registra("Alice", "Bis", "alice2", "alice@hackhub.it"));
        tenta("Login con password errata", () -> hub.account().login("alice@hackhub.it", "sbagliata"));
        Utente sessione = hub.account().login("alice@hackhub.it", PASSWORD);
        stampa("Login riuscito: " + sessione);

        titolo("Account dello staff");
        // le qualifiche dello staff sono assegnate dalla piattaforma
        org.setRuolo(RuoloUtente.ORGANIZZATORE);
        giudice.setRuolo(RuoloUtente.GIUDICE);
        mentore1.setRuolo(RuoloUtente.MENTORE);
        mentore2.setRuolo(RuoloUtente.MENTORE);
        mentore3.setRuolo(RuoloUtente.MENTORE);
        hub.account().getAccount().forEach(u -> stampa(u.toString()));

        titolo("Crea hackathon (Organizzatore)");
        DatiHackathon dati = new DatiHackathon("HackHub Spring 2026",
                "Progetti open source, team di massimo 3 persone, codice originale",
                LocalDateTime.of(2026, 3, 10, 23, 59), LocalDate.of(2026, 3, 12), LocalDate.of(2026, 3, 14),
                "Camerino", 1500.0, 3);
        tenta("Creazione da un utente senza ruolo ORGANIZZATORE",
                () -> hub.hackathon().creaHackathon(alice, dati, giudice, List.of(mentore1)));
        tenta("Creazione senza mentori", () -> hub.hackathon().creaHackathon(org, dati, giudice, List.of()));
        Hackathon hackathon = hub.hackathon().creaHackathon(org, dati, giudice, List.of(mentore1, mentore2, mentore3));
        stampa(hackathon.toString());

        titolo("Crea team, Invita utente, Accetta/Rifiuta invito");
        Team alfa = hub.team().creaTeam(alice, "Alfa", "Sviluppo web");
        hub.team().creaTeam(carla, "Beta", "Data science");
        hub.team().creaTeam(elena, "Gamma", "Mobile");
        tenta("Nome del team già esistente", () -> hub.team().creaTeam(dario, "alfa", "x"));
        Invito invitoBruno = hub.team().invitaUtente(alice, "bruno");
        Invito invitoBrunoDaBeta = hub.team().invitaUtente(carla, "bruno@hackhub.it");
        tenta("Invito a un utente già invitato dallo stesso team", () -> hub.team().invitaUtente(alice, "bruno"));
        tenta("Invito a un utente inesistente", () -> hub.team().invitaUtente(alice, "nessuno"));
        hub.team().accettaInvito(bruno, invitoBruno);
        stampa("Bruno accetta: " + invitoBruno + " | invito di Beta: " + invitoBrunoDaBeta.getStato().getNome());
        Invito invitoDario = hub.team().invitaUtente(carla, "dario");
        hub.team().rifiutaInvito(dario, invitoDario);
        stampa("Dario rifiuta: " + invitoDario);
        tenta("Accettare un invito già rifiutato", () -> hub.team().accettaInvito(dario, invitoDario));
        tenta("Membro dello staff in un team", () -> hub.team().creaTeam(mentore1, "Omega", "x"));
        hub.team().creaTeam(dario, "Delta", "Cybersecurity");
        hub.team().getTeam().forEach(t -> stampa(t.toString()));

        titolo("Lascia team");
        tenta("Il Team leader lascia un team con altri membri", () -> hub.team().lasciaTeam(alice));
        hub.team().lasciaTeam(dario);
        stampa("Dario lascia Delta, che resta vuoto e viene eliminato: " + hub.team().getTeam().stream()
                .map(Team::getNome).toList());

        titolo("Iscrive team");
        hub.team().iscriviTeam(alice, hackathon);
        hub.team().iscriviTeam(carla, hackathon);
        tenta("Iscrizione da un membro che non è Team leader", () -> hub.team().iscriviTeam(bruno, hackathon));
        tenta("Team già iscritto", () -> hub.team().iscriviTeam(alice, hackathon));
        impostaData(LocalDateTime.of(2026, 3, 11, 9, 0));
        tenta("Iscrizione dopo la scadenza", () -> hub.team().iscriviTeam(elena, hackathon));
        stampa("Team iscritti a " + hackathon.getNome() + ": "
                + hackathon.getIscrizioniConfermate().stream().map(i -> i.getTeam().getNome()).toList());
        stampa("Alfa: " + alfa);

        titolo("Notifiche ricevute da Alice");
        alice.getNotifiche().forEach(n -> stampa("- " + n));

        Orologio.ripristina();
    }

    // ---------------------------------------------------------------- supporto alla demo

    private Utente registra(String nome, String cognome, String username) {
        return registra(nome, cognome, username, username + "@hackhub.it");
    }

    private Utente registra(String nome, String cognome, String username, String email) {
        return hub.account().registra(nome, cognome, username, email, PASSWORD);
    }

    private static void impostaData(LocalDateTime data) {
        Orologio.imposta(Clock.fixed(data.atZone(ZONA).toInstant(), ZONA));
        System.out.println("\n[Data simulata: " + data + "]");
    }

    /** Esegue un'operazione che deve fallire e mostra il messaggio di errore del flusso alternativo. */
    private static void tenta(String descrizione, Runnable operazione) {
        try {
            operazione.run();
            System.out.println("  ! " + descrizione + ": nessun errore (inatteso)");
        } catch (HackHubException e) {
            System.out.println("  x " + descrizione + " -> " + e.getMessage());
        }
    }

    private static void titolo(String testo) {
        System.out.println("\n=== " + testo + " ===");
    }

    private static void stampa(String testo) {
        if (!testo.isEmpty()) {
            System.out.println("  " + testo.replace("\n", "\n  "));
        }
    }
}
