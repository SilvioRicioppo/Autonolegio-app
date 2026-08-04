package repository;

import entities.Filiale;
import entities.Noleggio;
import entities.StatoNoleggio;
import entities.Utente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface NoleggioRepository extends JpaRepository<Noleggio, Long> {

    List<Noleggio> findByUtente(Utente utente);
    List<Noleggio> findByVeicolo(String veicolo);
    List<Noleggio> findBySedeConsegna(Filiale sedeConsegna);
    List<Noleggio> findByDataRitiro(LocalDate dataRitiro);
    List<Noleggio> findByStato(StatoNoleggio stato);
    List<Noleggio> findByDataRitiroBetween(LocalDate inizio, LocalDate fine);
    List<Noleggio> findByDataConsegnaAfter(LocalDate data);
    List<Noleggio> findByDataRitiroBefore(LocalDate data);

}
