package it.unicam.hackhub.view;

import it.unicam.hackhub.controller.HackathonController;
import it.unicam.hackhub.model.DatiHackathon;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Utente;

import java.io.PrintStream;
import java.util.List;
import java.util.UUID;

/**
 * View del caso d'uso Crea hackathon.
 */
public class HackathonView extends View {

    private final HackathonController controller;

    public HackathonView(HackathonController controller, PrintStream out) {
        super(out);
        this.controller = controller;
    }

    public Hackathon creaHackathon(Utente organizzatore, DatiHackathon dati, UUID idGiudice, List<UUID> idMentori) {
        return esegui(() -> controller.creaHackathon(organizzatore, dati, idGiudice, idMentori), "hackathon creato");
    }
}
