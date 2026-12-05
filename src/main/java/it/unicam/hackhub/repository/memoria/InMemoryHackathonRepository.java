package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.repository.HackathonRepository;

public class InMemoryHackathonRepository extends InMemoryRepository<Hackathon> implements HackathonRepository {

    public InMemoryHackathonRepository() {
        super(Hackathon::getIdHackathon);
    }

    @Override
    public void elimina(Hackathon hackathon) {
        rimuovi(hackathon);
    }
}
