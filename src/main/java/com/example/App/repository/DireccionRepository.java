package com.example.App.repository;

import com.example.App.model.Direccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DireccionRepository  extends JpaRepository<Direccion,Long> {

    @Query("SELECT d FROM Direccion d WHERE d.usuario.email = :email ORDER BY d.esPrincipal DESC, d.id DESC")
    List<Direccion> findDireccionesByEmail(@Param("email") String email);

    boolean existsByUsuarioId(Long id);

    Optional<Direccion> findByUsuarioIdAndEsPrincipalTrue(Long id);
}
