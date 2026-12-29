package com.example.App.service;

import com.example.App.dto.direccion.DireccionRequestDto;
import com.example.App.dto.direccion.DireccionResponseDto;
import com.example.App.exception.BadRequestException;
import com.example.App.exception.ResourceNotFoundException;
import com.example.App.model.Direccion;
import com.example.App.model.Usuario;
import com.example.App.repository.DireccionRepository;
import com.example.App.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DireccionService {

    private final DireccionRepository direccionRepository;
    private final UsuarioRepository usuarioRepository;



    @Transactional(readOnly = true)
    public List<DireccionResponseDto> getDirecciones(String email){
        return direccionRepository.findDireccionesByEmail(email).stream()
                .map(DireccionResponseDto::fromEntity)
                .toList();
    }

    @Transactional
    public DireccionResponseDto save(DireccionRequestDto dto,String email){

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con el email: " + email));

        boolean esPrimera = !direccionRepository.existsByUsuarioIdAndActiva(usuario.getId(),true);

        String aliasLimpio = (dto.alias() != null && !dto.alias().isBlank()) ? dto.alias().trim() : null;



        Direccion direccion = Direccion.builder()
                .alias(aliasLimpio)
                .calle(dto.calle().trim())
                .ciudad(dto.ciudad().trim())
                .provincia(dto.provincia().trim())
                .codigoPostal(dto.codigoPostal().trim())
                .pais(dto.pais().trim())
                .esPrincipal(esPrimera)
                .usuario(usuario)
                .build();

        return DireccionResponseDto.fromEntity(direccionRepository.save(direccion));


    }

    @Transactional
    public DireccionResponseDto marcarPrincipal(Long direccionId, String email){

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con el email: " + email));

        Direccion direccion = direccionRepository.findById(direccionId)
                .orElseThrow(() -> new ResourceNotFoundException("Dirección no encontrada con el id: " +
                        direccionId));

        if (!direccion.getUsuario().getId().equals(usuario.getId())) {
            throw new BadRequestException("La dirección no pertenece al usuario autenticado");
        }
        if (!direccion.isActiva()
        ){
            throw new BadRequestException("La direccion no esta activa: "+direccionId);
        }
        if (direccion.isEsPrincipal()) {
            return DireccionResponseDto.fromEntity(direccion);
        }

        direccionRepository.findByUsuarioIdAndEsPrincipalTrue(usuario.getId())
                .ifPresent(anterior -> anterior.setEsPrincipal(false));

        direccion.setEsPrincipal(true);

        return DireccionResponseDto.fromEntity(direccionRepository.save(direccion));

    }

    @Transactional
    public void eliminarDireccion(Long direccionId,String email){

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con el email: " + email));

        Direccion direccion = direccionRepository.findById(direccionId)
                .orElseThrow(() -> new ResourceNotFoundException("Dirección no encontrada con el id: " +
                        direccionId));

        if (!direccion.getUsuario().getId().equals(usuario.getId())) {
            throw new BadRequestException("La dirección no pertenece al usuario autenticado");
        }
        if (!direccion.isActiva()
        ){
          return;

        }

        boolean esprincipal  = direccion.isEsPrincipal();

        if (esprincipal){
            direccionRepository.
                    findFirstByUsuarioIdAndActivaTrueAndIdNotOrderByIdDesc
                            (usuario.getId(),direccionId)
                    .ifPresent(nueva -> nueva.setEsPrincipal(true));
        }
        direccion.setEsPrincipal(false);
        direccion.setActiva(false);

    }

}
