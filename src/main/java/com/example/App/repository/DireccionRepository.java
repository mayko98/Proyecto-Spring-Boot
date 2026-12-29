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


    // devolver todas las direcciones activas de un email concreto
    @Query("SELECT d FROM Direccion d WHERE d.usuario.email = :email AND d.activa = true ORDER BY d.esPrincipal DESC, d.id DESC ")
    List<Direccion> findDireccionesByEmail(@Param("email") String email);


    // saber si hay alguna direccion activa en la tabla
    boolean existsByUsuarioIdAndActiva(Long id, boolean activa);


    // buscamos un direccion principal para establecerla a false
    Optional<Direccion> findByUsuarioIdAndEsPrincipalTrue(Long id);


    // Buscar la dirección activa más reciente de un usuario (excluyendo la eliminada) para ascenderla a principal
    Optional<Direccion> findFirstByUsuarioIdAndActivaTrueAndIdNotOrderByIdDesc(Long usuarioid, Long direccionid);

}
