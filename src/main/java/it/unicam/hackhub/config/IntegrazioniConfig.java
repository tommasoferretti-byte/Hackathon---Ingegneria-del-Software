package it.unicam.hackhub.config;

import it.unicam.hackhub.integrazione.calendar.GoogleCalendarAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra come bean il servizio esterno simulato (l'Adaptee); l'adapter che lo usa è un
 * componente Spring e viene iniettato nel controller attraverso l'interfaccia {@code CalendarService}.
 */
@Configuration
public class IntegrazioniConfig {

    @Bean
    public GoogleCalendarAPI googleCalendarAPI() {
        return new GoogleCalendarAPI();
    }
}
