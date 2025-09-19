package org.elis.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor
@ToString
@AllArgsConstructor 
public class ClienteUpdateRequestDTO extends UtenteUpdateRequestDTO 
{ 
    private TesseraFedeltaDTO tesseraFedelta;
}