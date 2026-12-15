package it.unicam.hackhub.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.unicam.hackhub.model.Admin;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.util.Cifratura;
import it.unicam.hackhub.util.Orologio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/**
 * Scenario completo eseguito attraverso le API REST, come farebbe un client: dalla registrazione
 * degli utenti fino alla proclamazione del vincitore, all'eliminazione e al logout, verificando anche i codici di errore.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ScenarioApiTest {

    private static final String PASSWORD = "password123";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;
    @Autowired
    private UtenteRepository utenti;

    @AfterEach
    void ripristinaOrologio() {
        Orologio.ripristina();
    }

    @Test
    void scenarioCompleto() throws Exception {
        impostaData("2026-04-01T10:00:00");
        utenti.salva(new Admin("Anna", "Rossi", "admin", "admin@api.it", Cifratura.hash(PASSWORD)));
        String admin = login("admin");

        // Registrazione, login e Gestisce privilegi account (Admin)
        String org = registraELogin("org");
        registraELogin("giudice");
        String mentore = registraELogin("mentore");
        String alice = registraELogin("alice");
        String bruno = registraELogin("bruno");
        chiama(post("/api/account/registrazione"), null,
                Map.of("nome", "X", "cognome", "Y", "username", "alice2", "email", "alice@api.it", "password", PASSWORD), 400);
        chiama(post("/api/account/login"), null, Map.of("email", "alice@api.it", "password", "sbagliata"), 400);
        chiama(post("/api/team"), null, Map.of("nome", "Senza login"), 401);
        chiama(put("/api/admin/account/" + id("org") + "/ruolo"), alice, Map.of("ruolo", "ORGANIZZATORE"), 403);
        chiama(put("/api/admin/account/" + id("org") + "/ruolo"), admin, Map.of("ruolo", "ORGANIZZATORE"), 200);
        chiama(put("/api/admin/account/" + id("giudice") + "/ruolo"), admin, Map.of("ruolo", "GIUDICE"), 200);
        chiama(put("/api/admin/account/" + id("mentore") + "/ruolo"), admin, Map.of("ruolo", "MENTORE"), 200);
        assertEquals(6, chiama(get("/api/admin/account"), admin, null, 200).size());

        // Crea hackathon (Organizzatore)
        Map<String, Object> hackathon = Map.of("nome", "API Hack", "regolamento", "Codice originale",
                "scadenzaIscrizioni", "2026-04-10T23:59:00", "dataInizio", "2026-04-12", "dataFine", "2026-04-14",
                "luogo", "Camerino", "premio", 2000, "dimensioneMassimaTeam", 3,
                "idGiudice", id("giudice"), "idMentori", List.of(id("mentore")));
        chiama(post("/api/hackathon"), alice, hackathon, 403);
        JsonNode creato = chiama(post("/api/hackathon"), org, hackathon, 201);
        assertEquals("IN_ISCRIZIONE", creato.get("stato").asText());
        String idHackathon = creato.get("id").asText();

        // Crea team, Invita utente, Accetta invito
        String idTeam = chiama(post("/api/team"), alice, Map.of("nome", "Alfa", "descrizione", "Web"), 201)
                .get("id").asText();
        chiama(post("/api/team"), bruno, Map.of("nome", "alfa", "descrizione", "Doppione"), 400);
        chiama(post("/api/team/inviti"), alice, Map.of("emailDestinatario", "nessuno@api.it"), 404);
        String idInvito = chiama(post("/api/team/inviti"), alice, Map.of("emailDestinatario", "bruno@api.it"), 201)
                .get("id").asText();
        assertEquals(1, chiama(get("/api/team/inviti"), bruno, null, 200).size());
        assertEquals(2, chiama(post("/api/team/inviti/" + idInvito + "/accetta"), bruno, null, 200).get("membri").size());
        assertEquals("Alfa", chiama(get("/api/account/profilo"), bruno, null, 200).get("team").get("nome").asText());

        // Iscrive team (solo il Team leader, una sola volta)
        chiama(post("/api/hackathon/" + idHackathon + "/iscrizioni"), bruno, null, 403);
        chiama(post("/api/hackathon/" + idHackathon + "/iscrizioni"), alice, null, 201);
        chiama(post("/api/hackathon/" + idHackathon + "/iscrizioni"), alice, null, 400);
        chiama(post("/api/hackathon/00000000-0000-0000-0000-000000000000/iscrizioni"), alice, null, 404);
        chiama(post("/api/team/lascia"), bruno, null, 400);

        // Visualizza elenco e dettagli (Visitatore), Aggiunge mentore
        assertEquals(1, chiama(get("/api/hackathon"), null, null, 200).size());
        assertEquals(1, chiama(get("/api/hackathon/" + idHackathon), null, null, 200).get("teamIscritti").size());
        chiama(get("/api/hackathon/00000000-0000-0000-0000-000000000000"), null, null, 404);
        String sara = registraELogin("sara");
        chiama(post("/api/hackathon/" + idHackathon + "/mentori"), org, Map.of("id", id("sara")), 400);
        chiama(put("/api/admin/account/" + id("sara") + "/ruolo"), admin, Map.of("ruolo", "MENTORE"), 200);
        assertEquals(2, chiama(post("/api/hackathon/" + idHackathon + "/mentori"), org, Map.of("id", id("sara")), 200)
                .get("mentori").size());

        // Gestisce stato Hackathon: inizio
        chiama(post("/api/hackathon/" + idHackathon + "/avanza"), org, null, 400);
        impostaData("2026-04-12T09:00:00");
        chiama(post("/api/hackathon/" + idHackathon + "/avanza"), alice, null, 403);
        assertEquals("IN_CORSO", chiama(post("/api/hackathon/" + idHackathon + "/avanza"), org, null, 200)
                .get("stato").asText());

        // Invia, Modifica e Visualizza sottomissione
        Map<String, Object> sottomissione = Map.of("titolo", "EcoTrack", "descrizione", "Consumi",
                "linkRepository", "https://github.com/alfa/ecotrack");
        String idSottomissione = chiama(post("/api/sottomissioni"), bruno, sottomissione, 201).get("id").asText();
        chiama(post("/api/sottomissioni"), alice, sottomissione, 400);
        chiama(put("/api/sottomissioni"), alice, Map.of("titolo", "EcoTrack 2", "descrizione", "Consumi e IA",
                "linkRepository", "https://github.com/alfa/ecotrack"), 200);
        chiama(get("/api/hackathon/" + idHackathon + "/sottomissioni"), alice, null, 403);
        assertEquals("EcoTrack 2", chiama(get("/api/hackathon/" + idHackathon + "/sottomissioni"), sara, null, 200)
                .get(0).get("titolo").asText());
        assertEquals("EcoTrack 2", chiama(get("/api/sottomissioni/" + idSottomissione), bruno, null, 200)
                .get("titolo").asText());

        // Crea e Visualizza richiesta di supporto, Pianifica call
        chiama(post("/api/richieste"), bruno, Map.of("descrizione", "Aiuto"), 403);
        String idRichiesta = chiama(post("/api/richieste"), alice, Map.of("descrizione", "Problemi con il deploy"), 201)
                .get("id").asText();
        chiama(get("/api/hackathon/" + idHackathon + "/richieste"), alice, null, 403);
        assertEquals(1, chiama(get("/api/hackathon/" + idHackathon + "/richieste"), mentore, null, 200).size());
        JsonNode call = chiama(post("/api/richieste/" + idRichiesta + "/call"), mentore,
                Map.of("dataOra", "2026-04-12T18:00:00", "durataMinuti", 30), 201);
        assertTrue(call.get("link").asText().startsWith("https://meet.google.com/"));
        chiama(post("/api/richieste/" + idRichiesta + "/call"), mentore,
                Map.of("dataOra", "2026-04-12T19:00:00", "durataMinuti", 30), 400);

        // Segnala team, Visualizza segnalazioni, archiviazione della segnalazione infondata
        String idSegnalazione = chiama(post("/api/hackathon/" + idHackathon + "/segnalazioni"), mentore,
                Map.of("idTeam", idTeam, "motivazione", "Sospetto plagio"), 201).get("id").asText();
        chiama(get("/api/hackathon/" + idHackathon + "/segnalazioni"), mentore, null, 403);
        assertEquals(1, chiama(get("/api/hackathon/" + idHackathon + "/segnalazioni"), org, null, 200).size());
        assertEquals("ARCHIVIATA", chiama(post("/api/hackathon/" + idHackathon + "/segnalazioni/" + idSegnalazione
                + "/archiviazione"), org, null, 200).get("stato").asText());
        chiama(post("/api/hackathon/" + idHackathon + "/segnalazioni/" + idSegnalazione + "/squalifica"), org, null, 400);

        // Fine dell'hackathon: valutazione
        impostaData("2026-04-15T09:00:00");
        chiama(put("/api/sottomissioni"), alice, sottomissione, 400);
        assertEquals("IN_VALUTAZIONE", chiama(post("/api/hackathon/" + idHackathon + "/avanza"), org, null, 200)
                .get("stato").asText());

        // Valuta sottomissione, Proclama team vincitore ed Eroga premio
        chiama(post("/api/hackathon/" + idHackathon + "/avanza"), org, null, 400);
        chiama(post("/api/hackathon/" + idHackathon + "/vincitore"), org, Map.of("id", idTeam), 400);
        chiama(post("/api/sottomissioni/" + idSottomissione + "/valutazione"), mentore,
                Map.of("giudizio", "Ottimo", "punteggio", 9), 403);
        chiama(post("/api/sottomissioni/" + idSottomissione + "/valutazione"), login("giudice"),
                Map.of("giudizio", "Ottimo", "punteggio", 11), 400);
        assertEquals(9, chiama(post("/api/sottomissioni/" + idSottomissione + "/valutazione"), login("giudice"),
                Map.of("giudizio", "Ottimo lavoro", "punteggio", 9), 201).get("punteggio").asInt());
        JsonNode proclamazione = chiama(post("/api/hackathon/" + idHackathon + "/vincitore"), org,
                Map.of("id", idTeam), 200);
        assertEquals("CONCLUSO", proclamazione.get("hackathon").get("stato").asText());
        assertEquals("Alfa", proclamazione.get("hackathon").get("vincitore").get("nome").asText());
        assertEquals("ESEGUITO", proclamazione.get("pagamento").get("esito").asText());
        assertEquals(2000, proclamazione.get("pagamento").get("importo").asDouble());
        chiama(delete("/api/hackathon/" + idHackathon), org, null, 400);

        // Elimina team ed Elimina Hackathon
        chiama(delete("/api/team"), bruno, null, 403);
        chiama(delete("/api/team"), alice, null, 204);
        assertTrue(chiama(get("/api/account/profilo"), bruno, null, 200).get("team").isNull());
        Map<String, Object> annullato = Map.of("nome", "Annullato", "regolamento", "x",
                "scadenzaIscrizioni", "2026-05-10T23:59:00", "dataInizio", "2026-05-12", "dataFine", "2026-05-14",
                "luogo", "Macerata", "premio", 100, "dimensioneMassimaTeam", 3,
                "idGiudice", id("giudice"), "idMentori", List.of(id("mentore")));
        String idAnnullato = chiama(post("/api/hackathon"), org, annullato, 201).get("id").asText();
        chiama(delete("/api/hackathon/" + idAnnullato), org, null, 204);
        chiama(get("/api/hackathon/" + idAnnullato), null, null, 404);

        // Gestisce il proprio profilo e Logout
        chiama(put("/api/account/profilo"), alice, Map.of("nome", "Alice", "cognome", "Rossi", "username", "bruno"), 400);
        chiama(put("/api/account/profilo"), alice, Map.of("nome", "Alice", "cognome", "Rossi", "username", "alice.r",
                "passwordAttuale", "sbagliata", "nuovaPassword", "nuovapassword"), 400);
        assertEquals("alice.r", chiama(put("/api/account/profilo"), alice, Map.of("nome", "Alice", "cognome", "Rossi",
                "username", "alice.r", "passwordAttuale", PASSWORD, "nuovaPassword", "nuovapassword"), 200)
                .get("username").asText());
        chiama(post("/api/account/logout"), alice, null, 204);
        chiama(get("/api/account/profilo"), alice, null, 401);
        chiama(post("/api/account/login"), null, Map.of("email", "alice@api.it", "password", "nuovapassword"), 200);
    }

    private String registraELogin(String username) throws Exception {
        chiama(post("/api/account/registrazione"), null, Map.of("nome", username, "cognome", "Test",
                "username", username, "email", username + "@api.it", "password", PASSWORD), 201);
        return login(username);
    }

    private String login(String username) throws Exception {
        return chiama(post("/api/account/login"), null, Map.of("email", username + "@api.it", "password", PASSWORD), 200)
                .get("token").asText();
    }

    private String id(String username) {
        return utenti.trovaPerEmail(username + "@api.it").orElseThrow().getIdUtente().toString();
    }

    private void impostaData(String dataOra) throws Exception {
        chiama(put("/api/demo/orologio"), null, Map.of("dataOra", dataOra), 200);
    }

    /** Esegue la richiesta, verifica il codice HTTP atteso e restituisce il corpo JSON. */
    private JsonNode chiama(MockHttpServletRequestBuilder richiesta, String token, Object corpo, int statoAtteso)
            throws Exception {
        if (token != null) {
            richiesta.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        if (corpo != null) {
            richiesta.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(corpo));
        }
        MvcResult risultato = mvc.perform(richiesta).andReturn();
        String testo = risultato.getResponse().getContentAsString();
        assertEquals(statoAtteso, risultato.getResponse().getStatus(), "Risposta inattesa: " + testo);
        return testo.isEmpty() ? json.nullNode() : json.readTree(testo);
    }
}
