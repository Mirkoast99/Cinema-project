package org.elis.facade.impl;

import org.elis.dto.AdminCreateRequestDTO;
import org.elis.dto.AdminResponseDTO;
import org.elis.dto.AdminUpdateRequestDTO;
import org.elis.dto.ClienteCreateRequestDTO;
import org.elis.dto.ClienteUpdateRequestDTO;
import org.elis.dto.ImpiegatoCreateRequestDTO;
import org.elis.dto.ImpiegatoUpdateRequestDTO;
import org.elis.dto.ClienteResponseDTO;
import org.elis.dto.ImpiegatoResponseDTO;
import org.elis.dto.SalaDTO;
import org.elis.facade.AdminFacade;
import org.elis.service.AdminService;
import org.elis.service.ClienteService;
import org.elis.service.ImpiegatoService;
import org.elis.service.SalaService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class AdminFacadeImpl implements AdminFacade
{
    private final AdminService adminService;
    private final ImpiegatoService impiegatoService;
    private final ClienteService clienteService;
    private final SalaService salaService;

    public AdminFacadeImpl(AdminService adminService, ImpiegatoService impiegatoService, ClienteService clienteService, SalaService salaService) 
    {
        this.adminService = adminService;
        this.impiegatoService = impiegatoService;
        this.clienteService = clienteService;
        this.salaService = salaService;
    }

    @Override
    public List<AdminResponseDTO> getAllAdmins() 
    {
        return adminService.getAllAdmins();
    }

    @Override
    public AdminResponseDTO getAdminById(Long id) 
    {
        return adminService.getAdminById(id);
    }

    @Override
    public AdminResponseDTO createAdmin(AdminCreateRequestDTO adminDTO) 
    {
        return adminService.createAdmin(adminDTO);
    }

    @Override
    public AdminResponseDTO updateAdmin(Long id, AdminUpdateRequestDTO adminDTO)
    {
        return adminService.updateAdmin(id, adminDTO);
    }

    @Override
    public void deleteAdmin(Long id)
    {
        adminService.deleteAdmin(id);
    }

    @Override
    public Optional<AdminResponseDTO> findByUsername(String username) 
    {
        return adminService.findByUsername(username);
    }

    @Override
    public ImpiegatoResponseDTO createImpiegato(ImpiegatoCreateRequestDTO impiegatoDTO) 
    {
        return impiegatoService.createImpiegato(impiegatoDTO);
    }

    @Override
    public ImpiegatoResponseDTO updateImpiegato(Long id, ImpiegatoUpdateRequestDTO impiegatoDTO)
    { 
        return impiegatoService.updateImpiegato(id, impiegatoDTO);
    }

    @Override
    public void deleteImpiegato(Long id)
    {
        impiegatoService.deleteImpiegato(id);
    }

    @Override
    public ClienteResponseDTO createCliente(ClienteCreateRequestDTO clienteDTO) 
    {
        return clienteService.createCliente(clienteDTO);
    }

    @Override
    public ClienteResponseDTO updateCliente(Long id, ClienteUpdateRequestDTO clienteDTO) 
    {
        return clienteService.updateCliente(id, clienteDTO);
    }

    @Override
    public void deleteCliente(Long id)
    {
        clienteService.deleteCliente(id);
    }

    @Override
    public SalaDTO createSala(SalaDTO salaDTO)
    {
        return salaService.createSala(salaDTO);
    }

    @Override
    public SalaDTO updateSala(Long id, SalaDTO salaDTO) 
    {
        return salaService.updateSala(id, salaDTO);
    }

    @Override
    public void deleteSala(Long id) 
    {
        salaService.deleteSala(id);
    }
}