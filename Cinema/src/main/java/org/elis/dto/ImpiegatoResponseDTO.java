package org.elis.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor
@Getter @Setter
@AllArgsConstructor
@ToString(callSuper = true)
public class ImpiegatoResponseDTO extends UtenteResponseDTO 
{
    private String matricola;
    private String ufficio;
}