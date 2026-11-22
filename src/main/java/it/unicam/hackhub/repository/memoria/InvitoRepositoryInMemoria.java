package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.repository.InvitoRepository;

public class InvitoRepositoryInMemoria extends RepositoryInMemoria<Invito> implements InvitoRepository {

    public InvitoRepositoryInMemoria() {
        super(Invito::getIdInvito);
    }
}
