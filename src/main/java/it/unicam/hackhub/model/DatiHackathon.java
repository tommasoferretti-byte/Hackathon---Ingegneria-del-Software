package it.unicam.hackhub.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Dati inseriti dall'Organizzatore per creare un hackathon (oggetto di trasferimento dati).
 */
public record DatiHackathon(
        String nome,
        String regolamento,
        LocalDateTime scadenzaIscrizioni,
        LocalDate dataInizio,
        LocalDate dataFine,
        String luogo,
        double premio,
        int dimensioneMassimaTeam) {
}
