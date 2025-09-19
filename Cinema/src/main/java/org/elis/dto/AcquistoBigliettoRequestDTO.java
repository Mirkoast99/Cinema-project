package org.elis.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.*;

@Data
public class AcquistoBigliettoRequestDTO 
{
    @NotNull(message = "L'ID dello spettacolo è obbligatorio.")
    private Long idSpettacolo;

    @Min(value = 1, message = "Deve essere acquistato almeno un biglietto.")
    private int quantita;

    private List<String> postiSelezionati;

    private Long idTesseraFedelta;
}