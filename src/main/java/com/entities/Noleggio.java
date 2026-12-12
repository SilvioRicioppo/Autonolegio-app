package com.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "noleggio")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Noleggio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_noleggio")
    private Long idNoleggio;

    @Column(name = "data_ritiro", nullable = false)
    private LocalDate dataRitiro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sede_ritiro", nullable = false)
    private Filiale sedeRitiro;

    @Column(name = "data_consegna", nullable = false)
    private LocalDate dataConsegna;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sede_consegna", nullable = false)
    private Filiale sedeConsegna;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal importo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utente", nullable = false)
    private Utente utente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veicolo", nullable = false)
    private Veicolo veicolo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatoNoleggio stato;

    @OneToMany(mappedBy = "noleggio", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Pagamento> pagamenti = new HashSet<>();

}