package org.elis.repository;

import org.elis.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BigliettoRepository extends JpaRepository<Biglietto, Long> 
{
	Optional<Biglietto> findById(Long id);
    List<Biglietto> findBySpettacolo(Spettacolo spettacolo);
    List<Biglietto> findByCliente(Cliente cliente);
    void deleteByCliente(Cliente cliente);
    List<Biglietto> findBySpettacoloId(Long spettacoloId);
    List<Biglietto> findByClienteId(Long clienteId);
    Long countBySpettacoloId(Long spettacoloId);
	List<Biglietto> findBySpettacoloDataOraBetween(LocalDateTime atStartOfDay, LocalDateTime atTime);
	int countBySpettacolo(Spettacolo spettacolo);
}