package com.cdmx.accesorios.repository;

import com.cdmx.accesorios.model.Orden;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdenRepository extends JpaRepository<Orden, Long> {
}
