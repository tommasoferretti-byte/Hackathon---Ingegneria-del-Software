# HackHub — Iterazione 3 (Java)

Piattaforma per la gestione di hackathon, sviluppata per il corso di Ingegneria del Software
(Università di Camerino). Questa versione implementa i casi d'uso dell'**iterazione 3** del modello
UML, con un'applicazione Java e uno strato di presentazione a riga di comando.

## Casi d'uso dell'iterazione

- Crea richiesta di supporto
- Visualizza richiesta di supporto
- Pianifica call
- Segnala team
- Visualizza segnalazioni
- Squalifica team

Casi d'uso delle iterazioni precedenti, ancora presenti: Registrazione, Login, Gestisce il proprio profilo, Crea team, Invita utente, Accetta invito, Rifiuta invito, Lascia team, Iscrive team, Crea hackathon, Visualizza elenco e dettagli hackathon, Aggiunge mentore, Gestisce stato Hackathon, Invia sottomissione, Modifica sottomissione, Visualizza sottomissione.

Questa iterazione introduce il primo pattern Adapter, verso il servizio Calendar esterno usato per prenotare le call.

## Requisiti

- JDK 21 o superiore
- Maven 3.9+ (incluso in IntelliJ IDEA)

## Esecuzione

Da IntelliJ: aprire la cartella del progetto (viene riconosciuto come progetto Maven) ed eseguire
la classe `it.unicam.hackhub.cli.HackHubApp`.

Da terminale:

```bash
mvn test
mvn compile exec:java
```

La demo esegue uno scenario che attraversa i casi d'uso implementati, mostrando anche alcuni flussi
alternativi (le righe che iniziano con `x`). Il tempo è simulato, così si possono far scattare le scadenze.

## Struttura

```
it.unicam.hackhub
├── model                      entità del dominio (Utente, Team, Hackathon, Invito, ...)
│   └── stato
│       ├── hackathon          pattern State: ciclo di vita dell'hackathon
│       └── invito             pattern State: stati dell'invito
├── repository                 interfacce di persistenza
│   └── memoria                implementazioni in memoria
├── service                    controller GRASP dei casi d'uso
├── integrazione
│   └── calendar               pattern Adapter verso il sistema Calendar
├── exception                  errori di dominio
├── util                       orologio, cifratura password, validazione
└── cli                        presentazione a riga di comando
```

## Design pattern

| Pattern | Dove | Scopo |
|---|---|---|
| State | `Invito` + `StatoInvito` (InAttesa, Accettato, Rifiutato, Scaduto) | Accettazione e rifiuto sono possibili solo per un invito in attesa |
| State | `Hackathon` + `StatoHackathon` (InIscrizione, InCorso, InValutazione, Concluso) | Le operazioni consentite e i passaggi di stato dipendono dalla fase dell'hackathon |
| Adapter | `GoogleCalendarAdapter` → `GoogleCalendarAPI` | La pianificazione delle call usa `CalendarService` senza dipendere dal calendario esterno |
