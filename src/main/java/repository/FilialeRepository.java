package repository;

import entities.Filiale;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FilialeRepository extends JpaRepository<Filiale, Long> {
    List<Filiale> findByAttivaTrue();
}
