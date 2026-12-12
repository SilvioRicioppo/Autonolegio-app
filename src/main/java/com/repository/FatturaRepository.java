package com.repository;

import com.entities.Fattura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FatturaRepository extends JpaRepository<Fattura, Long> {
    Optional<Fattura> findByPagamento_IdPagamento(Long idPagamento);
    boolean existsByPagamento_IdPagamento(Long idPagamento);
    boolean existsByNumero(String numero);
}
