package org.elis.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor
@ToString
@AllArgsConstructor 
public class ClienteResponseDTO extends UtenteResponseDTO 
{
    private TesseraFedeltaDTO tesseraFedelta;
}