package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.RichiestaSupporto;
import it.unicam.hackhub.repository.RichiestaSupportoRepository;

import java.util.List;

public class InMemoryRichiestaSupportoRepository extends InMemoryRepository<RichiestaSupporto>
        implements RichiestaSupportoRepository {

    public InMemoryRichiestaSupportoRepository() {
        super(RichiestaSupporto::getIdRichiesta);
    }

    @Override
    public List<RichiestaSupporto> trovaAperte(Hackathon hackathon) {
        return dati.values().stream()
                .filter(r -> r.getHackathon().equals(hackathon) && r.isAperta())
                .toList();
    }
}
