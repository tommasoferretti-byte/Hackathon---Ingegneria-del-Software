package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.RichiestaSupporto;
import it.unicam.hackhub.model.StatoRichiesta;

import java.util.List;

public interface RichiestaSupportoRepository extends Repository<RichiestaSupporto> {

    List<RichiestaSupporto> findByHackathonAndStatoOrderByDataRichiesta(Hackathon hackathon, StatoRichiesta stato);

    /** Richieste ancora aperte dei team iscritti all'hackathon. */
    default List<RichiestaSupporto> trovaAperte(Hackathon hackathon) {
        return findByHackathonAndStatoOrderByDataRichiesta(hackathon, StatoRichiesta.APERTA);
    }
}
