package br.edu.iftm.api.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.iftm.api.entity.Venda;

public interface VendaRepository extends JpaRepository<Venda, Long> {
    @Override
    @EntityGraph(attributePaths = {"itens", "itens.produto", "itens.produto.categoria"})
    List<Venda> findAll();

    @Override
    @EntityGraph(attributePaths = {"itens", "itens.produto", "itens.produto.categoria"})
    Optional<Venda> findById(Long id);

    List<Venda> findByUsuarioId(Long usuarioId);
}
