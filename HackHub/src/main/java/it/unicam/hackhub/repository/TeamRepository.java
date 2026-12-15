package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.StatoTeam;
import it.unicam.hackhub.model.Team;

import java.util.Collection;
import java.util.List;

public interface TeamRepository extends Repository<Team> {

    boolean existsByNomeIgnoreCaseAndStatoNotIn(String nome, Collection<StatoTeam> stati);

    List<Team> findByStatoNotOrderByNome(StatoTeam stato);

    /** Vero se esiste un team non chiuso e non eliminato con lo stesso nome (senza distinzione tra maiuscole e minuscole). */
    default boolean esisteNome(String nome) {
        return existsByNomeIgnoreCaseAndStatoNotIn(nome, List.of(StatoTeam.CHIUSO, StatoTeam.ELIMINATO));
    }

    /**
     * Eliminazione logica: il team resta nel database con stato ELIMINATO, perché inviti e
     * iscrizioni passate vi fanno riferimento, ma non compare più negli elenchi.
     */
    default void elimina(Team team) {
        salva(team);
    }

    @Override
    default List<Team> trovaTutti() {
        return findByStatoNotOrderByNome(StatoTeam.ELIMINATO);
    }
}
