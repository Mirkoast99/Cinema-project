package org.elis.service.impl;

import java.util.*;
import java.util.stream.Collectors;
import org.elis.dto.*;
import org.elis.model.*;
import org.elis.repository.AdminRepository;
import org.elis.service.AdminService;
import org.elis.exceptionhandler.exception.RisorsaNonTrovataException;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class AdminServiceImpl implements AdminService
{
    private final AdminRepository adminRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    public AdminServiceImpl(AdminRepository adminRepository, ModelMapper modelMapper, PasswordEncoder passwordEncoder)
    {
        this.adminRepository = adminRepository;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<AdminResponseDTO> getAllAdmins()
    {
        List<Admin> admins = adminRepository.findByRuolo(Ruolo.ADMIN);
        return admins.stream()
                .map(this::mapEntityToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AdminResponseDTO getAdminById(Long id)
    {
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Admin non trovato con id: " + id));
        return mapEntityToResponseDTO(admin);
    }

    @Override
    @Transactional
    public AdminResponseDTO createAdmin(AdminCreateRequestDTO adminDTO)
    {
        Admin admin = modelMapper.map(adminDTO, Admin.class);

        if (adminDTO.getRuolo() != null)
        {
            admin.setRuolo(Ruolo.valueOf(adminDTO.getRuolo()));
        }
        else
        {
            admin.setRuolo(Ruolo.ADMIN);
        }

        if (adminDTO.getPassword() != null && !adminDTO.getPassword().isEmpty())
        {
            admin.setPassword(passwordEncoder.encode(adminDTO.getPassword()));
        }
        else
        {
            throw new IllegalArgumentException("Password non fornita per la creazione admin.");
        }

        Admin nuovoAdmin = adminRepository.save(admin);

        return mapEntityToResponseDTO(nuovoAdmin);
    }

    @Override
    @Transactional
    public AdminResponseDTO updateAdmin(Long id, AdminUpdateRequestDTO adminDTO)
    {
        Admin existingAdmin = adminRepository.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Admin non trovato con id: " + id));

        if (adminDTO.getNome() != null) existingAdmin.setNome(adminDTO.getNome());
        if (adminDTO.getCognome() != null) existingAdmin.setCognome(adminDTO.getCognome());
        if (adminDTO.getUsername() != null) existingAdmin.setUsername(adminDTO.getUsername());
        if (adminDTO.getDataNascita() != null) existingAdmin.setDataNascita(adminDTO.getDataNascita());
        if (adminDTO.getDipartimento() != null) existingAdmin.setDipartimento(adminDTO.getDipartimento());
        if (adminDTO.getPrivilegi() != null) existingAdmin.setPrivilegi(adminDTO.getPrivilegi());

        if (adminDTO.getPassword() != null && !adminDTO.getPassword().isEmpty())
        {
            existingAdmin.setPassword(passwordEncoder.encode(adminDTO.getPassword()));
        }

        Admin adminAggiornato = adminRepository.save(existingAdmin);
        return mapEntityToResponseDTO(adminAggiornato);
    }

    @Override
    @Transactional
    public void deleteAdmin(Long id)
    {
        if (!adminRepository.existsById(id))
        {
            throw new RisorsaNonTrovataException("Admin non trovato con id: " + id);
        }
        adminRepository.deleteById(id);
    }

    @Override
    public Optional<AdminResponseDTO> findByUsername(String username)
    {
        Optional<Admin> admin = adminRepository.findByUsername(username);
        return admin.map(this::mapEntityToResponseDTO);
    }

    private AdminResponseDTO mapEntityToResponseDTO(Admin admin)
    {
        if (admin == null) return null;
        AdminResponseDTO dto = modelMapper.map(admin, AdminResponseDTO.class);
        if (admin.getRuolo() != null)
        {
            dto.setRuolo(admin.getRuolo().name());
        }
        return dto;
    }
}