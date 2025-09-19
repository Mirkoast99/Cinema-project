package org.elis.dto;

import lombok.*;

@NoArgsConstructor
@Getter @Setter
@AllArgsConstructor
@ToString(callSuper = true)
public class ImpiegatoUpdateRequestDTO extends UtenteUpdateRequestDTO
{
    private String matricola;
    private String ufficio;
}