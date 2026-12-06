package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.stato.hackathon.ConclusoStato;
import it.unicam.hackhub.model.stato.hackathon.InCorsoStato;
import it.unicam.hackhub.model.stato.hackathon.InIscrizioneStato;
import it.unicam.hackhub.model.stato.hackathon.InValutazioneStato;
import it.unicam.hackhub.model.stato.hackathon.StatoHackathon;
import it.unicam.hackhub.model.stato.hackathon.StatoHackathonConverter;
import it.unicam.hackhub.util.Orologio;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Evento organizzato sulla piattaforma, con regolamento, date, luogo, premio e staff.
 * <p>
 * Contesto del pattern State: il ciclo di vita (IN_ISCRIZIONE, IN_CORSO, IN_VALUTAZIONE, CONCLUSO)
 * è gestito da un oggetto {@link StatoHackathon}, a cui sono delegati l'iscrizione dei team,
 * l'apertura delle sottomissioni e il passaggio di stato. Lo stato è salvato come testo grazie a
 * {@link StatoHackathonConverter}.
 */
@Entity
@Table(name = "hackathon")
public class Hackathon extends Entita {

    @Column(nullable = false)
    private String nome;

    @Column(length = 4000)
    private String regolamento;

    private LocalDateTime scadenzaIscrizioni;
    private LocalDate dataInizio;
    private LocalDate dataFine;
    private String luogo;
    private double premio;
    private int dimensioneMassimaTeam;

    @Convert(converter = StatoHackathonConverter.class)
    private StatoHackathon stato;

    @ManyToOne(optional = false)
    private Utente organizzatore;

    @ManyToOne
    private Utente giudice;

    @ManyToMany
    @JoinTable(name = "hackathon_mentori")
    @OrderColumn(name = "ordine")
    private List<Utente> mentori = new ArrayList<>();

    @OneToMany(mappedBy = "hackathon", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    @OrderBy("dataIscrizione")
    private List<Iscrizione> iscrizioni = new ArrayList<>();

    @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    @JoinColumn(name = "hackathon_id")
    @OrderBy("dataSegnalazione")
    private List<Segnalazione> segnalazioni = new ArrayList<>();

    @ManyToOne
    private Team vincitore;

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    private Pagamento pagamento;

    protected Hackathon() {
        // richiesto da JPA
    }

    public Hackathon(DatiHackathon dati, Utente organizzatore) {
        this.nome = dati.nome();
        this.regolamento = dati.regolamento();
        this.scadenzaIscrizioni = dati.scadenzaIscrizioni();
        this.dataInizio = dati.dataInizio();
        this.dataFine = dati.dataFine();
        this.luogo = dati.luogo();
        this.premio = dati.premio();
        this.dimensioneMassimaTeam = dati.dimensioneMassimaTeam();
        this.organizzatore = organizzatore;
        this.stato = new InIscrizioneStato();
    }

    // ---------------------------------------------------------------- staff

    public void assegnaStaff(Utente giudice, List<Utente> mentori) {
        this.giudice = Objects.requireNonNull(giudice);
        this.mentori.clear();
        this.mentori.addAll(mentori);
    }

    public void aggiungiMentore(Utente mentore) {
        if (isConcluso()) {
            throw new HackHubException("L'hackathon è concluso");
        }
        if (mentori.contains(mentore)) {
            throw new HackHubException("@" + mentore.getUsername() + " è già mentore dell'hackathon");
        }
        mentori.add(mentore);
    }

    public boolean isOrganizzatore(Utente utente) {
        return organizzatore.equals(utente);
    }

    public boolean isGiudice(Utente utente) {
        return giudice != null && giudice.equals(utente);
    }

    public boolean isMentore(Utente utente) {
        return mentori.contains(utente);
    }

    /** Vero se l'utente è organizzatore, giudice o mentore di questo hackathon. */
    public boolean isStaff(Utente utente) {
        return isOrganizzatore(utente) || isGiudice(utente) || isMentore(utente);
    }

    // ---------------------------------------------------------------- iscrizioni (delegate allo stato)

    /**
     * Iscrive un team: la fase corrente stabilisce se l'iscrizione è consentita, poi si verifica la
     * dimensione del team. L'hackathon crea l'iscrizione perché ne registra l'elenco (GRASP Creator).
     */
    public Iscrizione iscriviTeam(Team team) {
        if (!stato.iscriviTeam(this, team)) {
            throw new HackHubException("Iscrizione non possibile: iscrizioni chiuse, team già iscritto "
                    + "o impegnato in un altro hackathon");
        }
        if (!verificaDimensioneTeam(team)) {
            throw new HackHubException("Iscrizione non possibile: il team supera la dimensione massima ("
                    + dimensioneMassimaTeam + " membri)");
        }
        Iscrizione iscrizione = new Iscrizione(team, this);
        aggiungiIscrizione(iscrizione);
        team.aggiungiIscrizione(iscrizione);
        return iscrizione;
    }

    /** Vero se la scadenza delle iscrizioni non è ancora trascorsa. */
    public boolean verificaScadenzaIscrizioni() {
        return !Orologio.adesso().isAfter(scadenzaIscrizioni);
    }

    public boolean verificaDimensioneTeam(Team team) {
        return team.contaMembri() <= dimensioneMassimaTeam;
    }

    public void aggiungiIscrizione(Iscrizione iscrizione) {
        iscrizioni.add(iscrizione);
    }

    public boolean isIscritto(Team team) {
        return iscrizioni.stream().anyMatch(i -> i.getTeam().equals(team));
    }

    /** Iscrizione del team a questo hackathon. */
    public Iscrizione getIscrizione(Team team) {
        return iscrizioni.stream()
                .filter(i -> i.getTeam().equals(team))
                .findFirst()
                .orElseThrow(() -> new HackHubException("Il team " + team.getNome() + " non è iscritto all'hackathon"));
    }

    public List<Iscrizione> getIscrizioniConfermate() {
        return iscrizioni.stream().filter(Iscrizione::isConfermata).toList();
    }

    // ---------------------------------------------------------------- ciclo di vita

    public void avanzaStato() {
        stato.avanza(this);
    }

    /** Usato dagli stati concreti per effettuare la transizione. */
    public void setStato(StatoHackathon stato) {
        this.stato = stato;
    }

    /** Vero se i team possono inviare o modificare la sottomissione. */
    public boolean isSottomissioneAperta() {
        return stato.accettaSottomissioni(this);
    }

    public boolean isInIscrizione() {
        return stato instanceof InIscrizioneStato;
    }

    public boolean isInCorso() {
        return stato instanceof InCorsoStato;
    }

    public boolean isInValutazione() {
        return stato instanceof InValutazioneStato;
    }

    public boolean isConcluso() {
        return stato instanceof ConclusoStato;
    }

    // ---------------------------------------------------------------- segnalazioni

    public void aggiungiSegnalazione(Segnalazione segnalazione) {
        segnalazioni.add(segnalazione);
    }

    public Segnalazione getSegnalazione(UUID idSegnalazione) {
        return segnalazioni.stream()
                .filter(s -> s.getIdSegnalazione().equals(idSegnalazione))
                .findFirst()
                .orElseThrow(() -> new HackHubException("Segnalazione non trovata"));
    }

    public List<Segnalazione> getSegnalazioni() {
        return Collections.unmodifiableList(segnalazioni);
    }

    // ---------------------------------------------------------------- vincitore ed eliminazione

    public void setVincitore(Team vincitore) {
        this.vincitore = vincitore;
    }

    public void setPagamento(Pagamento pagamento) {
        this.pagamento = pagamento;
    }

    /** Un hackathon si può eliminare solo prima che inizi. */
    public boolean isEliminabile() {
        return isInIscrizione();
    }

    /** Annulla le iscrizioni dei team: l'hackathon non si svolgerà. */
    public void elimina() {
        iscrizioni.forEach(Iscrizione::annulla);
    }

    // ---------------------------------------------------------------- getter

    public UUID getIdHackathon() {
        return getId();
    }

    public String getNome() {
        return nome;
    }

    public String getRegolamento() {
        return regolamento;
    }

    public LocalDateTime getScadenzaIscrizioni() {
        return scadenzaIscrizioni;
    }

    public LocalDate getDataInizio() {
        return dataInizio;
    }

    public LocalDate getDataFine() {
        return dataFine;
    }

    public String getLuogo() {
        return luogo;
    }

    public double getPremio() {
        return premio;
    }

    public int getDimensioneMassimaTeam() {
        return dimensioneMassimaTeam;
    }

    public StatoHackathon getStato() {
        return stato;
    }

    public Utente getOrganizzatore() {
        return organizzatore;
    }

    public Utente getGiudice() {
        return giudice;
    }

    public List<Utente> getMentori() {
        return Collections.unmodifiableList(mentori);
    }

    public List<Iscrizione> getIscrizioni() {
        return Collections.unmodifiableList(iscrizioni);
    }

    public Team getVincitore() {
        return vincitore;
    }

    public Pagamento getPagamento() {
        return pagamento;
    }

    @Override
    public String toString() {
        return nome + " [" + stato.getNome() + "] - " + luogo + ", " + dataInizio + " / " + dataFine
                + ", premio " + String.format("%.2f", premio) + " EUR";
    }
}
