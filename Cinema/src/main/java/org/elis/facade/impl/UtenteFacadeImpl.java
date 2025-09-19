package org.elis.facade.impl;

import org.elis.dto.*;
import org.elis.facade.UtenteFacade;
import org.elis.service.UtenteService;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.*;

@Component
public class UtenteFacadeImpl implements UtenteFacade
{
    private final UtenteService utenteService;

    public UtenteFacadeImpl(UtenteService utenteService)
    {
        this.utenteService = utenteService;
    }

    @Override
    public List<UtenteResponseDTO> getAllUtenti() 
    {
        return utenteService.getAllUtenti();
    }

    @Override
    public UtenteResponseDTO getUtenteById(Long id) 
    {
        return utenteService.getUtenteById(id);
    }

    @Override
    public UtenteResponseDTO createUtente(UtenteCreateRequestDTO utenteDTO) 
    {
        return utenteService.createUtente(utenteDTO);
    }

    @Override
    public UtenteResponseDTO updateUtente(Long id, UtenteUpdateRequestDTO utenteDTO) 
    {
        return utenteService.updateUtente(id, utenteDTO);
    }

    @Override
    public void deleteUtente(Long id) 
    {
        utenteService.deleteUtente(id);
    }

    @Override
    public Optional<UtenteResponseDTO> findByUsername(String username)
    {
        return utenteService.findByUsername(username);
    }

    @Override
    public List<BigliettoDTO> getBigliettiAcquistati(Long idUtente) 
    {
        return utenteService.getBigliettiAcquistati(idUtente);
    }

    @Override
    public List<UtenteResponseDTO> searchByNomeECognome(String nome, String cognome)
    {
        return utenteService.searchByNomeECognome(nome, cognome);
    }

    @Override
    public List<UtenteResponseDTO> findByDataNascitaBefore(LocalDate data) 
    {
        return utenteService.findByDataNascitaBefore(data);
    }

    @Override
    public List<UtenteResponseDTO> findByDataNascitaAfter(LocalDate data)
    {
        return utenteService.findByDataNascitaAfter(data);
    }

    @Override
    public List<UtenteResponseDTO> findByDataNascitaBetween(LocalDate from, LocalDate to) 
    {
        return utenteService.findByDataNascitaBetween(from, to);
    }

    @Override
    public List<UtenteResponseDTO> searchUtenti(String q) 
    {
        return utenteService.searchUtenti(q);
    }
}