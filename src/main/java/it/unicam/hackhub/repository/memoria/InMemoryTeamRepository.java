package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.StatoTeam;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.repository.TeamRepository;

public class InMemoryTeamRepository extends InMemoryRepository<Team> implements TeamRepository {

    public InMemoryTeamRepository() {
        super(Team::getIdTeam);
    }

    @Override
    public boolean esisteNome(String nome) {
        return dati.values().stream()
                .anyMatch(t -> t.getStato() != StatoTeam.CHIUSO && t.getNome().equalsIgnoreCase(nome));
    }

    @Override
    public void elimina(Team team) {
        rimuovi(team);
    }
}
