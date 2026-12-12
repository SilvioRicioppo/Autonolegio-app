package com.repository;

import com.entities.Veicolo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VeicoloRepository extends JpaRepository<Veicolo, Long> {

    Veicolo findByTarga(String targa);

    boolean existsByTarga(String targa);

    List<Veicolo> findBySegmento_IdSegmento(Long idSegmento);

    List<Veicolo> findBySede_IdFiliale(Long idFiliale);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Veicolo v where v.idVeicolo = :id")
    Optional<Veicolo> findByIdForUpdate(@Param("id") Long id);

    // Veicoli marcati come disponibili E senza noleggi attivi/prenotati che si sovrappongono al periodo richiesto
    @Query("""

        SELECT v
        FROM Veicolo v
        WHERE v.disponibile = true
        AND (:idSegmento IS NULL OR v.segmento.idSegmento = :idSegmento)
        AND (:idFiliale IS NULL OR v.sede.idFiliale = :idFiliale)
        AND v.idVeicolo NOT IN (
            SELECT n.veicolo.idVeicolo 
            FROM Noleggio n
            WHERE n.stato IN ('PRENOTATO', 'IN_CORSO')
            AND n.dataRitiro <= :dataFine
            AND n.dataConsegna >= :dataInizio
        )
        """)
    List<Veicolo> findDisponibiliPerPeriodo(
            @Param("dataInizio") LocalDate dataInizio,
            @Param("dataFine") LocalDate dataFine,
            @Param("idSegmento") Long idSegmento,
            @Param("idFiliale") Long idFiliale
    );




}

