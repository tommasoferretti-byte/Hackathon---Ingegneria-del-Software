package it.unicam.hackhub.config;

import it.unicam.hackhub.web.sicurezza.UtenteCorrenteResolver;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Registra il resolver che fornisce l'utente autenticato ai controller.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final UtenteCorrenteResolver utenteCorrenteResolver;

    public WebConfig(UtenteCorrenteResolver utenteCorrenteResolver) {
        this.utenteCorrenteResolver = utenteCorrenteResolver;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(utenteCorrenteResolver);
    }
}
