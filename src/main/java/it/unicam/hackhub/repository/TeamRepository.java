package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Team;

import java.util.Optional;

public interface TeamRepository extends Repository<Team> {

    default Optional<Team> trovaPerNome(String nome) {
        return trovaTutti().stream().filter(t -> t.getNome().equalsIgnoreCase(nome)).findFirst();
    }
}
