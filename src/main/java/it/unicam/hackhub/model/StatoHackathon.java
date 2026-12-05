package it.unicam.hackhub.model;

/**
 * Fasi del ciclo di vita di un hackathon. Un nuovo hackathon parte IN_ISCRIZIONE.
 */
public enum StatoHackathon {
    IN_ISCRIZIONE,
    IN_CORSO,
    IN_VALUTAZIONE,
    CONCLUSO;

    public String getNome() {
        return name();
    }
}
