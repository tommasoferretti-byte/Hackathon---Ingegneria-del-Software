package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Sottomissione;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SottomissioneRepository extends Repository<Sottomissione> {

    Optional<Sottomissione> findByIscrizione(Iscrizione iscrizione);

    @Query("select s from Sottomissione s where s.iscrizione.hackathon = :hackathon"
            + " and s.iscrizione.stato = it.unicam.hackhub.model.StatoIscrizione.CONFERMATA order by s.dataInvio")
    List<Sottomissione> confermatePerHackathon(@Param("hackathon") Hackathon hackathon);

    default Optional<Sottomissione> trovaPerIscrizione(Iscrizione iscrizione) {
        return findByIscrizione(iscrizione);
    }

    /** Sottomissioni dei team con iscrizione confermata all'hackathon. */
    default List<Sottomissione> trovaPerHackathon(Hackathon hackathon) {
        return confermatePerHackathon(hackathon);
    }
}
