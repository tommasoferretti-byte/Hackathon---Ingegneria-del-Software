package it.unicam.hackhub.model.stato.hackathon;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;

/**
 * Interfaccia State del pattern State applicato all'hackathon.
 * <p>
 * Ogni stato concreto decide quali operazioni sono consentite nella propria fase e qual è lo
 * stato successivo. Aggiungere una nuova fase richiede una nuova classe, senza modificare
 * {@link Hackathon} (principio Open-Closed).
 */
public interface StatoHackathon {

    Iscrizione iscriviTeam(Hackathon hackathon, Team team);

    Sottomissione inviaSottomissione(Hackathon hackathon, Iscrizione iscrizione,
                                     String titolo, String descrizione, String link);

    void avanza(Hackathon hackathon);

    String getNome();
}
