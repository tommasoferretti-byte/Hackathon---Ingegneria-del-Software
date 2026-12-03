package it.unicam.hackhub;

import it.unicam.hackhub.controller.AccountController;
import it.unicam.hackhub.controller.HackathonController;
import it.unicam.hackhub.controller.TeamController;
import it.unicam.hackhub.model.Admin;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.InvitoRepository;
import it.unicam.hackhub.repository.TeamRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.repository.memoria.InMemoryHackathonRepository;
import it.unicam.hackhub.repository.memoria.InMemoryInvitoRepository;
import it.unicam.hackhub.repository.memoria.InMemoryTeamRepository;
import it.unicam.hackhub.repository.memoria.InMemoryUtenteRepository;
import it.unicam.hackhub.util.Cifratura;
import it.unicam.hackhub.view.AccountView;
import it.unicam.hackhub.view.AdminView;
import it.unicam.hackhub.view.HackathonView;
import it.unicam.hackhub.view.TeamView;

import java.io.PrintStream;

/**
 * Assembla l'applicazione: crea i repository in memoria, i controller e le view, collegandoli tra loro. Crea anche l'account dell'Admin.
 */
public class Piattaforma {

    public static final String EMAIL_ADMIN = "admin@hackhub.it";
    public static final String PASSWORD_ADMIN = "admin12345";

    private final UtenteRepository utenteRepository = new InMemoryUtenteRepository();
    private final TeamRepository teamRepository = new InMemoryTeamRepository();
    private final InvitoRepository invitoRepository = new InMemoryInvitoRepository();
    private final HackathonRepository hackathonRepository = new InMemoryHackathonRepository();

    private final Admin admin;
    private final AccountController accountController;
    private final TeamController teamController;
    private final HackathonController hackathonController;

    private final AccountView accountView;
    private final AdminView adminView;
    private final TeamView teamView;
    private final HackathonView hackathonView;

    public Piattaforma(PrintStream out) {
        admin = new Admin("Amministratore", "HackHub", "admin", EMAIL_ADMIN, Cifratura.hash(PASSWORD_ADMIN));
        utenteRepository.salva(admin);

        accountController = new AccountController(utenteRepository);
        teamController = new TeamController(teamRepository, invitoRepository, utenteRepository, hackathonRepository);
        hackathonController = new HackathonController(hackathonRepository, utenteRepository);

        accountView = new AccountView(accountController, out);
        adminView = new AdminView(accountController, out);
        teamView = new TeamView(teamController, out);
        hackathonView = new HackathonView(hackathonController, out);
    }

    public Admin admin() {
        return admin;
    }

    public AccountView account() {
        return accountView;
    }

    public AdminView amministrazione() {
        return adminView;
    }

    public TeamView team() {
        return teamView;
    }

    public HackathonView hackathon() {
        return hackathonView;
    }

    public AccountController accountController() {
        return accountController;
    }

    public TeamController teamController() {
        return teamController;
    }

    public HackathonController hackathonController() {
        return hackathonController;
    }
}
