package com.saludo.mssaludo.repository;

import com.saludo.mssaludo.model.Carro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/** JpaSpecificationExecutor permite las consultas con filtros dinámicos (ver CarroSpecs). */
public interface CarroRepository extends JpaRepository<Carro, Integer>, JpaSpecificationExecutor<Carro> {
}
