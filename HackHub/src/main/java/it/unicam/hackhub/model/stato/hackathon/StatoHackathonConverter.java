package it.unicam.hackhub.model.stato.hackathon;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Salva lo stato dell'hackathon come testo (IN_ISCRIZIONE, IN_CORSO, ...) e ricostruisce l'oggetto
 * del pattern State quando l'hackathon viene letto dal database.
 */
@Converter
public class StatoHackathonConverter implements AttributeConverter<StatoHackathon, String> {

    @Override
    public String convertToDatabaseColumn(StatoHackathon stato) {
        return stato == null ? null : stato.getNome();
    }

    @Override
    public StatoHackathon convertToEntityAttribute(String nome) {
        if (nome == null) {
            return null;
        }
        return switch (nome) {
            case "IN_ISCRIZIONE" -> new InIscrizioneStato();
            case "IN_CORSO" -> new InCorsoStato();
            case "IN_VALUTAZIONE" -> new InValutazioneStato();
            case "CONCLUSO" -> new ConclusoStato();
            default -> throw new IllegalArgumentException("Stato dell'hackathon sconosciuto: " + nome);
        };
    }
}
