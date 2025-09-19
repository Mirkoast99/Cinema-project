package org.elis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ModificaPrezzoBigliettoRequestDTO 
{
    @NotNull(message = "L'ID dello spettacolo è obbligatorio.")
    private Long idSpettacolo;

    @NotNull(message = "Il nuovo prezzo è obbligatorio.")
    @DecimalMin(value = "0.01", message = "Il prezzo deve essere maggiore di zero.")
    private Double nuovoPrezzo;
}