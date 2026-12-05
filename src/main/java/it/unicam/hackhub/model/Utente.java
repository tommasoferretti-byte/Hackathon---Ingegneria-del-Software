package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Cifratura;
import it.unicam.hackhub.util.Orologio;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Account registrato sulla piattaforma. Conosce il proprio ruolo e il team di cui fa parte
 * (GRASP Information Expert per le verifiche sul ruolo, sulla password e sull'appartenenza a un team).
 */
public class Utente {

    private final UUID idUtente;
    private String username;
    private final String email;
    private String passwordHash;
    private String nome;
    private String cognome;
    private final LocalDate dataRegistrazione;
    private RuoloUtente ruolo;
    private Team team;

    public Utente(String nome, String cognome, String username, String email, String passwordHash) {
        this.idUtente = UUID.randomUUID();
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
        return idUtente;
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
