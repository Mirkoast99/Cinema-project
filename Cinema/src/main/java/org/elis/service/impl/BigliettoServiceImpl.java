package org.elis.service.impl;

import java.util.*;
import java.util.stream.Collectors;
import org.elis.dto.*;
import org.elis.model.*;
import org.elis.repository.*;
import org.elis.service.BigliettoService;
import org.elis.exceptionhandler.exception.RisorsaNonTrovataException;
import org.elis.exceptionhandler.exception.BadParametersException;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BigliettoServiceImpl implements BigliettoService 
{
    private final BigliettoRepository bigliettoRepository;
    private final SpettacoloRepository spettacoloRepository;
    private final ClienteRepository clienteRepository;
    private final ModelMapper modelMapper;

    public BigliettoServiceImpl(BigliettoRepository bigliettoRepository, SpettacoloRepository spettacoloRepository,
                                ClienteRepository clienteRepository, ModelMapper modelMapper) 
    {
        this.bigliettoRepository = bigliettoRepository;
        this.spettacoloRepository = spettacoloRepository;
        this.clienteRepository = clienteRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public List<BigliettoDTO> getAllBiglietti() 
    {
        List<Biglietto> biglietti = bigliettoRepository.findAll();
        return biglietti.stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BigliettoDTO getBigliettoById(Long id)
    {
        Biglietto biglietto = bigliettoRepository.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Biglietto non trovato con id: " + id));
        return mapEntityToDTO(biglietto);
    }

    @Override
    @Transactional
    public BigliettoDTO createBiglietto(BigliettoDTO bigliettoDTO) 
    {
        Biglietto biglietto = mapDTOToEntity(bigliettoDTO);

        if (bigliettoDTO.getSpettacolo() == null || bigliettoDTO.getSpettacolo().getId() == null) 
        {
            throw new BadParametersException("ID Spettacolo non fornito nel DTO di creazione biglietto");
        }
        Spettacolo spettacolo = spettacoloRepository.findById(bigliettoDTO.getSpettacolo().getId())
                .orElseThrow(() -> new RisorsaNonTrovataException("Spettacolo non trovato con ID: " + bigliettoDTO.getSpettacolo().getId()));
        biglietto.setSpettacolo(spettacolo);

        if (bigliettoDTO.getCliente() == null || bigliettoDTO.getCliente().getId() == null) 
        {
            throw new BadParametersException("ID Cliente non fornito nel DTO di creazione biglietto");
        }
        Cliente cliente = clienteRepository.findById(bigliettoDTO.getCliente().getId())
                .orElseThrow(() -> new RisorsaNonTrovataException("Cliente non trovato con ID: " + bigliettoDTO.getCliente().getId()));
        biglietto.setCliente(cliente);

        double calculatedPrezzoFinale = spettacolo.getPrezzoBaseBiglietto() - bigliettoDTO.getSconto();
        if (calculatedPrezzoFinale < 0)
        {
            calculatedPrezzoFinale = 0;
        }
        biglietto.setPrezzoFinale(calculatedPrezzoFinale);
        biglietto.setSconto(bigliettoDTO.getSconto());

        Biglietto nuovoBiglietto = bigliettoRepository.save(biglietto);

        return mapEntityToDTO(nuovoBiglietto);
    }

    @Override
    @Transactional
    public List<BigliettoDTO> acquistaBiglietti(AcquistoBigliettoRequestDTO requestDTO) 
    {
        Spettacolo spettacolo = spettacoloRepository.findById(requestDTO.getIdSpettacolo())
                .orElseThrow(() -> new RisorsaNonTrovataException("Spettacolo non trovato con ID: " + requestDTO.getIdSpettacolo()));

        Long clienteId = 1L;
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RisorsaNonTrovataException("Cliente non trovato con ID: " + clienteId));

        long postiOccupati = bigliettoRepository.countBySpettacolo(spettacolo);
        int capienzaSala = spettacolo.getSala().getCapienza();
        int postiDisponibili = capienzaSala - (int) postiOccupati;

        if (postiDisponibili < requestDTO.getQuantita())
        {
            throw new BadParametersException("Non ci sono abbastanza posti disponibili per questo spettacolo. Posti rimanenti: " + postiDisponibili);
        }

        List<Biglietto> bigliettiAcquistati = new ArrayList<>();
        double prezzoBase = spettacolo.getPrezzoBaseBiglietto();
        double scontoApplicato = 0.0;

        if (requestDTO.getIdTesseraFedelta() != null) 
        {
            scontoApplicato = 2.0;
        }

        double prezzoFinalePerBiglietto = prezzoBase - scontoApplicato;
        if (prezzoFinalePerBiglietto < 0)
        {
            prezzoFinalePerBiglietto = 0;
        }

        for (int i = 0; i < requestDTO.getQuantita(); i++) 
        {
            Biglietto biglietto = new Biglietto();
            biglietto.setSpettacolo(spettacolo);
            biglietto.setCliente(cliente);
            biglietto.setPrezzoFinale(prezzoFinalePerBiglietto);
            biglietto.setSconto(scontoApplicato); 
            bigliettiAcquistati.add(bigliettoRepository.save(biglietto));
        }

        return bigliettiAcquistati.stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BigliettoDTO updateBiglietto(Long id, BigliettoDTO bigliettoDTO) 
    {
        Biglietto existingBiglietto = bigliettoRepository.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Biglietto non trovato con id: " + id));

        if (bigliettoDTO.getPrezzoFinale() != null) 
        {
            existingBiglietto.setPrezzoFinale(bigliettoDTO.getPrezzoFinale());
        }
        existingBiglietto.setSconto(bigliettoDTO.getSconto());

        if (bigliettoDTO.getSpettacolo() != null && bigliettoDTO.getSpettacolo().getId() != null) 
        {
            Spettacolo spettacolo = spettacoloRepository.findById(bigliettoDTO.getSpettacolo().getId())
                    .orElseThrow(() -> new RisorsaNonTrovataException("Spettacolo non trovato con ID: " + bigliettoDTO.getSpettacolo().getId()));
            existingBiglietto.setSpettacolo(spettacolo);
        } 
        else 
        {
            existingBiglietto.setSpettacolo(null);
        }

        if (bigliettoDTO.getCliente() != null && bigliettoDTO.getCliente().getId() != null) 
        {
            Cliente cliente = clienteRepository.findById(bigliettoDTO.getCliente().getId())
                    .orElseThrow(() -> new RisorsaNonTrovataException("Cliente non trovato con ID: " + bigliettoDTO.getCliente().getId()));
            existingBiglietto.setCliente(cliente);
        } 
        else 
        {
            existingBiglietto.setCliente(null);
        }

        Biglietto updatedBiglietto = bigliettoRepository.save(existingBiglietto);
        return mapEntityToDTO(updatedBiglietto);
    }

    @Override
    @Transactional
    public void deleteBiglietto(Long id) 
    {
        if (!bigliettoRepository.existsById(id)) 
        {
            throw new RisorsaNonTrovataException("Biglietto non trovato con id: " + id);
        }
        bigliettoRepository.deleteById(id);
    }

    private BigliettoDTO mapEntityToDTO(Biglietto biglietto)
    {
        if (biglietto == null) return null;
        BigliettoDTO dto = modelMapper.map(biglietto, BigliettoDTO.class);

        dto.setSconto(biglietto.getSconto());

        if (biglietto.getSpettacolo() != null) 
        {
            dto.setSpettacolo(modelMapper.map(biglietto.getSpettacolo(), SpettacoloDTO.class));
        }

        if (biglietto.getCliente() != null) 
        {
            dto.setCliente(modelMapper.map(biglietto.getCliente(), ClienteDTO.class));
        }
        return dto;
    }

    private Biglietto mapDTOToEntity(BigliettoDTO bigliettoDTO) 
    {
        if (bigliettoDTO == null) return null;
        Biglietto biglietto = new Biglietto();
        modelMapper.map(bigliettoDTO, biglietto);
        biglietto.setSconto(bigliettoDTO.getSconto());
        return biglietto;
    }

    @SuppressWarnings("unused")
	private void updateEntityFromDTO(Biglietto existingBiglietto, BigliettoDTO bigliettoDTO)
    {
        if (existingBiglietto == null || bigliettoDTO == null) return;
        if (bigliettoDTO.getPrezzoFinale() != null) 
        {
            existingBiglietto.setPrezzoFinale(bigliettoDTO.getPrezzoFinale());
        }
        existingBiglietto.setSconto(bigliettoDTO.getSconto());
    }
}