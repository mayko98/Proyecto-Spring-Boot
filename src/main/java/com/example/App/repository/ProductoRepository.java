package com.example.App.repository;

import com.example.App.model.Producto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto,Long> {

        Optional<Producto> findByCodigoReferencia(String codigoReferee);

        boolean existsByCodigoReferencia(String codigoReferencia);


        @EntityGraph(attributePaths = "categorias")
        List<Producto> findAllByActivoTrue();
}
