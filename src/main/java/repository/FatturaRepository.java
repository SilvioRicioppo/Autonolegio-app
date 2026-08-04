package repository;

import entities.Fattura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FatturaRepository extends JpaRepository<Fattura, Integer> {

    List<Fattura> findByNumero(String numero);
}
