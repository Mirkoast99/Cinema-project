package org.elis.dto;

import java.time.LocalDate;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class UtenteResponseDTO 
{
    private Long id;
    private String nome;
    private String cognome;
    private String username;
    private LocalDate dataNascita;
    private String ruolo;
}