package it.unicam.hackhub.web.sicurezza;

import it.unicam.hackhub.exception.NonAutenticatoException;
import it.unicam.hackhub.model.Utente;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Ricava l'utente autenticato dal token presente nell'intestazione {@code Authorization}
 * e lo passa ai parametri annotati con {@link UtenteCorrente}.
 */
@Component
public class UtenteCorrenteResolver implements HandlerMethodArgumentResolver {

    private static final String PREFISSO = "Bearer ";

    private final SessioneService sessioni;

    public UtenteCorrenteResolver(SessioneService sessioni) {
        this.sessioni = sessioni;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(UtenteCorrente.class) && Utente.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        return sessioni.utenteDa(token(webRequest.getHeader(HttpHeaders.AUTHORIZATION)))
                .orElseThrow(() -> new NonAutenticatoException("Operazione riservata agli utenti autenticati: effettuare il login"));
    }

    /** Estrae il token dall'intestazione, oppure null se assente. */
    public static String token(String intestazione) {
        if (intestazione == null || !intestazione.startsWith(PREFISSO)) {
            return null;
        }
        return intestazione.substring(PREFISSO.length()).trim();
    }
}
