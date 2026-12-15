package it.unicam.hackhub.controller;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.exception.RisorsaNonTrovataException;
import it.unicam.hackhub.integrazione.pagamento.PagamentoService;
import it.unicam.hackhub.model.DatiHackathon;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Pagamento;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.SottomissioneRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.util.Validazione;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Controller (GRASP) dei casi d'uso sugli hackathon: Crea hackathon, Visualizza elenco e dettagli,
 * Aggiunge mentore, Gestisce stato Hackathon, Proclama team vincitore (con Eroga premio) ed
 * Elimina Hackathon.
 */
@Service
@Transactional
public class HackathonController {

    private final HackathonRepository hackathonRepository;
    private final UtenteRepository utenteRepository;
    private final SottomissioneRepository sottomissioneRepository;
    private final PagamentoService pagamentoService;

    public HackathonController(HackathonRepository hackathonRepository, UtenteRepository utenteRepository,
                               SottomissioneRepository sottomissioneRepository, PagamentoService pagamentoService) {
        this.hackathonRepository = hackathonRepository;
        this.utenteRepository = utenteRepository;
        this.sottomissioneRepository = sottomissioneRepository;
        this.pagamentoService = pagamentoService;
    }

    /** Caso d'uso Crea hackathon: l'organizzatore indica i dati, il giudice e almeno un mentore. */
    public Hackathon creaHackathon(Utente organizzatore, DatiHackathon dati, UUID idGiudice, List<UUID> idMentori) {
        if (!organizzatore.haRuolo(RuoloUtente.ORGANIZZATORE)) {
            throw new AccessoNegatoException("Solo un organizzatore può creare un hackathon");
        }
        validaDati(dati);
        Utente giudice = trovaUtente(idGiudice);
        if (!giudice.haRuolo(RuoloUtente.GIUDICE)) {
            throw new HackHubException("@" + giudice.getUsername() + " non ha il ruolo GIUDICE");
        }
        if (idMentori == null || idMentori.isEmpty()) {
            throw new HackHubException("Occorre indicare almeno un mentore");
        }
        List<Utente> mentori = new ArrayList<>();
        for (UUID idMentore : idMentori.stream().distinct().toList()) {
            Utente mentore = trovaUtente(idMentore);
            if (!mentore.haRuolo(RuoloUtente.MENTORE)) {
                throw new HackHubException("@" + mentore.getUsername() + " non ha il ruolo MENTORE");
            }
            mentori.add(mentore);
        }
        Hackathon hackathon = new Hackathon(dati, organizzatore);
        hackathon.assegnaStaff(giudice, mentori);
        return hackathonRepository.salva(hackathon);
    }

    /** Caso d'uso Visualizza elenco e dettagli hackathon: accessibile anche ai visitatori. */
    public List<Hackathon> getElenco() {
        return hackathonRepository.trovaTutti();
    }

    public Hackathon getDettagli(UUID idHackathon) {
        return trovaHackathon(idHackathon);
    }

    /** Caso d'uso Aggiunge mentore. */
    public Hackathon aggiungiMentore(Utente organizzatore, UUID idHackathon, UUID idMentore) {
        Hackathon hackathon = trovaHackathon(idHackathon);
        richiediOrganizzatore(organizzatore, hackathon);
        Utente mentore = trovaUtente(idMentore);
        if (!mentore.haRuolo(RuoloUtente.MENTORE)) {
            throw new HackHubException("@" + mentore.getUsername() + " non ha il ruolo MENTORE");
        }
        hackathon.aggiungiMentore(mentore);
        return hackathonRepository.salva(hackathon);
    }

    /** Caso d'uso Gestisce stato Hackathon: le condizioni di passaggio sono verificate dallo stato corrente. */
    public Hackathon avanzaStato(Utente organizzatore, UUID idHackathon) {
        Hackathon hackathon = trovaHackathon(idHackathon);
        richiediOrganizzatore(organizzatore, hackathon);
        hackathon.avanzaStato();
        return hackathonRepository.salva(hackathon);
    }

    /**
     * Caso d'uso Proclama team vincitore: possibile quando tutte le sottomissioni sono valutate.
     * Include Eroga premio: il premio viene versato al Team leader tramite il Sistema di Pagamento;
     * se il pagamento va a buon fine l'hackathon si conclude. Senza premio non c'è alcun pagamento
     * e il metodo restituisce {@code null}.
     */
    public Pagamento proclamaVincitore(Utente organizzatore, UUID idHackathon, UUID idTeam) {
        Hackathon hackathon = trovaHackathon(idHackathon);
        richiediOrganizzatore(organizzatore, hackathon);
        if (!hackathon.isInValutazione()) {
            throw new HackHubException("Proclamazione non possibile: l'hackathon non è in valutazione");
        }
        List<Sottomissione> sottomissioni = sottomissioneRepository.trovaPerHackathon(hackathon);
        if (sottomissioni.isEmpty() || !sottomissioni.stream().allMatch(Sottomissione::isValutata)) {
            throw new HackHubException("Proclamazione non possibile: non tutte le sottomissioni sono valutate");
        }
        Team vincitore = hackathon.getIscrizioniConfermate().stream()
                .map(Iscrizione::getTeam)
                .filter(t -> t.getIdTeam().equals(idTeam))
                .findFirst()
                .orElseThrow(() -> new HackHubException("Il team indicato non partecipa all'hackathon"));
        hackathon.setVincitore(vincitore);
        if (hackathon.getPremio() <= 0) {
            hackathon.avanzaStato();
            hackathonRepository.salva(hackathon);
            return null;
        }
        Pagamento pagamento = pagamentoService.erogaPremio(vincitore.getLeader(), hackathon.getPremio());
        hackathon.setPagamento(pagamento);
        if (!pagamento.isEseguito()) {
            hackathon.setVincitore(null);
            hackathonRepository.salva(hackathon);
            throw new HackHubException("Pagamento rifiutato: premio non erogato (IUV " + pagamento.getIuv() + ")");
        }
        hackathon.avanzaStato();
        hackathonRepository.salva(hackathon);
        return pagamento;
    }

    /**
     * Caso d'uso Elimina Hackathon: l'organizzatore elimina un hackathon non ancora iniziato;
     * le iscrizioni dei team vengono annullate.
     */
    public void eliminaHackathon(Utente organizzatore, UUID idHackathon) {
        Hackathon hackathon = trovaHackathon(idHackathon);
        richiediOrganizzatore(organizzatore, hackathon);
        if (!hackathon.isEliminabile()) {
            throw new HackHubException("Impossibile eliminare l'hackathon: è già iniziato");
        }
        hackathon.elimina();
        hackathonRepository.elimina(hackathon);
    }

    void validaDati(DatiHackathon dati) {
        if (dati == null) {
            throw new HackHubException("Dati dell'hackathon mancanti");
        }
        Validazione.richiesto(dati.nome(), "nome");
        Validazione.richiesto(dati.regolamento(), "regolamento");
        Validazione.richiesto(dati.luogo(), "luogo");
        if (dati.scadenzaIscrizioni() == null || dati.dataInizio() == null || dati.dataFine() == null) {
            throw new HackHubException("Le date dell'hackathon sono obbligatorie");
        }
        if (!dati.scadenzaIscrizioni().toLocalDate().isBefore(dati.dataInizio())
                || dati.dataFine().isBefore(dati.dataInizio())) {
            throw new HackHubException("Date non coerenti: la scadenza delle iscrizioni deve precedere l'inizio "
                    + "e la fine non può precedere l'inizio");
        }
        if (dati.premio() < 0) {
            throw new HackHubException("Il premio non può essere negativo");
        }
        if (dati.dimensioneMassimaTeam() < 1) {
            throw new HackHubException("La dimensione massima del team deve essere almeno 1");
        }
    }

    private Hackathon trovaHackathon(UUID idHackathon) {
        return hackathonRepository.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato"));
    }

    private Utente trovaUtente(UUID idUtente) {
        return utenteRepository.trovaPerId(idUtente)
                .orElseThrow(() -> new RisorsaNonTrovataException("Utente non trovato"));
    }

    private static void richiediOrganizzatore(Utente utente, Hackathon hackathon) {
        if (!hackathon.isOrganizzatore(utente)) {
            throw new AccessoNegatoException("Operazione non consentita: solo l'organizzatore dell'hackathon");
        }
    }
}
