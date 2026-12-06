package com.tienda.repository;

import com.tienda.domain.Categoria;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    // Spring Data arma la consulta a partir del nombre del método (activo = true)
    public List<Categoria> findByActivoTrue();
}
