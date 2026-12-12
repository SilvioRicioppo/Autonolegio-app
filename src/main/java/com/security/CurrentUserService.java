package com.security;

import com.entities.Utente;
import com.repository.UtenteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

/** Accesso all'utente autenticato: JWT, entity locale (con provisioning JIT), ruolo admin, controllo di proprietà. */
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UtenteRepository utenteRepository;
    private final UtenteProvisioningService provisioningService;

    public Jwt getJwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getToken();
        }
        throw new AccessDeniedException("Utente non autenticato");
    }

    /** Restituisce l'Utente locale del chiamante; lo crea al primo accesso. */
    public Utente getCurrentUtente() {
        Jwt jwt = getJwt();
        String keycloakId = jwt.getSubject();

        return utenteRepository.findByKeycloakId(keycloakId).orElseGet(() -> {
            try {
                provisioningService.provision(jwt);
            } catch (DataIntegrityViolationException e) {
                // creato nel frattempo da un'altra richiesta parallela: va bene, lo rileggiamo
            }
            return utenteRepository.findByKeycloakId(keycloakId)
                    .orElseThrow(() -> new IllegalStateException("Provisioning utente non riuscito"));
        });
    }

    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    /** Passa se il chiamante è admin oppure è il proprietario della risorsa. */
    public void assertOwnerOrAdmin(Long ownerUtenteId) {
        if (isAdmin()) return;
        Utente me = getCurrentUtente();
        if (!me.getIdUtente().equals(ownerUtenteId)) {
            throw new AccessDeniedException("Non hai accesso a questa risorsa");
        }
    }
}
