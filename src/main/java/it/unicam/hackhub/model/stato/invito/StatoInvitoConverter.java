package it.unicam.hackhub.model.stato.invito;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Salva lo stato dell'invito come testo (IN_ATTESA, ACCETTATO, ...) e ricostruisce l'oggetto
 * del pattern State quando l'invito viene letto dal database.
 */
@Converter
public class StatoInvitoConverter implements AttributeConverter<StatoInvito, String> {

    @Override
    public String convertToDatabaseColumn(StatoInvito stato) {
        return stato == null ? null : stato.getNome();
    }

    @Override
    public StatoInvito convertToEntityAttribute(String nome) {
        if (nome == null) {
            return null;
        }
        return switch (nome) {
            case "IN_ATTESA" -> new InAttesaStato();
            case "ACCETTATO" -> new AccettatoStato();
            case "RIFIUTATO" -> new RifiutatoStato();
            case "SCADUTO" -> new ScadutoStato();
            default -> throw new IllegalArgumentException("Stato dell'invito sconosciuto: " + nome);
        };
    }
}
