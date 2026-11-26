package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.util.Orologio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Gruppo di utenti guidato da un Team leader.
 * <p>
 * È l'unica classe che modifica l'appartenenza degli utenti (GRASP Information Expert): in questo
 * modo il vincolo "un utente appartiene a un solo team" è controllato in un unico punto.
 */
public class Team {

    private final UUID idTeam;
    private final String nome;
    private final String descrizione;
    private final LocalDate dataCreazione;
    private final int maxMembri;
    private StatoTeam stato;
    private final List<Utente> membri = new ArrayList<>();
    private Utente leader;
    private final List<Iscrizione> iscrizioni = new ArrayList<>();
    private final List<RichiestaSupporto> richieste = new ArrayList<>();

    public Team(String nome, String descrizione, Utente fondatore, int maxMembri) {
        this.idTeam = UUID.randomUUID();
        this.nome = nome;
        this.descrizione = descrizione;
        this.maxMembri = maxMembri;
        this.dataCreazione = Orologio.oggi();
        this.stato = StatoTeam.ATTIVO;
        aggiungiMembro(fondatore);
        this.leader = fondatore;
    }

    /** Aggiunge l'utente se è libero e se c'è ancora posto. */
    public void aggiungiMembro(Utente utente) {
        if (!utente.isLibero()) {
            throw new HackHubException("L'utente " + utente.getUsername() + " appartiene già a un team");
        }
        if (!verificaDisponibilitaPosti()) {
            throw new HackHubException("Il team " + nome + " ha raggiunto il numero massimo di membri");
        }
        membri.add(utente);
        utente.setTeam(this);
        aggiornaStato();
    }

    public void rimuoviMembro(Utente utente) {
        if (!membri.remove(utente)) {
            throw new HackHubException("L'utente non fa parte del team " + nome);
        }
        utente.setTeam(null);
        if (membri.isEmpty()) {
            leader = null;
            stato = StatoTeam.ELIMINATO;
        } else {
            aggiornaStato();
        }
    }

    /** Il Team leader cede il proprio ruolo a un altro membro (necessario prima di lasciare il team). */
    public void cediLeadership(Utente nuovoLeader) {
        if (!membri.contains(nuovoLeader)) {
            throw new HackHubException("Il nuovo Team leader deve essere un membro del team");
        }
        this.leader = nuovoLeader;
    }

    private void aggiornaStato() {
        stato = membri.size() >= maxMembri ? StatoTeam.COMPLETO : StatoTeam.ATTIVO;
    }

    public int contaMembri() {
        return membri.size();
    }

    public boolean verificaDisponibilitaPosti() {
        return membri.size() < maxMembri;
    }

    public boolean isLeader(Utente utente) {
        return leader != null && leader.equals(utente);
    }

    public boolean isMembro(Utente utente) {
        return membri.contains(utente);
    }

    public void aggiungiIscrizione(Iscrizione iscrizione) {
        iscrizioni.add(iscrizione);
    }

    /** Iscrizione confermata a un hackathon non ancora concluso, se esiste. */
    public Optional<Iscrizione> getIscrizioneAttiva() {
        return iscrizioni.stream()
                .filter(i -> i.getStato() == StatoIscrizione.CONFERMATA)
                .filter(i -> !i.getHackathon().isConcluso())
                .findFirst();
    }

    /** Vero se il team partecipa a un hackathon non concluso. */
    public boolean haIscrizioneAttiva() {
        return getIscrizioneAttiva().isPresent();
    }

    /** Vero se il team partecipa a un hackathon IN_CORSO. */
    public boolean isIscrittoAHackathonInCorso() {
        return getIscrizioneAttiva().map(i -> i.getHackathon().isInCorso()).orElse(false);
    }

    /** Vero se l'hackathon a cui partecipa il team è già iniziato (IN_CORSO o IN_VALUTAZIONE). */
    public boolean isImpegnatoInHackathon() {
        return getIscrizioneAttiva()
                .map(i -> i.getHackathon().isInCorso() || i.getHackathon().isInValutazione())
                .orElse(false);
    }

    public void aggiungiRichiesta(RichiestaSupporto richiesta) {
        richieste.add(richiesta);
    }

    /** Invia lo stesso messaggio a tutti i membri del team. */
    public void notificaMembri(String messaggio) {
        membri.forEach(m -> m.notifica(messaggio));
    }

    public UUID getIdTeam() {
        return idTeam;
    }

    public String getNome() {
        return nome;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public LocalDate getDataCreazione() {
        return dataCreazione;
    }

    public int getMaxMembri() {
        return maxMembri;
    }

    public StatoTeam getStato() {
        return stato;
    }

    public Utente getLeader() {
        return leader;
    }

    public List<Utente> getMembri() {
        return Collections.unmodifiableList(membri);
    }

    public List<Iscrizione> getIscrizioni() {
        return Collections.unmodifiableList(iscrizioni);
    }

    public List<RichiestaSupporto> getRichieste() {
        return Collections.unmodifiableList(richieste);
    }

    @Override
    public String toString() {
        return nome + " (" + membri.size() + "/" + maxMembri + " membri, " + stato + ")";
    }
}
