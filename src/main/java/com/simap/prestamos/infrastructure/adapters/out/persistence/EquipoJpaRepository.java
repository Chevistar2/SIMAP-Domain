package com.simap.prestamos.infrastructure.adapters.out.persistence;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EquipoJpaRepository extends JpaRepository<EquipoEntity,Long> {Optional<EquipoEntity> findByCodigo(String codigo);}
