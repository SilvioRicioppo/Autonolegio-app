package com.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "veicolo")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Veicolo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_veicolo")
    private Long idVeicolo;

    @Column(nullable = false, unique = true, length = 10)
    private String targa;

    @Column(nullable = false, length = 50)
    private String marca;

    @Column(nullable = false, length = 50)
    private String modello;

    @Column(length = 255)
    private String descrizione;

    @Column(nullable = false)
    private boolean disponibile;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seg_nome", nullable = false)
    private Segmento segmento;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sede", nullable = false)
    private Filiale sede;

    @Column(nullable = false)
    private Integer km;

    @OneToMany(mappedBy = "veicolo", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Noleggio> noleggi = new HashSet<>();


}
