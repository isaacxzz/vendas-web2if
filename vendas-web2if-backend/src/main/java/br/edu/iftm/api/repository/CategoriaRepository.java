package br.edu.iftm.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.iftm.api.entity.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNomeIgnoreCase(String nome);
}
