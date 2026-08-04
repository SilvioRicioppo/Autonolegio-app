package repository;

import entities.Utente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UtenteRepository extends JpaRepository<Utente, Long> {

    Utente findByCodiceFiscale(String codiceFiscale);
    List<Utente> findByNome(String nome);
    List<Utente> findByEmail(String email);
    List<Utente> findByCognome(String cognome);
    List<Utente> findByTelefono(String telefono);

}
