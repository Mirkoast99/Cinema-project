package org.elis.controller;

import org.elis.dto.*;
import org.elis.facade.ClienteFacade;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/clienti")
public class ClienteController 
{
    private final ClienteFacade clienteFacade;

    public ClienteController(ClienteFacade clienteFacade) 
    {
        this.clienteFacade = clienteFacade;
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> getAllClienti() 
    {
        List<ClienteResponseDTO> clientiDTOs = clienteFacade.getAllClienti();
        return ResponseEntity.ok(clientiDTOs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> getClienteById(@PathVariable Long id) 
    { 
        ClienteResponseDTO clienteDTO = clienteFacade.getClienteById(id);
        return ResponseEntity.ok(clienteDTO);
    }

    @PostMapping
    public ResponseEntity<ClienteResponseDTO> createCliente(@RequestBody ClienteCreateRequestDTO clienteDTO) 
    { 
        ClienteResponseDTO nuovoClienteDTO = clienteFacade.createCliente(clienteDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuovoClienteDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> updateCliente(@PathVariable Long id, @RequestBody ClienteUpdateRequestDTO clienteDTO)
    { 
        ClienteResponseDTO clienteAggiornatoDTO = clienteFacade.updateCliente(id, clienteDTO);
        return ResponseEntity.ok(clienteAggiornatoDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCliente(@PathVariable Long id)
    {
        clienteFacade.deleteCliente(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/profilo")
    public ResponseEntity<ProfiloUtenteDTO> updateProfilo(@PathVariable Long id, @RequestBody ProfiloUtenteDTO profiloDTO) 
    {
        ProfiloUtenteDTO updatedProfiloDTO = clienteFacade.updateProfilo(id, profiloDTO);
        return ResponseEntity.ok(updatedProfiloDTO);
    }

    @GetMapping("/{id}/storico-acquisti")
    public ResponseEntity<StoricoAcquistiDTO> getStoricoAcquisti(@PathVariable Long id) 
    {
        StoricoAcquistiDTO storicoDTO = clienteFacade.getStoricoAcquisti(id);
        return ResponseEntity.ok(storicoDTO);
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<ClienteResponseDTO> getClienteByUsername(@PathVariable String username)
    { 
        return clienteFacade.findByUsername(username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}