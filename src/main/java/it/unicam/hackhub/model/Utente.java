package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Cifratura;
import it.unicam.hackhub.util.Orologio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Persona registrata sulla piattaforma.
 * <p>
 * Il ruolo è la qualifica dell'account (assegnata dall'Admin); l'appartenenza a un team e gli
 * incarichi di staff sono associazioni, così lo stesso oggetto cambia situazione senza cambiare classe.
 */
public class Utente {

    private final UUID idUtente;
    private String username;
    private final String email;
    private final String passwordHash;
    private String nome;
    private String cognome;
    private final LocalDate dataRegistrazione;
    private RuoloUtente ruolo;
    private Team team;
    private final List<String> notifiche = new ArrayList<>();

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

    /** Vero se l'utente non appartiene a nessun team. */
    public boolean isLibero() {
        return team == null;
    }

    public boolean haRuolo(RuoloUtente ruolo) {
        return this.ruolo == ruolo;
    }

    public boolean verificaPassword(String password) {
        return password != null && passwordHash.equals(Cifratura.hash(password));
    }

    /** Registra un messaggio destinato all'utente (le notifiche previste dai casi d'uso). */
    public void notifica(String messaggio) {
        notifiche.add(messaggio);
    }

    public void aggiornaProfilo(String nome, String cognome, String username) {
        this.nome = nome;
        this.cognome = cognome;
        this.username = username;
    }

    /** Usato solo da {@link Team}, unico responsabile dell'appartenenza ai team. */
    void setTeam(Team team) {
        this.team = team;
    }

    public void setRuolo(RuoloUtente ruolo) {
        this.ruolo = ruolo;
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

    public Team getTeam() {
        return team;
    }

    public List<String> getNotifiche() {
        return Collections.unmodifiableList(notifiche);
    }

    @Override
    public String toString() {
        return nome + " " + cognome + " (@" + username + ", " + ruolo + ")";
    }
}
