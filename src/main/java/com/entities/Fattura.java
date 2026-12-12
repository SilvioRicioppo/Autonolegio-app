package com.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "fattura")
@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fattura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_fattura")
    private Long idFattura;

    // Relazione 1:1 - ogni fattura fa riferimento a un pagamento
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pagamento", nullable = false, unique = true)
    private Pagamento pagamento;

    @Column(nullable = false, unique = true, length = 30)
    private String numero;

    @Column(length = 255)
    private String descrizione;

}
