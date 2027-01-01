package com.example.App.repository;

import com.example.App.model.EstadoPedido;
import com.example.App.model.Pedido;
import com.example.App.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido,Long> {
    List<Pedido> findByUsuarioId(Long id);
    List<Pedido> findByUsuarioEmailOrderByFechaPedidoDesc(String email);

    @Query("""
        SELECT  COUNT(p) > 0 
        FROM Pedido p
        WHERE p.usuario.id = :usuarioId AND p.estadoPedido IN :ESTADOS
""")
    boolean algunpedidosegunestados(Long usuarioId, List<EstadoPedido> ESTADOS);
}
