# HackHub — Iterazione 1 (Java)

Piattaforma per la gestione di hackathon, sviluppata per il corso di Ingegneria del Software
(Università di Camerino). Questa versione implementa i casi d'uso dell'**iterazione 1** del modello
UML, con un'applicazione Java e uno strato di presentazione a riga di comando.

## Casi d'uso dell'iterazione

- Registrazione
- Login
- Gestisce il proprio profilo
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
│       └── invito             pattern State: stati dell'invito
├── repository                 interfacce di persistenza
│   └── memoria                implementazioni in memoria
├── service                    controller GRASP dei casi d'uso
├── exception                  errori di dominio
├── util                       orologio, cifratura password, validazione
└── cli                        presentazione a riga di comando
```

## Design pattern

| Pattern | Dove | Scopo |
|---|---|---|
| State | `Invito` + `StatoInvito` (InAttesa, Accettato, Rifiutato, Scaduto) | Accettazione e rifiuto sono possibili solo per un invito in attesa |
