package org.elis.service;

import org.elis.dto.*;
import java.util.List;

public interface BigliettoService 
{
    List<BigliettoDTO> getAllBiglietti();
    BigliettoDTO getBigliettoById(Long id);
    BigliettoDTO createBiglietto(BigliettoDTO bigliettoDTO);
    List<BigliettoDTO> acquistaBiglietti(AcquistoBigliettoRequestDTO requestDTO);
    BigliettoDTO updateBiglietto(Long id, BigliettoDTO bigliettoDTO);
    void deleteBiglietto(Long id);
}