package org.elis.facade;

import java.time.LocalDateTime;
import java.util.List;
import org.elis.dto.*;

public interface SpettacoloFacade
{
    List<SpettacoloDTO> getAllSpettacoli();
    SpettacoloDTO getSpettacoloById(Long id);
    SpettacoloDTO createSpettacolo(SpettacoloCreationDTO spettacoloDTO);
    SpettacoloDTO updateSpettacolo(Long id, SpettacoloUpdateDTO spettacoloDTO);
    void deleteSpettacolo(Long id);
    DettaglioSpettacoloDTO getDettaglioSpettacolo(Long id);
    List<SpettacoloDTO> findByFilmId(Long filmId);
    List<SpettacoloDTO> findBySalaId(Long salaId);
    List<SpettacoloDTO> findByDataOraBetween(LocalDateTime start, LocalDateTime end);
    SpettacoloDTO modificaPrezzoSpettacolo(ModificaPrezzoBigliettoRequestDTO requestDTO);
}