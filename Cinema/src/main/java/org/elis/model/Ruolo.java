package org.elis.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum Ruolo 
{
    CLIENTE("CLIENTE"),
    IMPIEGATO("IMPIEGATO"),
    ADMIN("ADMIN");
	
	private String nome;
}