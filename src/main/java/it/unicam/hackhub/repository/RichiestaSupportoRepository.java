package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.RichiestaSupporto;

import java.util.List;

public interface RichiestaSupportoRepository extends Repository<RichiestaSupporto> {

    /** Richieste ancora aperte dei team iscritti all'hackathon. */
    List<RichiestaSupporto> trovaAperte(Hackathon hackathon);
}
