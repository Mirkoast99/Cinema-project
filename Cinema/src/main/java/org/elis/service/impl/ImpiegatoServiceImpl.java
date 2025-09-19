package org.elis.service.impl;

import java.util.*;
import java.util.stream.Collectors;
import org.elis.dto.*;
import org.elis.model.*;
import org.elis.repository.ImpiegatoRepository;
import org.elis.service.*;
import org.elis.exceptionhandler.exception.RisorsaNonTrovataException;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class ImpiegatoServiceImpl implements ImpiegatoService
{
    private final ImpiegatoRepository impiegatoRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final FilmService filmService;
    private final SpettacoloService spettacoloService;
    private final ProdottoMenuService prodottoMenuService;

    public ImpiegatoServiceImpl(ImpiegatoRepository impiegatoRepository, ModelMapper modelMapper, PasswordEncoder passwordEncoder, FilmService filmService, SpettacoloService spettacoloService, ProdottoMenuService prodottoMenuService)
    {
        this.impiegatoRepository = impiegatoRepository;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
        this.filmService = filmService;
        this.spettacoloService = spettacoloService;
        this.prodottoMenuService = prodottoMenuService;
    }

    @Override
    public List<ImpiegatoResponseDTO> getAllImpiegati()
    {
        List<Impiegato> impiegati = impiegatoRepository.findByRuolo(Ruolo.IMPIEGATO);
        return impiegati.stream()
                .map(this::mapEntityToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ImpiegatoResponseDTO getImpiegatoById(Long id)
    {
        Impiegato impiegato = impiegatoRepository.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Impiegato non trovato con id: " + id));
        return mapEntityToResponseDTO(impiegato);
    }

    @Override
    @Transactional
    public ImpiegatoResponseDTO createImpiegato(ImpiegatoCreateRequestDTO impiegatoDTO)
    {
        Impiegato impiegato = modelMapper.map(impiegatoDTO, Impiegato.class);

        if (impiegatoDTO.getRuolo() != null)
        {
            impiegato.setRuolo(Ruolo.valueOf(impiegatoDTO.getRuolo()));
        } else {
            impiegato.setRuolo(Ruolo.IMPIEGATO);
        }

        if (impiegatoDTO.getPassword() != null && !impiegatoDTO.getPassword().isEmpty())
        {
            impiegato.setPassword(passwordEncoder.encode(impiegatoDTO.getPassword()));
        }
        else
        {
            throw new IllegalArgumentException("Password non fornita per la creazione impiegato.");
        }

        Impiegato nuovoImpiegato = impiegatoRepository.save(impiegato);

        return mapEntityToResponseDTO(nuovoImpiegato);
    }

    @Override
    @Transactional
    public ImpiegatoResponseDTO updateImpiegato(Long id, ImpiegatoUpdateRequestDTO impiegatoDTO)
    {
        Impiegato existingImpiegato = impiegatoRepository.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Impiegato non trovato con id: " + id));

        if (impiegatoDTO.getNome() != null) existingImpiegato.setNome(impiegatoDTO.getNome());
        if (impiegatoDTO.getCognome() != null) existingImpiegato.setCognome(impiegatoDTO.getCognome());
        if (impiegatoDTO.getUsername() != null) existingImpiegato.setUsername(impiegatoDTO.getUsername());
        if (impiegatoDTO.getDataNascita() != null) existingImpiegato.setDataNascita(impiegatoDTO.getDataNascita());
        if (impiegatoDTO.getMatricola() != null) existingImpiegato.setMatricola(impiegatoDTO.getMatricola());
        if (impiegatoDTO.getUfficio() != null) existingImpiegato.setUfficio(impiegatoDTO.getUfficio());
        if (impiegatoDTO.getPassword() != null && !impiegatoDTO.getPassword().isEmpty())
        {
            existingImpiegato.setPassword(passwordEncoder.encode(impiegatoDTO.getPassword()));
        }

        Impiegato impiegatoAggiornato = impiegatoRepository.save(existingImpiegato);
        return mapEntityToResponseDTO(impiegatoAggiornato);
    }

    @Override
    @Transactional
    public void deleteImpiegato(Long id)
    {
        if (!impiegatoRepository.existsById(id))
        {
            throw new RisorsaNonTrovataException("Impiegato non trovato con id: " + id);
        }
        impiegatoRepository.deleteById(id);
    }

    @Override
    public Optional<ImpiegatoResponseDTO> findByUsername(String username)
    {
        Optional<Impiegato> impiegato = impiegatoRepository.findByUsername(username);
        return impiegato.map(this::mapEntityToResponseDTO);
    }

    @Override
    public FilmDTO createFilm(FilmDTO filmDTO)
    {
        return filmService.createFilm(filmDTO);
    }

    @Override
    public FilmDTO updateFilm(Long id, FilmDTO filmDTO)
    {
        return filmService.updateFilm(id, filmDTO);
    }

    @Override
    public void deleteFilm(Long id)
    {
        filmService.deleteFilm(id);
    }

    @Override
    public SpettacoloDTO createSpettacolo(SpettacoloCreationDTO spettacoloDTO)
    {
        return spettacoloService.createSpettacolo(spettacoloDTO);
    }

    @Override
    public SpettacoloDTO updateSpettacolo(Long id, SpettacoloUpdateDTO spettacoloDTO)
    {
        return spettacoloService.updateSpettacolo(id, spettacoloDTO);
    }

    @Override
    public void deleteSpettacolo(Long id)
    {
        spettacoloService.deleteSpettacolo(id);
    }

    @Override
    public ProdottoMenuDTO createProdottoMenu(ProdottoMenuDTO prodottoMenuDTO)
    {
        return prodottoMenuService.createMenu(prodottoMenuDTO);
    }

    @Override
    public ProdottoMenuDTO updateProdottoMenu(Long id, ProdottoMenuDTO prodottoMenuDTO)
    {
        return prodottoMenuService.updateMenu(id, prodottoMenuDTO);
    }

    @Override
    public void deleteProdottoMenu(Long id)
    {
        prodottoMenuService.deleteMenu(id);
    }

    @Override
    public SpettacoloDTO updateSpettacoloPrezzoBase(Long idSpettacolo, double nuovoPrezzoBase)
    {
        SpettacoloDTO existingSpettacoloDTO = spettacoloService.getSpettacoloById(idSpettacolo);
        SpettacoloUpdateDTO updateDTO = new SpettacoloUpdateDTO();
        updateDTO.setDataOra(existingSpettacoloDTO.getDataOra());
        updateDTO.setFilmId(existingSpettacoloDTO.getFilm().getId());
        updateDTO.setSalaId(existingSpettacoloDTO.getSala().getId());
        updateDTO.setPrezzoBaseBiglietto(nuovoPrezzoBase);
        return spettacoloService.updateSpettacolo(idSpettacolo, updateDTO);
    }

    private ImpiegatoResponseDTO mapEntityToResponseDTO(Impiegato impiegato)
    {
        if (impiegato == null) return null;
        ImpiegatoResponseDTO dto = modelMapper.map(impiegato, ImpiegatoResponseDTO.class);
        if (impiegato.getRuolo() != null)
        {
            dto.setRuolo(impiegato.getRuolo().name());
        }
        return dto;
    }
}