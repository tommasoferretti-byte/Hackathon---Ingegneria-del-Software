package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Hackathon;

import java.util.List;

public interface HackathonRepository extends Repository<Hackathon> {

    List<Hackathon> findAllByOrderByDataInizioAscNomeAsc();

    @Override
    default List<Hackathon> trovaTutti() {
        return findAllByOrderByDataInizioAscNomeAsc();
    }
}
