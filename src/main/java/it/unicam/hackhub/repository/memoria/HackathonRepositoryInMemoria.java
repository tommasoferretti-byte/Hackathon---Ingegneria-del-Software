package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.repository.HackathonRepository;

public class HackathonRepositoryInMemoria extends RepositoryInMemoria<Hackathon> implements HackathonRepository {

    public HackathonRepositoryInMemoria() {
        super(Hackathon::getIdHackathon);
    }
}
