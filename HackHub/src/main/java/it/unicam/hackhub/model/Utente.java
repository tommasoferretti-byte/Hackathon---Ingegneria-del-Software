package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Cifratura;
import it.unicam.hackhub.util.Orologio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Account registrato sulla piattaforma. Conosce il proprio ruolo e il team di cui fa parte
 * (GRASP Information Expert per le verifiche sul ruolo, sulla password e sull'appartenenza a un team).
 */
@Entity
@Table(name = "utenti")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public class Utente extends Entita {

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    private String nome;
    private String cognome;
    private LocalDate dataRegistrazione;

    @Enumerated(EnumType.STRING)
    private RuoloUtente ruolo;

    @ManyToOne
    @JoinColumn(name = "team_id")
    private Team team;

    protected Utente() {
        // richiesto da JPA
    }

    public Utente(String nome, String cognome, String username, String email, String passwordHash) {
        this.nome = nome;
        this.cognome = cognome;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.dataRegistrazione = Orologio.oggi();
        this.ruolo = RuoloUtente.UTENTE;
    }

    /** Vero se l'utente non appartiene ad alcun team. */
    public boolean isLibero() {
        return team == null;
    }

    public boolean haRuolo(RuoloUtente ruolo) {
        return this.ruolo == ruolo;
    }

    public boolean verificaPassword(String password) {
        return password != null && passwordHash.equals(Cifratura.hash(password));
    }

    public void aggiornaProfilo(String nome, String cognome, String username) {
        this.nome = nome;
        this.cognome = cognome;
        this.username = username;
    }

    /** Riceve la password già cifrata dal controller. */
    public void setPassword(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setRuolo(RuoloUtente ruolo) {
        this.ruolo = ruolo;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public Team getTeam() {
        return team;
    }

    public UUID getIdUtente() {
        return getId();
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    public LocalDate getDataRegistrazione() {
        return dataRegistrazione;
    }

    public RuoloUtente getRuolo() {
        return ruolo;
    }

    @Override
    public String toString() {
        return "@" + username + " (" + nome + " " + cognome + ", " + ruolo + ")";
    }
}
