package org.elis.service;

import org.elis.dto.*;
import java.time.LocalDate;
import java.util.*;

public interface ClienteService 
{
    List<ClienteResponseDTO> getAllClienti();
    ClienteResponseDTO getClienteById(Long id);
    ClienteResponseDTO createCliente(ClienteCreateRequestDTO clienteDTO);
    ClienteResponseDTO updateCliente(Long id, ClienteUpdateRequestDTO clienteDTO);
    void deleteCliente(Long id);
    ProfiloUtenteDTO updateProfilo(Long idCliente, ProfiloUtenteDTO profiloDTO);
    StoricoAcquistiDTO getStoricoAcquisti(Long idCliente);
    Optional<ClienteResponseDTO> findByUsername(String username);
    Optional<ClienteResponseDTO> findByTesseraFedeltaCodiceTessera(String codiceTessera);
    List<ClienteResponseDTO> findByDataNascitaBefore(LocalDate data);
    List<ClienteResponseDTO> findByTesseraFedeltaIsNotNull();
    List<ClienteResponseDTO> findByTesseraFedeltaIsNull();
}