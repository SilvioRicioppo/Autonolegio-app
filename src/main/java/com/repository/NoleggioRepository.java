package com.repository;

import com.entities.Filiale;
import com.entities.Noleggio;
import com.entities.StatoNoleggio;
import com.entities.Utente;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
    @EntityGraph(attributePaths = {"veicolo"})
    List<Noleggio> findByUtente_IdUtenteOrderByDataRitiroDesc(Long idUtente);

    @EntityGraph(attributePaths = {"veicolo"})
    List<Noleggio> findByStatoOrderByDataRitiroDesc(StatoNoleggio stato);

    @EntityGraph(attributePaths = {"veicolo"})
    List<Noleggio> findAllByOrderByDataRitiroDesc();

    /** Quanti noleggi attivi/prenotati dello stesso veicolo si sovrappongono al periodo (estremi inclusi). */
    @Query("""
        SELECT COUNT(n) FROM Noleggio n
        WHERE n.veicolo.idVeicolo = :idVeicolo
        AND n.stato IN (StatoNoleggio.PRENOTATO,
                        StatoNoleggio.IN_CORSO)
        AND n.dataRitiro <= :dataFine
        AND n.dataConsegna >= :dataInizio
        """)
    long countSovrapposizioni(@Param("idVeicolo") Long idVeicolo,
                              @Param("dataInizio") LocalDate dataInizio,
                              @Param("dataFine") LocalDate dataFine);

}
