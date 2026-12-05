package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Team;

public interface TeamRepository extends Repository<Team> {

    /** Vero se esiste un team non chiuso con lo stesso nome (senza distinzione tra maiuscole e minuscole). */
    boolean esisteNome(String nome);

    void elimina(Team team);
}
