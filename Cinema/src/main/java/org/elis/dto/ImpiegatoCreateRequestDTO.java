package org.elis.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@NoArgsConstructor
@Getter @Setter
@AllArgsConstructor
@ToString(callSuper = true)
public class ImpiegatoCreateRequestDTO extends UtenteCreateRequestDTO 
{
    @NotBlank(message = "La matricola è obbligatoria")
    private String matricola;
    private String ufficio;
}