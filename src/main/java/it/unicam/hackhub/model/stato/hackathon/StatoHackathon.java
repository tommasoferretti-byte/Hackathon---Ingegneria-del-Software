package it.unicam.hackhub.model.stato.hackathon;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;

/**
 * Fase del ciclo di vita di un hackathon (pattern State). Ogni fase stabilisce se si possono
 * iscrivere team, se si accettano sottomissioni e a quali condizioni si passa alla fase successiva.
 */
public interface StatoHackathon {

    /** Vero se, in questa fase, il team può iscriversi all'hackathon. */
    boolean iscriviTeam(Hackathon hackathon, Team team);

    /** Vero se, in questa fase, i team possono inviare o modificare la sottomissione. */
    boolean accettaSottomissioni(Hackathon hackathon);

    /** Passa alla fase successiva oppure solleva un errore se le condizioni non sono soddisfatte. */
    void avanza(Hackathon hackathon);

    String getNome();
}
