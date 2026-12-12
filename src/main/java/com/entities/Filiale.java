package com.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "filiale")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Filiale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_filiale")
    private Long idFiliale;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 100)
    private String citta;

    @Column(nullable = false, length = 150)
    private String indirizzo;

    @Column(length = 20)
    private String telefono;

    @Column(nullable = false)
    private boolean attiva;

    // Veicoli attualmente in questa filiale
    @OneToMany(mappedBy = "sede", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Veicolo> veicoli = new HashSet<>();

    // Noleggi con ritiro presso questa filiale
    @OneToMany(mappedBy = "sedeRitiro", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Noleggio> noleggiRitiro = new HashSet<>();

    // Noleggi con consegna presso questa filiale
    @OneToMany(mappedBy = "sedeConsegna", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Noleggio> noleggiConsegna = new HashSet<>();

}
