package org.elis.service.impl;

import java.util.*;
import java.util.stream.Collectors;
import org.elis.dto.*;
import org.elis.model.*;
import org.elis.repository.*;
import org.elis.service.ClienteService;
import org.elis.exceptionhandler.exception.RisorsaNonTrovataException;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class ClienteServiceImpl implements ClienteService
{
    private final ClienteRepository clienteRepository;
    private final ModelMapper modelMapper;
    private final TesseraFedeltaRepository tesseraFedeltaRepository;
    private final PasswordEncoder passwordEncoder;
    private final BigliettoRepository bigliettoRepository;
    private final OrdineRepository ordineRepository;

    public ClienteServiceImpl(ClienteRepository clienteRepository, ModelMapper modelMapper, TesseraFedeltaRepository tesseraFedeltaRepository, PasswordEncoder passwordEncoder, BigliettoRepository bigliettoRepository, OrdineRepository ordineRepository)
    {
        this.clienteRepository = clienteRepository;
        this.modelMapper = modelMapper;
        this.tesseraFedeltaRepository = tesseraFedeltaRepository;
        this.passwordEncoder = passwordEncoder;
        this.bigliettoRepository = bigliettoRepository;
        this.ordineRepository = ordineRepository;
    }

    @Override
    public List<ClienteResponseDTO> getAllClienti()
    {
        List<Cliente> clientes = clienteRepository.findByRuolo(Ruolo.CLIENTE);
        return clientes.stream()
                .map(this::mapEntityToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ClienteResponseDTO getClienteById(Long id)
    {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Cliente non trovato con id: " + id));
        return mapEntityToResponseDTO(cliente);
    }

    @Override
    @Transactional
    public ClienteResponseDTO createCliente(ClienteCreateRequestDTO clienteDTO)
    {
        Cliente cliente = modelMapper.map(clienteDTO, Cliente.class);

        if (clienteDTO.getRuolo() != null)
        {
            cliente.setRuolo(Ruolo.valueOf(clienteDTO.getRuolo().toUpperCase()));
        }
        else
        {
            cliente.setRuolo(Ruolo.CLIENTE);
        }

        if (clienteDTO.getPassword() != null && !clienteDTO.getPassword().isEmpty())
        {
            cliente.setPassword(passwordEncoder.encode(clienteDTO.getPassword()));
        }
        else
        {
            throw new IllegalArgumentException("Password non fornita per la creazione cliente.");
        }

        if (clienteDTO.getTesseraFedelta() != null)
        {
            TesseraFedeltaDTO tesseraDTO = clienteDTO.getTesseraFedelta();
            TesseraFedelta tesseraFedelta = tesseraFedeltaRepository.findByCodiceTesseraIgnoreCase(tesseraDTO.getCodiceTessera())
                    .orElseGet(() ->
                    {
                        TesseraFedelta nuovaTessera = modelMapper.map(tesseraDTO, TesseraFedelta.class);
                        nuovaTessera.setCliente(cliente);
                        return nuovaTessera;
                    });
            cliente.setTesseraFedelta(tesseraFedelta);
            if (tesseraFedelta.getCliente() == null)
            {
                tesseraFedelta.setCliente(cliente);
            }
        }
        Cliente nuovoCliente = clienteRepository.save(cliente);
        return mapEntityToResponseDTO(nuovoCliente);
    }

    @Override
    @Transactional
    public ClienteResponseDTO updateCliente(Long id, ClienteUpdateRequestDTO clienteDTO)
    {
        Cliente existingCliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Cliente non trovato con id: " + id));

        if (clienteDTO.getNome() != null) existingCliente.setNome(clienteDTO.getNome());
        if (clienteDTO.getCognome() != null) existingCliente.setCognome(clienteDTO.getCognome());
        if (clienteDTO.getUsername() != null) existingCliente.setUsername(clienteDTO.getUsername());
        if (clienteDTO.getDataNascita() != null) existingCliente.setDataNascita(clienteDTO.getDataNascita());
        if (clienteDTO.getPassword() != null && !clienteDTO.getPassword().isEmpty())
        {
            existingCliente.setPassword(passwordEncoder.encode(clienteDTO.getPassword()));
        }

        if (clienteDTO.getTesseraFedelta() != null)
        {
            TesseraFedeltaDTO tesseraDTO = clienteDTO.getTesseraFedelta();

            if (tesseraDTO.getId() != null)
            {
                TesseraFedelta existingTessera = tesseraFedeltaRepository.findById(tesseraDTO.getId())
                        .orElseThrow(() -> new RisorsaNonTrovataException("Tessera Fedelta non trovata con ID: " + tesseraDTO.getId()));
                modelMapper.map(tesseraDTO, existingTessera);
                existingCliente.setTesseraFedelta(existingTessera);
                if (existingTessera.getCliente() == null || !existingTessera.getCliente().getId().equals(existingCliente.getId()))
                {
                    existingTessera.setCliente(existingCliente);
                }
            }
            else
            {
                if (existingCliente.getTesseraFedelta() != null)
                {
                    throw new IllegalArgumentException("Cliente ha già una tessera fedelta. Impossibile crearne una nuova senza ID nell'update.");
                }
                TesseraFedelta nuovaTessera = modelMapper.map(tesseraDTO, TesseraFedelta.class);
                nuovaTessera.setCliente(existingCliente);
                existingCliente.setTesseraFedelta(nuovaTessera);
            }
        }
        else
        {
            if (existingCliente.getTesseraFedelta() != null)
            {
                TesseraFedelta tesseraDaCancellare = existingCliente.getTesseraFedelta();
                existingCliente.setTesseraFedelta(null);
                tesseraFedeltaRepository.delete(tesseraDaCancellare);
            }
        }

        Cliente clienteAggiornato = clienteRepository.save(existingCliente);
        return mapEntityToResponseDTO(clienteAggiornato);
    }

    @Override
    @Transactional
    public void deleteCliente(Long id)
    {
        Cliente clienteToDelete = clienteRepository.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Cliente non trovato con id: " + id));

        ordineRepository.deleteByUtente(clienteToDelete);
        bigliettoRepository.deleteByCliente(clienteToDelete);
        
        if (clienteToDelete.getTesseraFedelta() != null) 
        {
            clienteToDelete.setTesseraFedelta(null);
        }

        clienteRepository.delete(clienteToDelete);
    }

    @Override
    public Optional<ClienteResponseDTO> findByUsername(String username)
    {
        Optional<Cliente> cliente = clienteRepository.findByUsername(username);
        return cliente.map(this::mapEntityToResponseDTO);
    }

    @Override
    public Optional<ClienteResponseDTO> findByTesseraFedeltaCodiceTessera(String codiceTessera)
    {
        Optional<Cliente> cliente = clienteRepository.findByTesseraFedeltaCodiceTessera(codiceTessera);
        return cliente.map(this::mapEntityToResponseDTO);
    }

    @Override
    public List<ClienteResponseDTO> findByDataNascitaBefore(java.time.LocalDate data)
    {
        List<Cliente> clientes = clienteRepository.findByDataNascitaBefore(data);
        return clientes.stream()
                .map(this::mapEntityToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClienteResponseDTO> findByTesseraFedeltaIsNotNull()
    {
        List<Cliente> clientes = clienteRepository.findByTesseraFedeltaIsNotNull();
        return clientes.stream()
                .map(this::mapEntityToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClienteResponseDTO> findByTesseraFedeltaIsNull()
    {
        List<Cliente> clientes = clienteRepository.findByTesseraFedeltaIsNull();
        return clientes.stream()
                .map(this::mapEntityToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProfiloUtenteDTO updateProfilo(Long idCliente, ProfiloUtenteDTO profiloDTO)
    {
        Cliente existingCliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new RisorsaNonTrovataException("Cliente non trovato con id: " + idCliente));

        if (profiloDTO.getNome() != null)
        {
            existingCliente.setNome(profiloDTO.getNome());
        }
        if (profiloDTO.getCognome() != null) 
        {
            existingCliente.setCognome(profiloDTO.getCognome());
        }
        if (profiloDTO.getUsername() != null) 
        {
            existingCliente.setUsername(profiloDTO.getUsername());
        }
        if (profiloDTO.getDataNascita() != null) 
        {
            existingCliente.setDataNascita(profiloDTO.getDataNascita());
        }

        if (profiloDTO.getRuolo() != null) 
        {
            try 
            {
                Ruolo newRuolo = Ruolo.valueOf(profiloDTO.getRuolo().toUpperCase());
                existingCliente.setRuolo(newRuolo);
            } 
            catch (IllegalArgumentException e)
            {
                throw new IllegalArgumentException("Ruolo non valido: '" + profiloDTO.getRuolo() + "'. Ruoli consentiti: " + Arrays.toString(Ruolo.values()));
            }
        }

        Cliente updatedCliente = clienteRepository.save(existingCliente);

        return modelMapper.map(updatedCliente, ProfiloUtenteDTO.class);
    }

    @Override
    public StoricoAcquistiDTO getStoricoAcquisti(Long idCliente)
    {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new RisorsaNonTrovataException("Cliente non trovato con id: " + idCliente));

        List<Biglietto> biglietti = bigliettoRepository.findByCliente(cliente);

        StoricoAcquistiDTO storicoDTO = new StoricoAcquistiDTO();
        storicoDTO.setIdCliente(cliente.getId());
        storicoDTO.setUsernameCliente(cliente.getUsername());

        List<BigliettoDTO> bigliettiDTO = biglietti.stream()
                .map(this::mapBigliettoEntityToDTO)
                .collect(Collectors.toList());
        storicoDTO.setBigliettiAcquistati(bigliettiDTO);

        storicoDTO.setNumeroTotaleBiglietti(biglietti.size());
        double totaleSpeso = biglietti.stream()
                .mapToDouble(Biglietto::getPrezzoFinale)
                .sum();
        storicoDTO.setTotaleSpeso(totaleSpeso);

        return storicoDTO;
    }

    private ClienteResponseDTO mapEntityToResponseDTO(Cliente cliente)
    {
        if (cliente == null) return null;
        ClienteResponseDTO dto = modelMapper.map(cliente, ClienteResponseDTO.class);
        if (cliente.getRuolo() != null)
        {
            dto.setRuolo(cliente.getRuolo().name());
        }
        return dto;
    }

    private BigliettoDTO mapBigliettoEntityToDTO(Biglietto biglietto)
    {
        if (biglietto == null) return null;
        return modelMapper.map(biglietto, BigliettoDTO.class);
    }
}