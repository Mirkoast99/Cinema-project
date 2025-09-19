package org.elis.service;

import org.elis.dto.*;
import java.util.*;

public interface ImpiegatoService
{
    List<ImpiegatoResponseDTO> getAllImpiegati();
    ImpiegatoResponseDTO getImpiegatoById(Long id);
    ImpiegatoResponseDTO createImpiegato(ImpiegatoCreateRequestDTO impiegatoDTO);
    ImpiegatoResponseDTO updateImpiegato(Long id, ImpiegatoUpdateRequestDTO impiegatoDTO);
    void deleteImpiegato(Long id);
    Optional<ImpiegatoResponseDTO> findByUsername(String username);
    FilmDTO createFilm(FilmDTO filmDTO);
    FilmDTO updateFilm(Long id, FilmDTO filmDTO);
    void deleteFilm(Long id);
    SpettacoloDTO createSpettacolo(SpettacoloCreationDTO spettacoloDTO);
    SpettacoloDTO updateSpettacolo(Long id, SpettacoloUpdateDTO spettacoloDTO);
    void deleteSpettacolo(Long id);
    SpettacoloDTO updateSpettacoloPrezzoBase(Long idSpettacolo, double nuovoPrezzoBase);
    ProdottoMenuDTO createProdottoMenu(ProdottoMenuDTO prodottoMenuDTO);
    ProdottoMenuDTO updateProdottoMenu(Long id, ProdottoMenuDTO prodottoMenuDTO);
    void deleteProdottoMenu(Long id);
}