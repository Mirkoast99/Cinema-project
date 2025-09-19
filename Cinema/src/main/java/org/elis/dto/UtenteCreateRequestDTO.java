package org.elis.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode
@AllArgsConstructor
public class UtenteCreateRequestDTO 
{
    @NotBlank(message = "Il nome è obbligatorio")
    private String nome;

    @NotBlank(message = "Il cognome è obbligatorio")
    private String cognome;

    @NotBlank(message = "Lo username è obbligatorio")
    private String username;

    @NotNull(message = "La data di nascita è obbligatoria")
    private LocalDate dataNascita;

    @NotBlank(message = "Il ruolo è obbligatorio")
    private String ruolo;

    @NotBlank(message = "La password è obbligatoria per la creazione")
    private String password;
}