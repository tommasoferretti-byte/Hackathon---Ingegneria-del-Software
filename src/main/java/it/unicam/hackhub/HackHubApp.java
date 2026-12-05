package it.unicam.hackhub;

import it.unicam.hackhub.model.Admin;
import it.unicam.hackhub.model.DatiHackathon;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.RichiestaSupporto;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Segnalazione;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.util.Orologio;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

/**
 * Demo a riga di comando: esegue uno scenario completo che attraversa tutti i casi d'uso
 * dell'iterazione 4, mostrando anche i flussi alternativi (righe che iniziano con "x").
 * Il tempo è simulato con {@link Orologio} per far scattare le scadenze dell'hackathon.
 */
public final class HackHubApp {

    private static final ZoneId ZONA = ZoneId.of("Europe/Rome");
    private static final PrintStream OUT = new PrintStream(System.out, true, StandardCharsets.UTF_8);

    private HackHubApp() {
    }

    public static void main(String[] args) {
        impostaData(LocalDateTime.of(2026, 3, 1, 10, 0));
        Piattaforma hub = new Piattaforma(OUT);
        Admin admin = hub.admin();

        titolo("Registrazione e Login (Visitatore)");
        Utente alice = hub.account().registra("Alice", "Rossi", "alice", "alice@hackhub.it", "password1");
        Utente bruno = hub.account().registra("Bruno", "Bianchi", "bruno", "bruno@hackhub.it", "password2");
        Utente carla = hub.account().registra("Carla", "Verdi", "carla", "carla@hackhub.it", "password3");
        Utente dario = hub.account().registra("Dario", "Neri", "dario", "dario@hackhub.it", "password4");
        Utente elena = hub.account().registra("Elena", "Gialli", "elena", "elena@hackhub.it", "password5");
        Utente marco = hub.account().registra("Marco", "Blu", "marco", "marco@hackhub.it", "password6");
        Utente giulia = hub.account().registra("Giulia", "Viola", "giulia", "giulia@hackhub.it", "password7");
        Utente luca = hub.account().registra("Luca", "Grigi", "luca", "luca@hackhub.it", "password8");
        Utente sara = hub.account().registra("Sara", "Marroni", "sara", "sara@hackhub.it", "password9");
        hub.account().registra("Alice", "Rossi", "alice2", "alice@hackhub.it", "password1");
        hub.account().registra("Zeno", "Bassi", "zeno", "zeno@hackhub.it", "corta");
        hub.account().login("alice@hackhub.it", "sbagliata");
        hub.account().login("alice@hackhub.it", "password1");

        titolo("Gestisce privilegi account (Admin)");
        hub.account().login(Piattaforma.EMAIL_ADMIN, Piattaforma.PASSWORD_ADMIN);
        hub.amministrazione().modificaRuolo(admin, marco.getIdUtente(), RuoloUtente.ORGANIZZATORE);
        hub.amministrazione().modificaRuolo(admin, giulia.getIdUtente(), RuoloUtente.GIUDICE);
        hub.amministrazione().modificaRuolo(admin, luca.getIdUtente(), RuoloUtente.MENTORE);
        hub.amministrazione().modificaRuolo(admin, sara.getIdUtente(), RuoloUtente.MENTORE);
        hub.amministrazione().mostraAccount(admin);

        titolo("Crea hackathon (Organizzatore)");
        DatiHackathon dati = new DatiHackathon("HackHub Spring 2026",
                "Progetti open source, team di massimo 3 persone, codice originale",
                LocalDateTime.of(2026, 3, 10, 23, 59), LocalDate.of(2026, 3, 12), LocalDate.of(2026, 3, 14),
                "Camerino", 1500.0, 3);
        hub.hackathon().creaHackathon(alice, dati, giulia.getIdUtente(), List.of(luca.getIdUtente()));
        hub.hackathon().creaHackathon(marco, new DatiHackathon("Date errate", "x", LocalDateTime.of(2026, 3, 20, 0, 0),
                LocalDate.of(2026, 3, 12), LocalDate.of(2026, 3, 14), "Camerino", 100, 3),
                giulia.getIdUtente(), List.of(luca.getIdUtente()));
        Hackathon hackathon = hub.hackathon().creaHackathon(marco, dati, giulia.getIdUtente(), List.of(luca.getIdUtente()));
        UUID idHackathon = hackathon.getIdHackathon();

        titolo("Visualizza elenco e dettagli hackathon (Visitatore)");
        hub.hackathon().mostraElenco();
        hub.hackathon().mostraDettagli(idHackathon);
        hub.hackathon().mostraDettagli(UUID.randomUUID());

        titolo("Aggiunge mentore (Organizzatore)");
        hub.hackathon().aggiungiMentore(marco, idHackathon, sara.getIdUtente());
        hub.hackathon().aggiungiMentore(marco, idHackathon, bruno.getIdUtente());

        titolo("Crea team, Invita utente, Accetta e Rifiuta invito");
        Team alfa = hub.team().creaTeam(alice, "Alfa", "Sviluppo web");
        hub.team().creaTeam(carla, "Beta", "Data science");
        hub.team().creaTeam(dario, "alfa", "Nome già usato");
        hub.team().creaTeam(luca, "Omega", "Membro dello staff");
        Invito invitoAlfa = hub.team().invitaUtente(alice, "bruno@hackhub.it");
        hub.team().invitaUtente(carla, "bruno@hackhub.it");
        hub.team().invitaUtente(alice, "nessuno@hackhub.it");
        hub.team().mostraInviti(bruno);
        hub.team().accettaInvito(bruno, invitoAlfa.getIdInvito());
        hub.team().mostraInviti(bruno);
        Invito invitoDario = hub.team().invitaUtente(carla, "dario@hackhub.it");
        hub.team().rifiutaInvito(dario, invitoDario.getIdInvito());
        hub.team().accettaInvito(dario, invitoDario.getIdInvito());
        hub.amministrazione().modificaRuolo(admin, bruno.getIdUtente(), RuoloUtente.MENTORE);

        titolo("Lascia team ed Elimina team");
        hub.team().creaTeam(dario, "Delta", "Cybersecurity");
        hub.team().lasciaTeam(dario);
        hub.team().creaTeam(elena, "Gamma", "Mobile");
        hub.team().eliminaTeam(elena);
        hub.team().mostraTeam();

        titolo("Iscrive team (Team leader)");
        hub.team().iscriviTeam(bruno, idHackathon);
        hub.team().iscriviTeam(alice, idHackathon);
        Team beta = carla.getTeam();
        hub.team().iscriviTeam(carla, idHackathon);
        hub.team().iscriviTeam(alice, idHackathon);
        hub.team().lasciaTeam(bruno);

        titolo("Elimina Hackathon (Organizzatore)");
        Hackathon annullato = hub.hackathon().creaHackathon(marco, new DatiHackathon("Hackathon annullato",
                "Regolamento", LocalDateTime.of(2026, 4, 1, 23, 59), LocalDate.of(2026, 4, 3), LocalDate.of(2026, 4, 4),
                "Macerata", 500, 4), giulia.getIdUtente(), List.of(sara.getIdUtente()));
        hub.hackathon().eliminaHackathon(alice, annullato.getIdHackathon());
        hub.hackathon().eliminaHackathon(marco, annullato.getIdHackathon());

        titolo("Gestisce stato Hackathon: inizio");
        hub.hackathon().avanzaStato(marco, idHackathon);
        impostaData(LocalDateTime.of(2026, 3, 12, 9, 0));
        hub.hackathon().avanzaStato(marco, idHackathon);
        hub.hackathon().eliminaHackathon(marco, idHackathon);

        titolo("Invia, Modifica e Visualizza sottomissione");
        Sottomissione eco = hub.sottomissioni().inviaSottomissione(bruno, "EcoTrack",
                "Monitoraggio dei consumi domestici", "https://github.com/alfa/ecotrack");
        hub.sottomissioni().inviaSottomissione(alice, "EcoTrack bis", "Seconda consegna", "https://github.com/alfa/bis");
        hub.sottomissioni().modificaSottomissione(alice, "EcoTrack", "Monitoraggio dei consumi con previsioni IA",
                "https://github.com/alfa/ecotrack");
        hub.sottomissioni().inviaSottomissione(carla, "DataViz", "Dashboard open data", "github.com/beta");
        hub.sottomissioni().inviaSottomissione(carla, "DataViz", "Dashboard open data", "https://github.com/beta/dataviz");
        hub.sottomissioni().mostraSottomissioni(alice, idHackathon);
        hub.sottomissioni().mostraSottomissioni(sara, idHackathon);

        titolo("Crea richiesta di supporto, Visualizza richieste e Pianifica call");
        hub.supporto().creaRichiesta(bruno, "Aiuto");
        RichiestaSupporto richiestaAlfa = hub.supporto().creaRichiesta(alice, "Problemi con il deploy del backend");
        RichiestaSupporto richiestaBeta = hub.supporto().creaRichiesta(carla, "Dubbi sul dataset");
        hub.supporto().mostraRichieste(alice, idHackathon);
        hub.supporto().mostraRichieste(luca, idHackathon);
        hub.supporto().pianificaCall(luca, richiestaAlfa.getIdRichiesta(), LocalDateTime.of(2026, 3, 12, 15, 0), 30);
        hub.supporto().pianificaCall(sara, richiestaBeta.getIdRichiesta(), LocalDateTime.of(2026, 3, 12, 15, 15), 30);
        hub.supporto().pianificaCall(sara, richiestaBeta.getIdRichiesta(), LocalDateTime.of(2026, 3, 12, 16, 0), 30);
        hub.supporto().pianificaCall(luca, richiestaAlfa.getIdRichiesta(), LocalDateTime.of(2026, 3, 12, 17, 0), 30);

        titolo("Segnala team, Visualizza segnalazioni e Squalifica team");
        Segnalazione segnalazione = hub.supporto().segnalaTeam(luca, idHackathon, beta.getIdTeam(),
                "Il codice consegnato è copiato da un progetto esistente");
        hub.supporto().segnalaTeam(luca, idHackathon, alfa.getIdTeam(), "");
        hub.supporto().mostraSegnalazioni(luca, idHackathon);
        hub.supporto().mostraSegnalazioni(marco, idHackathon);
        hub.supporto().squalificaTeam(marco, idHackathon, segnalazione.getIdSegnalazione());
        hub.sottomissioni().mostraSottomissioni(giulia, idHackathon);

        titolo("Gestisce stato Hackathon: fine e valutazione");
        hub.hackathon().avanzaStato(marco, idHackathon);
        impostaData(LocalDateTime.of(2026, 3, 15, 9, 0));
        hub.sottomissioni().modificaSottomissione(alice, "Tardi", "Fuori tempo", "https://github.com/alfa/tardi");
        hub.hackathon().avanzaStato(marco, idHackathon);
        hub.hackathon().avanzaStato(marco, idHackathon);

        titolo("Valuta sottomissione (Giudice)");
        hub.sottomissioni().valutaSottomissione(luca, eco.getIdSottomissione(), "Ottimo", 9);
        hub.sottomissioni().valutaSottomissione(giulia, eco.getIdSottomissione(), "Ottimo", 12);
        hub.sottomissioni().valutaSottomissione(giulia, eco.getIdSottomissione(),
                "Idea solida, ben realizzata e documentata", 9);

        titolo("Proclama team vincitore ed Eroga premio (Organizzatore)");
        hub.hackathon().proclamaVincitore(marco, idHackathon, beta.getIdTeam());
        hub.hackathon().proclamaVincitore(marco, idHackathon, alfa.getIdTeam());
        hub.hackathon().mostraDettagli(idHackathon);

        titolo("Gestisce il proprio profilo e Logout");
        hub.account().modificaProfilo(alice, "Alice", "Rossi", "carla", null, null);
        hub.account().modificaProfilo(alice, "Alice", "Rossi", "alice.r", "sbagliata", "nuovapassword");
        hub.account().modificaProfilo(alice, "Alice", "Rossi", "alice.r", "password1", "nuovapassword");
        hub.account().logout(alice, false);
        hub.account().logout(alice, true);
        hub.hackathon().mostraElenco();

        Orologio.ripristina();
    }

    private static void titolo(String testo) {
        OUT.println();
        OUT.println("=== " + testo);
    }

    private static void impostaData(LocalDateTime data) {
        Orologio.imposta(Clock.fixed(data.atZone(ZONA).toInstant(), ZONA));
        OUT.println("  ..  data simulata: " + data);
    }
}
