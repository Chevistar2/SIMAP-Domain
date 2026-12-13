package com.simap.prestamos.infrastructure.adapters.out.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
public interface NotificacionJpaRepository extends JpaRepository<NotificacionEntity,Long>{boolean existsByPrestamoId(Long id);}
