package repository;

import entities.Fattura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FatturaRepository extends JpaRepository<Fattura, Long> {
    Optional<Fattura> findByPagamento_IdPagamento(Long idPagamento);
    boolean existsByPagamento_IdPagamento(Long idPagamento);
    boolean existsByNumero(String numero);
}
