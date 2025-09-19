package org.elis.service.impl;

import org.elis.dto.*;
import org.elis.exceptionhandler.exception.RisorsaNonTrovataException;
import org.elis.model.*;
import org.elis.repository.*;
import org.elis.service.UtenteService;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class UtenteServiceImpl implements UtenteService {

    private final UtenteRepository utenteRepository;
    private final BigliettoRepository bigliettoRepository;
    private final TesseraFedeltaRepository tesseraFedeltaRepository;
    private final ClienteRepository clienteRepository;
    private final ImpiegatoRepository impiegatoRepository;
    private final AdminRepository adminRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    public UtenteServiceImpl(UtenteRepository utenteRepository, BigliettoRepository bigliettoRepository,
                             TesseraFedeltaRepository tesseraFedeltaRepository,
                             ModelMapper modelMapper, PasswordEncoder passwordEncoder,
                             ClienteRepository clienteRepository,
                             ImpiegatoRepository impiegatoRepository,
                             AdminRepository adminRepository) {
        this.utenteRepository = utenteRepository;
        this.bigliettoRepository = bigliettoRepository;
        this.tesseraFedeltaRepository = tesseraFedeltaRepository;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
        this.clienteRepository = clienteRepository;
        this.impiegatoRepository = impiegatoRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    public List<UtenteResponseDTO> getAllUtenti() {
        return utenteRepository.findAll().stream()
                .map(this::mapEntityToResponseDTO)
                .toList();
    }

    @Override
    public UtenteResponseDTO getUtenteById(Long id) {
        Utente utente = utenteRepository.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Utente non trovato con id: " + id));
        return mapEntityToResponseDTO(utente);
    }

    @Override
    @Transactional
    public UtenteResponseDTO createUtente(UtenteCreateRequestDTO utenteDTO) {
        if (utenteRepository.existsByUsername(utenteDTO.getUsername())) {
            throw new IllegalArgumentException("Username già in uso: " + utenteDTO.getUsername());
        }

        Utente utente;
        Ruolo ruolo = Ruolo.valueOf(utenteDTO.getRuolo().toUpperCase());

        switch (ruolo) {
            case CLIENTE:
                Cliente cliente = modelMapper.map(utenteDTO, Cliente.class);
                cliente.setPassword(passwordEncoder.encode(utenteDTO.getPassword()));
                if (utenteDTO instanceof ClienteCreateRequestDTO clienteCreateDTO) {
                    if (clienteCreateDTO.getTesseraFedelta() != null) {
                        TesseraFedelta tessera = modelMapper.map(clienteCreateDTO.getTesseraFedelta(), TesseraFedelta.class);
                        tessera.setCliente(cliente);
                        cliente.setTesseraFedelta(tessera);
                    }
                }
                utente = clienteRepository.save(cliente);
                break;
            case IMPIEGATO:
                Impiegato impiegato = modelMapper.map(utenteDTO, Impiegato.class);
                impiegato.setPassword(passwordEncoder.encode(utenteDTO.getPassword()));
                utente = impiegatoRepository.save(impiegato);
                break;
            case ADMIN:
                Admin admin = modelMapper.map(utenteDTO, Admin.class);
                admin.setPassword(passwordEncoder.encode(utenteDTO.getPassword()));
                utente = adminRepository.save(admin);
                break;
            default:
                throw new IllegalArgumentException("Ruolo non valido: " + utenteDTO.getRuolo());
        }
        return mapEntityToResponseDTO(utente);
    }

    @Override
    @Transactional
    public UtenteResponseDTO updateUtente(Long id, UtenteUpdateRequestDTO utenteDTO) {
        Utente existingUtente = utenteRepository.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Utente non trovato con id: " + id));

        // If the role is changing, call changeUserRole
        if (utenteDTO.getRuolo() != null && !utenteDTO.getRuolo().equals(existingUtente.getRuolo().name())) {
            return changeUserRole(id, utenteDTO.getRuolo(), utenteDTO);
        }

        // If only data is changing within the same role
        Utente updated = applyUpdatesToExistingUser(existingUtente, utenteDTO);
        return mapEntityToResponseDTO(utenteRepository.save(updated));
    }

    @Override
    @Transactional
    public void deleteUtente(Long id) {
        Utente utenteToDelete = utenteRepository.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Utente non trovato con id: " + id));

        // Handle associated entities (Biglietti, TesseraFedelta) before deleting the user.
        // This is crucial if cascade types are not fully set on the Utente entity
        // or if you have specific business logic for deletions.
        if (utenteToDelete instanceof Cliente cliente) {
            bigliettoRepository.deleteByCliente(cliente);
            if (cliente.getTesseraFedelta() != null) {
                tesseraFedeltaRepository.delete(cliente.getTesseraFedelta());
            }
        }
        // Deleting the base Utente entity. With JOINED strategy,
        // and proper cascade settings on the entity mappings,
        // this should also delete the corresponding subclass row.
        utenteRepository.delete(utenteToDelete);
    }

    @Override
    public Optional<UtenteResponseDTO> findByUsername(String username) {
        return utenteRepository.findByUsername(username)
                .map(this::mapEntityToResponseDTO);
    }

    @Override
    public List<BigliettoDTO> getBigliettiAcquistati(Long idUtente) {
        Utente utente = utenteRepository.findById(idUtente)
                .orElseThrow(() -> new RisorsaNonTrovataException("Utente non trovato con id: " + idUtente));

        if (!(utente instanceof Cliente cliente)) {
            throw new IllegalArgumentException("L'utente con id " + idUtente + " non è un cliente.");
        }

        return cliente.getBigliettiAcquistati().stream()
                .map(biglietto -> modelMapper.map(biglietto, BigliettoDTO.class))
                .toList();
    }

    @Override
    public List<UtenteResponseDTO> searchByNomeECognome(String nome, String cognome) {
        List<Utente> utenti;
        if (nome != null && cognome != null) {
            utenti = utenteRepository.findByNomeContainingIgnoreCaseAndCognomeContainingIgnoreCase(nome, cognome);
        } else if (nome != null) {
            utenti = utenteRepository.findByNomeContainingIgnoreCase(nome);
        } else if (cognome != null) {
            utenti = utenteRepository.findByCognomeContainingIgnoreCase(cognome);
        } else {
            return Collections.emptyList();
        }
        return utenti.stream()
                .map(this::mapEntityToResponseDTO)
                .toList();
    }

    @Override
    public List<UtenteResponseDTO> findByDataNascitaBefore(LocalDate data) {
        return utenteRepository.findByDataNascitaBefore(data).stream()
                .map(this::mapEntityToResponseDTO)
                .toList();
    }

    @Override
    public List<UtenteResponseDTO> findByDataNascitaAfter(LocalDate data) {
        return utenteRepository.findByDataNascitaAfter(data).stream()
                .map(this::mapEntityToResponseDTO)
                .toList();
    }

    @Override
    public List<UtenteResponseDTO> findByDataNascitaBetween(LocalDate from, LocalDate to) {
        return utenteRepository.findByDataNascitaBetween(from, to).stream()
                .map(this::mapEntityToResponseDTO)
                .toList();
    }

    @Override
    public List<UtenteResponseDTO> searchUtenti(String q) {
        return utenteRepository.searchUtenti(q).stream()
                .map(this::mapEntityToResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public UtenteResponseDTO changeUserRole(Long userId, String newRoleName, UtenteUpdateRequestDTO updateDTO) {
        Utente existingUtente = utenteRepository.findById(userId)
                .orElseThrow(() -> new RisorsaNonTrovataException("Utente non trovato con id: " + userId));

        Ruolo oldRole = existingUtente.getRuolo();
        Ruolo newRole = Ruolo.valueOf(newRoleName.toUpperCase());

        // If the role is the same, just apply updates and save
        if (oldRole.equals(newRole)) {
            Utente updated = applyUpdatesToExistingUser(existingUtente, updateDTO);
            return mapEntityToResponseDTO(utenteRepository.save(updated));
        }

        // --- Role is changing, proceed with deletion and recreation ---

        // Step 1: Handle associated entities before deleting the base user.
        // This is important for objects not covered by cascade/orphanRemoval
        // or if specific business rules apply.
        if (existingUtente instanceof Cliente cliente) {
            bigliettoRepository.deleteByCliente(cliente);
            if (cliente.getTesseraFedelta() != null) {
                tesseraFedeltaRepository.delete(cliente.getTesseraFedelta());
            }
        }
        // Note: For Impiegato/Admin, if they have specific entities with `orphanRemoval = true`
        // or `cascade = CascadeType.REMOVE`, they will be handled automatically.
        // Otherwise, add similar explicit deletion logic here.

        // Step 2: Delete the existing base Utente entity.
        // This will also delete the corresponding subclass row due to JOINED strategy and relationships.
        utenteRepository.delete(existingUtente);

        // Step 3: Create a brand new instance of the desired subclass.
        // DO NOT set the ID manually. Let the database assign a new one.
        Utente newUtente;
        switch (newRole) {
            case CLIENTE:
                Cliente newCliente = new Cliente();
                // Map common fields from DTO to the new entity
                modelMapper.map(updateDTO, newCliente);
                // Handle password separately (hash it)
                newCliente.setPassword(passwordEncoder.encode(updateDTO.getPassword() != null ? updateDTO.getPassword() : "default_password_if_not_provided")); // Provide a default if not in updateDTO
                newCliente.setRuolo(Ruolo.CLIENTE); // Ensure role is set correctly

                if (updateDTO instanceof ClienteUpdateRequestDTO clienteUpdateDTO && clienteUpdateDTO.getTesseraFedelta() != null) {
                    TesseraFedelta nuovaTessera = modelMapper.map(clienteUpdateDTO.getTesseraFedelta(), TesseraFedelta.class);
                    nuovaTessera.setCliente(newCliente);
                    newCliente.setTesseraFedelta(nuovaTessera);
                }
                newUtente = clienteRepository.save(newCliente);
                break;
            case IMPIEGATO:
                Impiegato newImpiegato = new Impiegato();
                modelMapper.map(updateDTO, newImpiegato);
                newImpiegato.setPassword(passwordEncoder.encode(updateDTO.getPassword() != null ? updateDTO.getPassword() : "default_password_if_not_provided"));
                newImpiegato.setRuolo(Ruolo.IMPIEGATO);

                if (updateDTO instanceof ImpiegatoUpdateRequestDTO impiegatoUpdateDTO) {
                    newImpiegato.setMatricola(impiegatoUpdateDTO.getMatricola());
                    newImpiegato.setUfficio(impiegatoUpdateDTO.getUfficio());
                }
                newUtente = impiegatoRepository.save(newImpiegato);
                break;
            case ADMIN:
                Admin newAdmin = new Admin();
                modelMapper.map(updateDTO, newAdmin);
                newAdmin.setPassword(passwordEncoder.encode(updateDTO.getPassword() != null ? updateDTO.getPassword() : "default_password_if_not_provided"));
                newAdmin.setRuolo(Ruolo.ADMIN);

                if (updateDTO instanceof AdminUpdateRequestDTO adminUpdateDTO) {
                    newAdmin.setDipartimento(adminUpdateDTO.getDipartimento());
                    newAdmin.setPrivilegi(adminUpdateDTO.getPrivilegi());
                }
                newUtente = adminRepository.save(newAdmin);
                break;
            default:
                throw new IllegalArgumentException("Ruolo non valido: " + newRoleName);
        }
        return mapEntityToResponseDTO(newUtente);
    }

    private Utente applyUpdatesToExistingUser(Utente existingUtente, UtenteUpdateRequestDTO utenteDTO) {
        if (utenteDTO.getNome() != null) {
            existingUtente.setNome(utenteDTO.getNome());
        }
        if (utenteDTO.getCognome() != null) {
            existingUtente.setCognome(utenteDTO.getCognome());
        }
        if (utenteDTO.getUsername() != null && !utenteDTO.getUsername().equals(existingUtente.getUsername())) {
            if (utenteRepository.existsByUsername(utenteDTO.getUsername())) {
                throw new IllegalArgumentException("Username già in uso: " + utenteDTO.getUsername());
            }
            existingUtente.setUsername(utenteDTO.getUsername());
        }
        if (utenteDTO.getPassword() != null && !utenteDTO.getPassword().isEmpty()) {
            existingUtente.setPassword(passwordEncoder.encode(utenteDTO.getPassword()));
        }
        if (utenteDTO.getDataNascita() != null) {
            existingUtente.setDataNascita(utenteDTO.getDataNascita());
        }
        // Important: Ensure the role is set if it's explicitly provided in the DTO,
        // even if it's the same role, to maintain consistency.
        if (utenteDTO.getRuolo() != null) {
            existingUtente.setRuolo(Ruolo.valueOf(utenteDTO.getRuolo().toUpperCase()));
        }
        return existingUtente;
    }

    private UtenteResponseDTO mapEntityToResponseDTO(Utente utente) {
        if (utente == null) {
            return null;
        }

        // Map common fields from Utente to UtenteResponseDTO
        UtenteResponseDTO dto = modelMapper.map(utente, UtenteResponseDTO.class);

        // Map specific fields based on the actual type of the Utente
        if (utente instanceof Cliente cliente) {
            ClienteResponseDTO clienteDTO = modelMapper.map(cliente, ClienteResponseDTO.class);
            if (cliente.getTesseraFedelta() != null) {
                clienteDTO.setTesseraFedelta(modelMapper.map(cliente.getTesseraFedelta(), TesseraFedeltaDTO.class));
            }
            // Ensure the common fields are mapped, ModelMapper should handle this,
            // but explicit mapping ensures correctness.
            clienteDTO.setId(dto.getId());
            clienteDTO.setNome(dto.getNome());
            clienteDTO.setCognome(dto.getCognome());
            clienteDTO.setUsername(dto.getUsername());
            clienteDTO.setDataNascita(dto.getDataNascita());
            clienteDTO.setRuolo(dto.getRuolo()); // Ensure role is correctly mapped to the DTO
            return clienteDTO;
        } else if (utente instanceof Impiegato impiegato) {
            ImpiegatoResponseDTO impiegatoDTO = modelMapper.map(impiegato, ImpiegatoResponseDTO.class);
            impiegatoDTO.setId(dto.getId());
            impiegatoDTO.setNome(dto.getNome());
            impiegatoDTO.setCognome(dto.getCognome());
            impiegatoDTO.setUsername(dto.getUsername());
            impiegatoDTO.setDataNascita(dto.getDataNascita());
            impiegatoDTO.setRuolo(dto.getRuolo());
            return impiegatoDTO;
        } else if (utente instanceof Admin admin) {
            AdminResponseDTO adminDTO = modelMapper.map(admin, AdminResponseDTO.class);
            adminDTO.setId(dto.getId());
            adminDTO.setNome(dto.getNome());
            adminDTO.setCognome(dto.getCognome());
            adminDTO.setUsername(dto.getUsername());
            adminDTO.setDataNascita(dto.getDataNascita());
            adminDTO.setRuolo(dto.getRuolo());
            return adminDTO;
        }
        return dto;
    }
}