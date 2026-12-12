package com.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "segmento")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Segmento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_segmento")
    private Long idSegmento;

    @Column(nullable = false, unique = true, length = 50)
    private String nome; // es. "Economy", "SUV", "Luxury"

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tariffa; // tariffa giornaliera base

    @OneToMany(mappedBy = "segmento", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Veicolo> veicoli = new HashSet<>();

}
