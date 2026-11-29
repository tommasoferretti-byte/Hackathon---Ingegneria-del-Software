package it.unicam.hackhub.cli;

import it.unicam.hackhub.integrazione.calendar.CalendarService;
import it.unicam.hackhub.integrazione.calendar.GoogleCalendarAPI;
import it.unicam.hackhub.integrazione.calendar.GoogleCalendarAdapter;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.InvitoRepository;
import it.unicam.hackhub.repository.TeamRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.repository.memoria.HackathonRepositoryInMemoria;
import it.unicam.hackhub.repository.memoria.InvitoRepositoryInMemoria;
import it.unicam.hackhub.repository.memoria.TeamRepositoryInMemoria;
import it.unicam.hackhub.repository.memoria.UtenteRepositoryInMemoria;
import it.unicam.hackhub.service.AccountService;
import it.unicam.hackhub.service.HackathonService;
import it.unicam.hackhub.service.SottomissioneService;
import it.unicam.hackhub.service.SupportoService;
import it.unicam.hackhub.service.TeamService;

/**
 * Punto in cui vengono creati e collegati tutti i componenti dell'applicazione.
 * <p>
 * I servizi ricevono le dipendenze dal costruttore e conoscono solo interfacce (repository,
 * CalendarService): qui si sceglie quali implementazioni usare. In Spring Boot
 * questo compito sarà svolto dal container tramite dependency injection.
 */
public class Piattaforma {

    private final AccountService accountService;
    private final TeamService teamService;
    private final HackathonService hackathonService;
    private final SottomissioneService sottomissioneService;
    private final SupportoService supportoService;

    public Piattaforma() {
        this(new GoogleCalendarAdapter(new GoogleCalendarAPI()));
    }

    public Piattaforma(CalendarService calendarService) {
        UtenteRepository utenti = new UtenteRepositoryInMemoria();
        TeamRepository teams = new TeamRepositoryInMemoria();
        InvitoRepository inviti = new InvitoRepositoryInMemoria();
        HackathonRepository hackathons = new HackathonRepositoryInMemoria();

        this.accountService = new AccountService(utenti);
        this.teamService = new TeamService(teams, inviti, utenti);
        this.hackathonService = new HackathonService(hackathons);
        this.sottomissioneService = new SottomissioneService();
        this.supportoService = new SupportoService(calendarService);
    }

    public AccountService account() {
        return accountService;
    }

    public TeamService team() {
        return teamService;
    }

    public HackathonService hackathon() {
        return hackathonService;
    }

    public SottomissioneService sottomissioni() {
        return sottomissioneService;
    }

    public SupportoService supporto() {
        return supportoService;
    }
}
