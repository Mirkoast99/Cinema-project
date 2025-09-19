package org.elis.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor
@ToString(callSuper = true)
@AllArgsConstructor 
public class ClienteCreateRequestDTO extends UtenteCreateRequestDTO 
{
    private TesseraFedeltaDTO tesseraFedelta;
}