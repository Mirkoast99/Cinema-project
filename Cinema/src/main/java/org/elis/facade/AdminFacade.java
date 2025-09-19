package org.elis.facade;

import org.elis.dto.*;
import java.util.*;

public interface AdminFacade
{
    List<AdminResponseDTO> getAllAdmins();
    AdminResponseDTO getAdminById(Long id);
    AdminResponseDTO createAdmin(AdminCreateRequestDTO adminDTO);
    AdminResponseDTO updateAdmin(Long id, AdminUpdateRequestDTO adminDTO);
    void deleteAdmin(Long id);
    Optional<AdminResponseDTO> findByUsername(String username);
    ImpiegatoResponseDTO createImpiegato(ImpiegatoCreateRequestDTO impiegatoDTO);
    ImpiegatoResponseDTO updateImpiegato(Long id, ImpiegatoUpdateRequestDTO impiegatoDTO);
    void deleteImpiegato(Long id);
    ClienteResponseDTO createCliente(ClienteCreateRequestDTO clienteDTO);
    ClienteResponseDTO updateCliente(Long id, ClienteUpdateRequestDTO clienteDTO);
    void deleteCliente(Long id);
    SalaDTO createSala(SalaDTO salaDTO);
    SalaDTO updateSala(Long id, SalaDTO salaDTO);
    void deleteSala(Long id);
}