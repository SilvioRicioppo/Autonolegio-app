package com.security;

import com.entities.Utente;
import com.repository.UtenteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.support.exception.BusinessException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Crea l'utente locale al primo accesso (Just-In-Time provisioning) partendo dai claim del token.
 * Gira in una transazione SEPARATA: se due richieste parallele provano a creare lo stesso utente,
 * la violazione di unicità rolla indietro solo questa transazione e il chiamante può rileggere.
 */
@Service
@RequiredArgsConstructor
public class UtenteProvisioningService {

    private final UtenteRepository utenteRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void provision(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new BusinessException(
                    "Il token non contiene l'email: verifica che lo scope 'email' sia attivo nel client Keycloak");
        }
        if (utenteRepository.findByEmail(email).contains(email)) {
            throw new BusinessException("Esiste già un utente con questa email associato a un'altra identità");
        }

        Utente utente = Utente.builder()
                .keycloakId(jwt.getSubject())
                .email(truncate(email, 100))
                .nome(truncate(firstNonBlank(jwt.getClaimAsString("given_name"),
                        jwt.getClaimAsString("preferred_username"), "N/D"), 50))
                .cognome(truncate(firstNonBlank(jwt.getClaimAsString("family_name"), "N/D"), 50))
                .telefono(truncate(jwt.getClaimAsString("phone_number"), 20))
                .dataNascita(parseDate(jwt.getClaimAsString("birthdate")))
                .build();

        utenteRepository.saveAndFlush(utente);
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v;
        }
        return null;
    }

    private static String truncate(String value, int max) {
        if (value == null) return null;
        return value.length() <= max ? value : value.substring(0, max);
    }

    private static LocalDate parseDate(String value) {
        if (value == null) return null;
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}

