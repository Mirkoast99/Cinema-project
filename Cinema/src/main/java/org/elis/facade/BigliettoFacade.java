package org.elis.facade;

import org.elis.dto.*;
import java.util.List;

public interface BigliettoFacade 
{
    List<BigliettoDTO> getAllBiglietti();
    BigliettoDTO getBigliettoById(Long id);
    BigliettoDTO createBiglietto(BigliettoDTO bigliettoDTO);
    List<BigliettoDTO> acquistaBiglietti(AcquistoBigliettoRequestDTO requestDTO);
    BigliettoDTO updateBiglietto(Long id, BigliettoDTO bigliettoDTO);
    void deleteBiglietto(Long id);
}