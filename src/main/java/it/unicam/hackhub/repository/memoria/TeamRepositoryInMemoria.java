package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.repository.TeamRepository;

public class TeamRepositoryInMemoria extends RepositoryInMemoria<Team> implements TeamRepository {

    public TeamRepositoryInMemoria() {
        super(Team::getIdTeam);
    }
}
