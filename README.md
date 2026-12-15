# HackHub — Iterazione 4 (Spring Boot)

Piattaforma per la gestione di hackathon, sviluppata per il corso di Ingegneria del Software
(Università di Camerino). È la seconda fase del progetto: il codice Java della prima fase è portato su
Spring Boot, con persistenza JPA (database H2) e presentazione esposta come API REST.
Questa versione corrisponde all'**iterazione 4** del modello UML.

## Casi d'uso dell'iterazione

- Valuta sottomissione
- Proclama team vincitore
- Eroga premio
- Logout
- Gestisce il proprio profilo
- Elimina team
- Elimina Hackathon

Casi d'uso delle iterazioni precedenti, ancora presenti: Registrazione, Login, Gestisce privilegi account, Crea team, Invita utente, Accetta invito, Rifiuta invito, Lascia team, Iscrive team, Crea hackathon, Visualizza elenco e dettagli hackathon, Aggiunge mentore, Gestisce stato Hackathon, Invia sottomissione, Modifica sottomissione, Visualizza sottomissione, Crea richiesta di supporto, Visualizza richiesta di supporto, Pianifica call, Segnala team, Visualizza segnalazioni, Squalifica team.

Questa iterazione completa la piattaforma: valutazione, proclamazione del vincitore con erogazione del premio tramite PagoPA (secondo Adapter), logout, gestione del profilo ed eliminazione di team e hackathon.

## Requisiti

- JDK 21 o superiore
- Maven non va installato: il progetto include il Maven Wrapper (`mvnw`), che lo scarica al primo avvio.
  In alternativa si può usare Maven 3.9+ (incluso in IntelliJ IDEA)

## Avvio

Da IntelliJ: aprire la cartella `HackHub` (viene riconosciuto come progetto Maven) ed eseguire
`it.unicam.hackhub.HackHubApplication`. Da terminale, partendo dalla cartella principale del repository:

```bash
cd HackHub
./mvnw spring-boot:run
```

Su Windows il comando è `.\mvnw.cmd spring-boot:run`; con Maven installato, `mvn spring-boot:run`.

L'applicazione risponde su `http://localhost:8080`. Il database H2 è in memoria e viene ricreato a ogni
avvio; la console è su `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:hackhub`, utente `sa`).

All'avvio vengono creati alcuni account dimostrativi, tutti con password `password123`:

| Email | Ruolo |
|---|---|
| admin@hackhub.it | Admin |
| marco@hackhub.it | ORGANIZZATORE |
| giulia@hackhub.it | GIUDICE |
| luca@hackhub.it, sara@hackhub.it | MENTORE |

## Test

Dalla cartella `HackHub` (su Windows `.\mvnw.cmd test`):

```bash
./mvnw test
```

42 test: modello di dominio, controller con database H2 e uno scenario end-to-end sulle API REST.

## Autenticazione

`POST /api/account/login` restituisce un token da inviare nelle richieste successive con
l'intestazione `Authorization: Bearer <token>`. Le operazioni pubbliche (registrazione, login
ed elenco degli hackathon) non richiedono il token.

## API dell'iterazione

| Metodo | Percorso | Caso d'uso |
|---|---|---|
| POST | `/api/account/registrazione` | Registrazione |
| POST | `/api/account/login` | Login |
| POST | `/api/account/logout` | Logout |
| GET | `/api/account/profilo` | Profilo dell'utente autenticato |
| PUT | `/api/account/profilo` | Gestisce il proprio profilo |
| GET | `/api/admin/account` | Elenco degli account (Admin) |
| PUT | `/api/admin/account/{id}/ruolo` | Gestisce privilegi account |
| GET / POST | `/api/team` | Elenco dei team, Crea team |
| DELETE | `/api/team` | Elimina team |
| POST / GET | `/api/team/inviti` | Invita utente, inviti ricevuti |
| POST | `/api/team/inviti/{id}/accetta`, `.../rifiuta` | Accetta invito, Rifiuta invito |
| POST | `/api/team/lascia` | Lascia team |
| POST | `/api/hackathon` | Crea hackathon |
| GET | `/api/hackathon`, `/api/hackathon/{id}` | Visualizza elenco e dettagli hackathon |
| DELETE | `/api/hackathon/{id}` | Elimina Hackathon |
| POST | `/api/hackathon/{id}/mentori` | Aggiunge mentore |
| POST | `/api/hackathon/{id}/avanza` | Gestisce stato Hackathon |
| POST | `/api/hackathon/{id}/iscrizioni` | Iscrive team |
| POST | `/api/hackathon/{id}/vincitore` | Proclama team vincitore, Eroga premio |
| POST / PUT | `/api/sottomissioni` | Invia sottomissione, Modifica sottomissione |
| GET | `/api/sottomissioni/{id}`, `/api/hackathon/{id}/sottomissioni` | Visualizza sottomissione |
| POST | `/api/sottomissioni/{id}/valutazione` | Valuta sottomissione |
| POST | `/api/richieste` | Crea richiesta di supporto |
| GET | `/api/hackathon/{id}/richieste` | Visualizza richiesta di supporto |
| POST | `/api/richieste/{id}/call` | Pianifica call |
| POST / GET | `/api/hackathon/{id}/segnalazioni` | Segnala team, Visualizza segnalazioni |
| POST | `/api/hackathon/{id}/segnalazioni/{id}/squalifica`, `.../archiviazione` | Squalifica team, archiviazione |
| GET / PUT / DELETE | `/api/demo/orologio` | Data simulata per la dimostrazione |

Gli errori restituiscono un JSON `{ "stato", "errore", "messaggio" }` con codice 400 (regola violata o
dati non validi), 401 (login necessario), 403 (permessi insufficienti) o 404 (risorsa inesistente).

## Struttura

```
├── HackHub               progetto Maven: codice, test e Maven Wrapper
└── UML                   modello Visual Paradigm (Hackhub.vpp)
```

Package del codice:

```
it.unicam.hackhub
├── model                 entità JPA del dominio
│   └── stato             pattern State (hackathon e inviti) con converter JPA
├── repository            interfacce Spring Data JPA (salva, trovaPerId, ...)
├── controller            controller GRASP dei casi d'uso (@Service, @Transactional)
├── integrazione          pattern Adapter verso PagoPA e il calendario (@Component)
├── web                   API REST (al posto delle view) e gestione degli errori
│   ├── dto               richieste e risposte JSON
│   └── sicurezza         sessioni a token e utente autenticato
├── config                configurazione e dati iniziali
├── exception             errori di dominio
└── util                  orologio, cifratura, validazione
```

## Design pattern

| Pattern | Dove | Scopo |
|---|---|---|
| State | `Invito` + `StatoInvito` (InAttesa, Accettato, Rifiutato, Scaduto) | Accettazione e rifiuto sono possibili solo per un invito in attesa |
| State | `Hackathon` + `StatoHackathon` (InIscrizione, InCorso, InValutazione, Concluso) | Le operazioni consentite e i passaggi di stato dipendono dalla fase dell'hackathon |
| Adapter | `GoogleCalendarAdapter` → `GoogleCalendarAPI` | La pianificazione delle call usa `CalendarService` senza dipendere dal calendario esterno |
| Adapter | `PagoPAAdapter` → `PagoPAAPI` | L'erogazione del premio usa `PagamentoService` senza dipendere dal Sistema di Pagamento |
