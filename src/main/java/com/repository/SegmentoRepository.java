package com.repository;

import com.entities.Segmento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SegmentoRepository extends JpaRepository<Segmento, Long> {
    boolean existsByNome(String nome);
}

