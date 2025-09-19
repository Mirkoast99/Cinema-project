package org.elis.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "impiegati")
@PrimaryKeyJoinColumn(name = "utente_id")
@Getter @Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Impiegato extends Utente
{
    private static final long serialVersionUID = 1L;

    @Column(nullable = false, unique = true)
    private String matricola;

    private String ufficio;

    public Impiegato(String nome, String cognome, String username, String password, Ruolo ruolo, LocalDate dataNascita, String matricola, String ufficio) 
    {
        super(nome, cognome, username, password, ruolo, dataNascita);
        this.matricola = matricola;
        this.ufficio = ufficio;
    }

    public Impiegato(String nome, String cognome, String username, String password, Ruolo ruolo, LocalDate dataNascita) 
    {
        super(nome, cognome, username, password, ruolo, dataNascita);
    }
}