package it.unicam.hackhub.web.dto;

import it.unicam.hackhub.model.DatiHackathon;
import it.unicam.hackhub.model.RuoloUtente;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Corpi JSON delle richieste HTTP. I vincoli Bean Validation sono un primo controllo di formato;
 * le regole di dominio restano nei controller e nelle entità.
 */
public final class Richieste {

    private Richieste() {
    }

    public record Registrazione(@NotBlank String nome, @NotBlank String cognome, @NotBlank String username,
                                @NotBlank String email, @NotBlank String password) {
    }

    public record Login(@NotBlank String email, @NotBlank String password) {
    }

    public record Profilo(@NotBlank String nome, @NotBlank String cognome, @NotBlank String username,
                          String passwordAttuale, String nuovaPassword) {
    }

    public record CambioRuolo(@NotNull RuoloUtente ruolo) {
    }

    public record NuovoHackathon(@NotBlank String nome, @NotBlank String regolamento,
                                 @NotNull LocalDateTime scadenzaIscrizioni, @NotNull LocalDate dataInizio,
                                 @NotNull LocalDate dataFine, @NotBlank String luogo, @PositiveOrZero double premio,
                                 @Min(1) int dimensioneMassimaTeam, @NotNull UUID idGiudice,
                                 @NotEmpty List<UUID> idMentori) {

        public DatiHackathon dati() {
            return new DatiHackathon(nome, regolamento, scadenzaIscrizioni, dataInizio, dataFine, luogo, premio,
                    dimensioneMassimaTeam);
        }
    }

    public record Riferimento(@NotNull UUID id) {
    }

    public record NuovoTeam(@NotBlank String nome, String descrizione) {
    }

    public record NuovoInvito(@NotBlank String emailDestinatario) {
    }

    public record DatiSottomissione(@NotBlank String titolo, @NotBlank String descrizione,
                                    @NotBlank String linkRepository) {
    }

    public record NuovaValutazione(@NotBlank String giudizio, int punteggio) {
    }

    public record NuovaRichiesta(@NotBlank String descrizione) {
    }

    public record NuovaCall(@NotNull LocalDateTime dataOra, @Min(1) int durataMinuti) {
    }

    public record NuovaSegnalazione(@NotNull UUID idTeam, @NotBlank String motivazione) {
    }

    public record DataSimulata(@NotNull LocalDateTime dataOra) {
    }
}
