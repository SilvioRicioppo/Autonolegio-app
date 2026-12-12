package com.repository;

import com.entities.Utente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtenteRepository extends JpaRepository<Utente, Long> {

    Utente findByCodiceFiscale(String codiceFiscale);
    List<Utente> findByNome(String nome);
    List<Utente> findByEmail(String email);
    List<Utente> findByCognome(String cognome);
    List<Utente> findByTelefono(String telefono);
    Optional<Utente> findByKeycloakId(String keycloakId);
    boolean existsByCodiceFiscale(String codiceFiscale);

}
