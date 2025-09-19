package org.elis.model;

import lombok.*;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name = "utente_id")
@NoArgsConstructor
@Getter @Setter
@ToString(callSuper = true)
public class Admin extends Utente 
{
    private static final long serialVersionUID = 1L;

    private String dipartimento;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "admin_privilegi", joinColumns = @JoinColumn(name = "admin_id"))
    @Column(name = "privilegio")
    private List<String> privilegi;

    public Admin(String nome, String cognome, String username, String password, Ruolo ruolo, LocalDate dataNascita, String dipartimento, List<String> privilegi) 
    {
        super(nome, cognome, username, password, ruolo, dataNascita);
        this.dipartimento = dipartimento;
        this.privilegi = privilegi;
    }

    public Admin(String nome, String cognome, String username, String password, Ruolo ruolo, LocalDate dataNascita) 
    {
        super(nome, cognome, username, password, ruolo, dataNascita);
    }
}