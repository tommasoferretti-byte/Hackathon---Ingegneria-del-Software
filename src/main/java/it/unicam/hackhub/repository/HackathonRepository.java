package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Hackathon;

public interface HackathonRepository extends Repository<Hackathon> {

    void elimina(Hackathon hackathon);
}
