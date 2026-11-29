package repository;

import entities.Documento;
import entities.TipoDocumento;
import entities.Utente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;


public interface DocumentoRepository extends JpaRepository<Documento, Integer> {

    Documento findByUtente(Utente utente);
    Documento findByNumero(String numero);
    List<Documento> findByUtente_IdUtenteOrderByScadenzaDesc(Long idUtente);

    /** Esiste un documento di quel tipo ancora valido alla data indicata? */
    boolean existsByUtente_IdUtenteAndTipoAndScadenzaGreaterThanEqual(
            Long idUtente, TipoDocumento tipo, LocalDate data);
}
