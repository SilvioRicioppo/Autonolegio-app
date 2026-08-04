package repository;

import entities.Documento;
import entities.Utente;
import org.springframework.data.jpa.repository.JpaRepository;


public interface DocumentoRepository extends JpaRepository<Documento, Integer> {

    Documento findByUtente(Utente utente);
    Documento findByNumero(String numero);
}
