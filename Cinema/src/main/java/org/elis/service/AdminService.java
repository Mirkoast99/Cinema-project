package org.elis.service;

import org.elis.dto.AdminCreateRequestDTO;
import org.elis.dto.AdminResponseDTO;
import org.elis.dto.AdminUpdateRequestDTO;
import java.util.List;
import java.util.Optional;

public interface AdminService 
{
    List<AdminResponseDTO> getAllAdmins();
    AdminResponseDTO getAdminById(Long id);
    AdminResponseDTO createAdmin(AdminCreateRequestDTO adminDTO);
    AdminResponseDTO updateAdmin(Long id, AdminUpdateRequestDTO adminDTO);
    void deleteAdmin(Long id);
    Optional<AdminResponseDTO> findByUsername(String username);
}