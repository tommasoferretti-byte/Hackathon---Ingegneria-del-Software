package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.util.Orologio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Gruppo di utenti che partecipa agli hackathon. Il fondatore diventa membro e Team leader.
 * Il team gestisce i propri membri (GRASP Information Expert) e tiene traccia delle iscrizioni.
 */
@Entity
@Table(name = "team")
public class Team extends Entita {

    public static final int MAX_MEMBRI_PREDEFINITO = 5;

    @Column(nullable = false)
    private String nome;

    private String descrizione;
    private LocalDate dataCreazione;
    private int maxMembri;

    @Enumerated(EnumType.STRING)
    private StatoTeam stato;

    @OneToMany(mappedBy = "team")
    @OrderBy("username")
    private List<Utente> membri = new ArrayList<>();

    @ManyToOne
    private Utente leader;

    @OneToMany(mappedBy = "team")
    @OrderBy("dataIscrizione")
    private List<Iscrizione> iscrizioni = new ArrayList<>();

    protected Team() {
        // richiesto da JPA
    }

    public Team(String nome, String descrizione, Utente fondatore) {
        this(nome, descrizione, fondatore, MAX_MEMBRI_PREDEFINITO);
    }

    public Team(String nome, String descrizione, Utente fondatore, int maxMembri) {
        this.nome = nome;
        this.descrizione = descrizione;
        this.dataCreazione = Orologio.oggi();
        this.maxMembri = maxMembri;
        this.stato = StatoTeam.ATTIVO;
        this.leader = fondatore;
        aggiungiMembro(fondatore);
    }

    /** Aggiunge un membro: il team deve avere posti liberi e l'utente non deve far parte di altri team. */
    public void aggiungiMembro(Utente utente) {
        if (!haPostiLiberi()) {
            throw new HackHubException("Il team " + nome + " è al completo");
        }
        if (!utente.isLibero()) {
            throw new HackHubException("@" + utente.getUsername() + " fa già parte di un team");
        }
        membri.add(utente);
        utente.setTeam(this);
        if (membri.size() == maxMembri) {
            stato = StatoTeam.COMPLETO;
        }
    }

    /** Rimuove un membro; se esce il Team leader, il ruolo passa al membro più anziano rimasto. */
    public void rimuoviMembro(Utente utente) {
        if (!membri.remove(utente)) {
            throw new HackHubException("@" + utente.getUsername() + " non fa parte del team");
        }
        utente.setTeam(null);
        if (utente.equals(leader)) {
            leader = membri.isEmpty() ? null : membri.get(0);
        }
        if (stato == StatoTeam.COMPLETO) {
            stato = StatoTeam.ATTIVO;
        }
    }

    public boolean haPostiLiberi() {
        return (stato == StatoTeam.ATTIVO) && membri.size() < maxMembri;
    }

    public boolean isLeader(Utente utente) {
        return leader != null && leader.equals(utente);
    }

    public boolean isMembro(Utente utente) {
        return membri.contains(utente);
    }

    public boolean isVuoto() {
        return membri.isEmpty();
    }

    /** Il team senza membri viene chiuso. */
    public void chiudi() {
        stato = StatoTeam.CHIUSO;
    }

    public void aggiungiIscrizione(Iscrizione iscrizione) {
        iscrizioni.add(iscrizione);
    }

    /** Iscrizione confermata a un hackathon non ancora concluso, se presente. */
    public Optional<Iscrizione> getIscrizioneAttiva() {
        return iscrizioni.stream()
                .filter(i -> i.isConfermata() && !i.getHackathon().isConcluso())
                .findFirst();
    }

    public boolean haIscrizioneAttiva() {
        return getIscrizioneAttiva().isPresent();
    }

    /** Elimina il team: tutti i membri tornano liberi. */
    public void elimina() {
        for (Utente membro : membri) {
            membro.setTeam(null);
        }
        membri.clear();
        leader = null;
        stato = StatoTeam.ELIMINATO;
    }

    public int contaMembri() {
        return membri.size();
    }

    public List<Utente> getMembri() {
        return Collections.unmodifiableList(membri);
    }

    public UUID getIdTeam() {
        return getId();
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

    public List<Iscrizione> getIscrizioni() {
        return Collections.unmodifiableList(iscrizioni);
    }

    @Override
    public String toString() {
        return nome + " (" + membri.size() + "/" + maxMembri + " membri, " + stato + ", leader "
                + (leader == null ? "-" : "@" + leader.getUsername()) + ")";
    }
}
