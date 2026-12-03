# HackHub — Iterazione 1 (Java)

Piattaforma per la gestione di hackathon, sviluppata per il corso di Ingegneria del Software
(Università di Camerino). Questa versione implementa i casi d'uso dell'**iterazione 1** del modello
UML, con un'applicazione Java organizzata in modello, repository, controller e view a riga di comando.

## Casi d'uso dell'iterazione

- Registrazione
- Login
- Gestisce privilegi account
- Crea team
- Invita utente
- Accetta invito
- Rifiuta invito
- Lascia team
- Iscrive team
- Crea hackathon

In questa iterazione lo stato dell'hackathon è una semplice enumerazione: il ciclo di vita completo, con il pattern State, arriva nell'iterazione 2.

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
così si possono far scattare le scadenze. I test sono 26: modello, controller e view.

## Struttura

```
it.unicam.hackhub
├── HackHubApp, Piattaforma   avvio della demo e collegamento dei componenti
├── model                      entità del dominio (Utente, Admin, Team, Hackathon, Invito, ...)
│   └── stato
│       └── invito             pattern State: stati dell'invito
├── repository                 interfacce di persistenza
│   └── memoria                implementazioni in memoria (InMemory...Repository)
├── controller                 controller GRASP dei casi d'uso
├── view                       presentazione a riga di comando
├── exception                  errori di dominio
└── util                       orologio, cifratura password, validazione
```

## Design pattern

| Pattern | Dove | Scopo |
|---|---|---|
| State | `Invito` + `StatoInvito` (InAttesa, Accettato, Rifiutato, Scaduto) | Accettazione e rifiuto sono possibili solo per un invito in attesa |
