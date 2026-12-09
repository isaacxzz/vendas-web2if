package br.edu.iftm.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.iftm.api.entity.Categoria;
import br.edu.iftm.api.repository.CategoriaRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarTodas() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com o ID: " + id));
    }

    @Transactional
    public Categoria salvar(Categoria categoria) {
        if (repository.existsByNomeIgnoreCase(categoria.getNome())) {
            throw new IllegalArgumentException("Já existe uma categoria com este nome.");
        }
        return repository.save(categoria);
    }

    @Transactional
    public Categoria atualizar(Long id, Categoria dadosAtualizados) {
        Categoria categoriaExistente = buscarPorId(id);
        categoriaExistente.setNome(dadosAtualizados.getNome());
        categoriaExistente.setDescricao(dadosAtualizados.getDescricao());
        return repository.save(categoriaExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Categoria categoria = buscarPorId(id);
        repository.delete(categoria);
    }
}
