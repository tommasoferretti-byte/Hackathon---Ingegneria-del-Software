package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Sottomissione;

import java.util.List;
import java.util.Optional;

public interface SottomissioneRepository extends Repository<Sottomissione> {

    Optional<Sottomissione> trovaPerIscrizione(Iscrizione iscrizione);

    /** Sottomissioni dei team con iscrizione confermata all'hackathon. */
    List<Sottomissione> trovaPerHackathon(Hackathon hackathon);
}
