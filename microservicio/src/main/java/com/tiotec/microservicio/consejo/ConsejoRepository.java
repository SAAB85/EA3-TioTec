package com.tiotec.microservicio.consejo;

import org.springframework.data.jpa.repository.JpaRepository;

// Repositorio JPA de consejos
public interface ConsejoRepository extends JpaRepository<Consejo, Long> {
}
