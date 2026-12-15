package it.unicam.hackhub.config;

import it.unicam.hackhub.integrazione.calendar.GoogleCalendarAPI;
import it.unicam.hackhub.integrazione.pagamento.PagoPAAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra come bean i servizi esterni simulati (gli Adaptee); gli adapter che li usano sono
 * componenti Spring e vengono iniettati nei controller attraverso le interfacce
 * {@code CalendarService} e {@code PagamentoService}.
 */
@Configuration
public class IntegrazioniConfig {

    @Bean
    public GoogleCalendarAPI googleCalendarAPI() {
        return new GoogleCalendarAPI();
    }

    @Bean
    public PagoPAAPI pagoPAAPI() {
        return new PagoPAAPI();
    }
}
