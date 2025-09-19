package org.elis.controller;

import org.elis.dto.AdminCreateRequestDTO;
import org.elis.dto.AdminResponseDTO;
import org.elis.dto.AdminUpdateRequestDTO;
import org.elis.dto.ClienteCreateRequestDTO;
import org.elis.dto.ImpiegatoResponseDTO;
import org.elis.dto.ImpiegatoUpdateRequestDTO;
import org.elis.dto.ClienteResponseDTO;
import org.elis.dto.ClienteUpdateRequestDTO;
import org.elis.dto.ImpiegatoCreateRequestDTO;
import org.elis.dto.SalaDTO;
import org.elis.facade.AdminFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admins")
public class AdminController 
{
    private final AdminFacade adminFacade;

    public AdminController(AdminFacade adminFacade)
    {
        this.adminFacade = adminFacade;
    }

    @GetMapping
    public ResponseEntity<List<AdminResponseDTO>> getAllAdmins() 
    {
        List<AdminResponseDTO> adminDTOs = adminFacade.getAllAdmins();
        return ResponseEntity.ok(adminDTOs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminResponseDTO> getAdminById(@PathVariable Long id) 
    {
        AdminResponseDTO adminDTO = adminFacade.getAdminById(id);
        return ResponseEntity.ok(adminDTO);
    }

    @PostMapping
    public ResponseEntity<AdminResponseDTO> createAdmin(@RequestBody AdminCreateRequestDTO adminDTO) 
    {
        AdminResponseDTO nuovoAdminDTO = adminFacade.createAdmin(adminDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuovoAdminDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdminResponseDTO> updateAdmin(@PathVariable Long id, @RequestBody AdminUpdateRequestDTO adminDTO) 
    {
        AdminResponseDTO adminAggiornatoDTO = adminFacade.updateAdmin(id, adminDTO);
        return ResponseEntity.ok(adminAggiornatoDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdmin(@PathVariable Long id) 
    {
        adminFacade.deleteAdmin(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/impiegati")
    public ResponseEntity<ImpiegatoResponseDTO> createImpiegato(@RequestBody ImpiegatoCreateRequestDTO impiegatoDTO)
    {
        ImpiegatoResponseDTO createdImpiegato = adminFacade.createImpiegato(impiegatoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdImpiegato);
    }

    @PutMapping("/impiegati/{id}")
    public ResponseEntity<ImpiegatoResponseDTO> updateImpiegato(@PathVariable Long id, @RequestBody ImpiegatoUpdateRequestDTO impiegatoDTO) 
    {
        ImpiegatoResponseDTO updatedImpiegato = adminFacade.updateImpiegato(id, impiegatoDTO);
        return ResponseEntity.ok(updatedImpiegato);
    }

    @DeleteMapping("/impiegati/{id}")
    public ResponseEntity<Void> deleteImpiegato(@PathVariable Long id) 
    {
        adminFacade.deleteImpiegato(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/clienti")
    public ResponseEntity<ClienteResponseDTO> createCliente(@RequestBody ClienteCreateRequestDTO clienteDTO) 
    {
        ClienteResponseDTO createdCliente = adminFacade.createCliente(clienteDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCliente);
    }

    @PutMapping("/clienti/{id}")
    public ResponseEntity<ClienteResponseDTO> updateCliente(@PathVariable Long id, @RequestBody ClienteUpdateRequestDTO clienteDTO)
    {
        ClienteResponseDTO updatedCliente = adminFacade.updateCliente(id, clienteDTO);
        return ResponseEntity.ok(updatedCliente);
    }

    @DeleteMapping("/clienti/{id}")
    public ResponseEntity<Void> deleteCliente(@PathVariable Long id) 
    {
        adminFacade.deleteCliente(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/sale")
    public ResponseEntity<SalaDTO> createSala(@RequestBody SalaDTO salaDTO) 
    {
        SalaDTO createdSala = adminFacade.createSala(salaDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdSala);
    }

    @PutMapping("/sale/{id}")
    public ResponseEntity<SalaDTO> updateSala(@PathVariable Long id, @RequestBody SalaDTO salaDTO)
    {
        SalaDTO updatedSala = adminFacade.updateSala(id, salaDTO);
        return ResponseEntity.ok(updatedSala);
    }

    @DeleteMapping("/sale/{id}")
    public ResponseEntity<Void> deleteSala(@PathVariable Long id) 
    {
        adminFacade.deleteSala(id);
        return ResponseEntity.noContent().build();
    }
}