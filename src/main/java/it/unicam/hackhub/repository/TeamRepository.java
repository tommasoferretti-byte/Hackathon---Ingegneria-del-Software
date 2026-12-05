package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.StatoTeam;
import it.unicam.hackhub.model.Team;

import java.util.Collection;
import java.util.List;

public interface TeamRepository extends Repository<Team> {

    boolean existsByNomeIgnoreCaseAndStatoNotIn(String nome, Collection<StatoTeam> stati);

    List<Team> findAllByOrderByNome();

    /** Vero se esiste un team non chiuso con lo stesso nome (senza distinzione tra maiuscole e minuscole). */
    default boolean esisteNome(String nome) {
        return existsByNomeIgnoreCaseAndStatoNotIn(nome, List.of(StatoTeam.CHIUSO));
    }

    @Override
    default List<Team> trovaTutti() {
        return findAllByOrderByNome();
    }
}
