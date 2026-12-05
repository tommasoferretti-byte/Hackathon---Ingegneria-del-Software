# HackHub — Iterazione 4 (Java)

Piattaforma per la gestione di hackathon, sviluppata per il corso di Ingegneria del Software
(Università di Camerino). Questa versione implementa i casi d'uso dell'**iterazione 4** del modello
UML, con un'applicazione Java organizzata in modello, repository, controller e view a riga di comando.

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
- Maven 3.9+ (incluso in IntelliJ IDEA)

## Esecuzione

Da IntelliJ: aprire la cartella del progetto (viene riconosciuto come progetto Maven) ed eseguire
la classe `it.unicam.hackhub.HackHubApp`.

Da terminale:

```bash
mvn test
mvn compile exec:java
```

La demo esegue uno scenario che attraversa i casi d'uso implementati, passando dalle view come farebbe
un utente e mostrando anche i flussi alternativi (le righe che iniziano con `x`). Il tempo è simulato,
così si possono far scattare le scadenze. I test sono 45: modello, controller e view.

## Struttura

```
it.unicam.hackhub
├── HackHubApp, Piattaforma   avvio della demo e collegamento dei componenti
├── model                      entità del dominio (Utente, Admin, Team, Hackathon, Invito, ...)
│   └── stato
│       ├── hackathon          pattern State: ciclo di vita dell'hackathon
│       └── invito             pattern State: stati dell'invito
├── repository                 interfacce di persistenza
│   └── memoria                implementazioni in memoria (InMemory...Repository)
├── controller                 controller GRASP dei casi d'uso
├── integrazione
│   ├── pagamento              pattern Adapter verso PagoPA
│   └── calendar               pattern Adapter verso il calendario esterno
├── view                       presentazione a riga di comando
├── exception                  errori di dominio
└── util                       orologio, cifratura password, validazione
```

## Design pattern

| Pattern | Dove | Scopo |
|---|---|---|
| State | `Invito` + `StatoInvito` (InAttesa, Accettato, Rifiutato, Scaduto) | Accettazione e rifiuto sono possibili solo per un invito in attesa |
| State | `Hackathon` + `StatoHackathon` (InIscrizione, InCorso, InValutazione, Concluso) | Le operazioni consentite e i passaggi di stato dipendono dalla fase dell'hackathon |
| Adapter | `GoogleCalendarAdapter` → `GoogleCalendarAPI` | La pianificazione delle call usa `CalendarService` senza dipendere dal calendario esterno |
| Adapter | `PagoPAAdapter` → `PagoPAAPI` | L'erogazione del premio usa `PagamentoService` senza dipendere dal Sistema di Pagamento |
