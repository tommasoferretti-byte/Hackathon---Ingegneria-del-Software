package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Hackathon;

import java.util.List;

public interface HackathonRepository extends Repository<Hackathon> {

    List<Hackathon> findAllByOrderByDataInizioAscNomeAsc();

    default void elimina(Hackathon hackathon) {
        delete(hackathon);
    }

    @Override
    default List<Hackathon> trovaTutti() {
        return findAllByOrderByDataInizioAscNomeAsc();
    }
}
