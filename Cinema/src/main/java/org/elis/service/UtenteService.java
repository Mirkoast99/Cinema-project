package org.elis.service;

import org.elis.dto.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface UtenteService {
    List<UtenteResponseDTO> getAllUtenti();
    UtenteResponseDTO getUtenteById(Long id);
    UtenteResponseDTO createUtente(UtenteCreateRequestDTO utenteDTO);
    UtenteResponseDTO updateUtente(Long id, UtenteUpdateRequestDTO utenteDTO);
    void deleteUtente(Long id);
    Optional<UtenteResponseDTO> findByUsername(String username);
    List<BigliettoDTO> getBigliettiAcquistati(Long idUtente);
    List<UtenteResponseDTO> searchByNomeECognome(String nome, String cognome);
    List<UtenteResponseDTO> findByDataNascitaBefore(LocalDate data);
    List<UtenteResponseDTO> findByDataNascitaAfter(LocalDate data);
    List<UtenteResponseDTO> findByDataNascitaBetween(LocalDate from, LocalDate to);
    List<UtenteResponseDTO> searchUtenti(String q);
    UtenteResponseDTO changeUserRole(Long userId, String newRoleName, UtenteUpdateRequestDTO updateDTO);
}