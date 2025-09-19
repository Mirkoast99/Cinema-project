package org.elis.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "tessere_fedelta")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"cliente"})
@EqualsAndHashCode(exclude = {"cliente"}, callSuper = false)
public class TesseraFedelta 
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codiceTessera;

    @Column(nullable = false)
    private int puntiAttuali;

    @Column(nullable = true)
    private LocalDate dataEmissione;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    @JsonIgnore
    private Cliente cliente;
}