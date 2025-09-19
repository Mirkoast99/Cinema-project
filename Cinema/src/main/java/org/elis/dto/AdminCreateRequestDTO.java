package org.elis.dto;

import java.util.List;
import lombok.*;

@NoArgsConstructor
@Getter @Setter
@AllArgsConstructor
@ToString
public class AdminCreateRequestDTO extends UtenteCreateRequestDTO 
{
    private String dipartimento;
    private List<String> privilegi;
}