package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.stato.invito.AccettatoStato;
import it.unicam.hackhub.model.stato.invito.InAttesaStato;
import it.unicam.hackhub.model.stato.invito.RifiutatoStato;
import it.unicam.hackhub.model.stato.invito.ScadutoStato;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifica le transizioni del pattern State applicato all'invito.
 */
class InvitoStateTest extends ModelloTestSupport {

    private Invito nuovoInvito(Utente destinatario) {
        Utente alice = utente("alice");
        Team team = new Team("Alfa", "desc", alice, 3);
        return new Invito(alice, destinatario, team);
    }

    @Test
    void unNuovoInvitoEInAttesa() {
        assertInstanceOf(InAttesaStato.class, nuovoInvito(utente("bruno")).getStato());
    }

    @Test
    void accettareAggiungeIlDestinatarioAlTeam() {
        Utente bruno = utente("bruno");
        Invito invito = nuovoInvito(bruno);

        invito.accetta();

        assertInstanceOf(AccettatoStato.class, invito.getStato());
        assertSame(invito.getTeam(), bruno.getTeam());
    }

    @Test
    void unInvitoRifiutatoNonPuoEssereAccettato() {
        Utente bruno = utente("bruno");
        Invito invito = nuovoInvito(bruno);

        invito.rifiuta();

        assertInstanceOf(RifiutatoStato.class, invito.getStato());
        assertThrows(HackHubException.class, invito::accetta);
        assertTrue(bruno.isLibero());
    }

    @Test
    void unInvitoScadutoPassaAScadutoQuandoSiProvaAdAccettarlo() {
        Utente bruno = utente("bruno");
        Invito invito = nuovoInvito(bruno);
        vaiA(INIZIO_TEST.plusDays(Invito.GIORNI_VALIDITA + 1));

        assertThrows(HackHubException.class, invito::accetta);
        assertInstanceOf(ScadutoStato.class, invito.getStato());
        assertTrue(bruno.isLibero());
    }
}
