package it.unicam.hackhub.web.dto;

import it.unicam.hackhub.model.Admin;
import it.unicam.hackhub.model.Call;
import it.unicam.hackhub.model.EsitoPagamento;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Pagamento;
import it.unicam.hackhub.model.RichiestaSupporto;
import it.unicam.hackhub.model.Segnalazione;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.StatoIscrizione;
import it.unicam.hackhub.model.StatoRichiesta;
import it.unicam.hackhub.model.StatoSegnalazione;
import it.unicam.hackhub.model.StatoTeam;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.model.Valutazione;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Rappresentazioni JSON restituite dalle API. Ogni record ha un metodo {@code da} che lo
 * costruisce dall'entità: le entità JPA non vengono mai serializzate direttamente, così si evitano
 * cicli tra le associazioni e si espongono solo le informazioni previste.
 */
public final class Risposte {

    private Risposte() {
    }

    /** Riferimento sintetico a un utente. */
    public record UtenteBreve(UUID id, String username) {
        public static UtenteBreve da(Utente u) {
            return u == null ? null : new UtenteBreve(u.getIdUtente(), u.getUsername());
        }
    }

    /** Riferimento sintetico a un team. */
    public record TeamBreve(UUID id, String nome) {
        public static TeamBreve da(Team t) {
            return t == null ? null : new TeamBreve(t.getIdTeam(), t.getNome());
        }
    }

    public record UtenteDto(UUID id, String username, String nome, String cognome, String email, String ruolo,
                            LocalDate dataRegistrazione, TeamBreve team) {
        public static UtenteDto da(Utente u) {
            String ruolo = u instanceof Admin ? "ADMIN" : u.getRuolo().name();
            return new UtenteDto(u.getIdUtente(), u.getUsername(), u.getNome(), u.getCognome(), u.getEmail(), ruolo,
                    u.getDataRegistrazione(), TeamBreve.da(u.getTeam()));
        }
    }

    public record SessioneDto(String token, UtenteDto utente) {
    }

    public record TeamDto(UUID id, String nome, String descrizione, StatoTeam stato, int maxMembri,
                          UtenteBreve leader, List<UtenteBreve> membri) {
        public static TeamDto da(Team t) {
            return new TeamDto(t.getIdTeam(), t.getNome(), t.getDescrizione(), t.getStato(), t.getMaxMembri(),
                    UtenteBreve.da(t.getLeader()), t.getMembri().stream().map(UtenteBreve::da).toList());
        }
    }

    public record InvitoDto(UUID id, TeamBreve team, UtenteBreve mittente, UtenteBreve destinatario, String stato,
                            LocalDateTime dataInvio, LocalDateTime dataScadenza) {
        public static InvitoDto da(Invito i) {
            return new InvitoDto(i.getIdInvito(), TeamBreve.da(i.getTeam()), UtenteBreve.da(i.getMittente()),
                    UtenteBreve.da(i.getDestinatario()), i.getStato().getNome(), i.getDataInvio(), i.getDataScadenza());
        }
    }

    /** Voce dell'elenco pubblico degli hackathon. */
    public record HackathonSintesi(UUID id, String nome, String stato, LocalDate dataInizio, LocalDate dataFine,
                                   String luogo) {
        public static HackathonSintesi da(Hackathon h) {
            return new HackathonSintesi(h.getIdHackathon(), h.getNome(), h.getStato().getNome(), h.getDataInizio(),
                    h.getDataFine(), h.getLuogo());
        }
    }

    /** Dettagli pubblici di un hackathon. */
    public record HackathonDettaglio(UUID id, String nome, String stato, String regolamento,
                                     LocalDateTime scadenzaIscrizioni, LocalDate dataInizio, LocalDate dataFine,
                                     String luogo, double premio, int dimensioneMassimaTeam,
                                     UtenteBreve organizzatore, UtenteBreve giudice, List<UtenteBreve> mentori,
                                     List<TeamBreve> teamIscritti, TeamBreve vincitore) {
        public static HackathonDettaglio da(Hackathon h) {
            return new HackathonDettaglio(h.getIdHackathon(), h.getNome(), h.getStato().getNome(), h.getRegolamento(),
                    h.getScadenzaIscrizioni(), h.getDataInizio(), h.getDataFine(), h.getLuogo(), h.getPremio(),
                    h.getDimensioneMassimaTeam(), UtenteBreve.da(h.getOrganizzatore()), UtenteBreve.da(h.getGiudice()),
                    h.getMentori().stream().map(UtenteBreve::da).toList(),
                    h.getIscrizioniConfermate().stream().map(i -> TeamBreve.da(i.getTeam())).toList(),
                    TeamBreve.da(h.getVincitore()));
        }
    }

    public record IscrizioneDto(UUID id, TeamBreve team, UUID idHackathon, StatoIscrizione stato,
                                LocalDateTime dataIscrizione) {
        public static IscrizioneDto da(Iscrizione i) {
            return new IscrizioneDto(i.getIdIscrizione(), TeamBreve.da(i.getTeam()), i.getHackathon().getIdHackathon(),
                    i.getStato(), i.getDataIscrizione());
        }
    }

    public record ValutazioneDto(UUID id, String giudizio, int punteggio, LocalDateTime dataValutazione,
                                 UtenteBreve giudice) {
        public static ValutazioneDto da(Valutazione v) {
            return v == null ? null : new ValutazioneDto(v.getIdValutazione(), v.getGiudizio(), v.getPunteggio(),
                    v.getDataValutazione(), UtenteBreve.da(v.getGiudice()));
        }
    }

    public record SottomissioneDto(UUID id, TeamBreve team, String titolo, String descrizione, String linkRepository,
                                   LocalDateTime dataInvio, LocalDateTime dataUltimaModifica,
                                   ValutazioneDto valutazione) {
        public static SottomissioneDto da(Sottomissione s) {
            return new SottomissioneDto(s.getIdSottomissione(), TeamBreve.da(s.getTeam()), s.getTitolo(),
                    s.getDescrizione(), s.getLinkRepository(), s.getDataInvio(), s.getDataUltimaModifica(),
                    ValutazioneDto.da(s.getValutazione()));
        }
    }

    public record CallDto(UUID id, LocalDateTime dataOra, int durataMinuti, String link) {
        public static CallDto da(Call c) {
            return c == null ? null : new CallDto(c.getIdCall(), c.getDataOra(), c.getDurataMinuti(), c.getLink());
        }
    }

    public record RichiestaDto(UUID id, TeamBreve team, String descrizione, StatoRichiesta stato,
                               LocalDateTime dataRichiesta, UtenteBreve mentore, CallDto call) {
        public static RichiestaDto da(RichiestaSupporto r) {
            return new RichiestaDto(r.getIdRichiesta(), TeamBreve.da(r.getTeam()), r.getDescrizione(), r.getStato(),
                    r.getDataRichiesta(), UtenteBreve.da(r.getMentore()), CallDto.da(r.getCall()));
        }
    }

    public record SegnalazioneDto(UUID id, TeamBreve team, UtenteBreve mentore, String motivazione,
                                  StatoSegnalazione stato, LocalDateTime dataSegnalazione) {
        public static SegnalazioneDto da(Segnalazione s) {
            return new SegnalazioneDto(s.getIdSegnalazione(), TeamBreve.da(s.getTeam()), UtenteBreve.da(s.getMentore()),
                    s.getMotivazione(), s.getStato(), s.getDataSegnalazione());
        }
    }

    public record PagamentoDto(UUID id, String iuv, double importo, LocalDateTime data, EsitoPagamento esito) {
        public static PagamentoDto da(Pagamento p) {
            return p == null ? null : new PagamentoDto(p.getIdPagamento(), p.getIuv(), p.getImporto(), p.getData(),
                    p.getEsito());
        }
    }

    /** Esito della proclamazione: hackathon concluso ed eventuale premio erogato. */
    public record ProclamazioneDto(HackathonDettaglio hackathon, PagamentoDto pagamento) {
    }

    public record Errore(int stato, String errore, String messaggio) {
    }
}
