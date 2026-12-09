package br.edu.iftm.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.iftm.api.entity.Categoria;
import br.edu.iftm.api.entity.Produto;
import br.edu.iftm.api.repository.CategoriaRepository;
import br.edu.iftm.api.repository.ProdutoRepository;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;
    private final CategoriaRepository categoriaRepository;

    public ProdutoService(ProdutoRepository repository, CategoriaRepository categoriaRepository) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<Produto> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Produto> listarPorCategoria(Long categoriaId) {
        return repository.findByCategoriaId(categoriaId);
    }

    @Transactional(readOnly = true)
    public Produto buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado com o ID: " + id));
    }

    @Transactional
    public Produto salvar(Produto produto) {
        Categoria categoria = categoriaRepository.findById(produto.getCategoria().getId())
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com o ID: " + produto.getCategoria().getId()));
        produto.setCategoria(categoria);
        return repository.save(produto);
    }

    @Transactional
    public Produto atualizar(Long id, Produto dadosAtualizados) {
        Produto produtoExistente = buscarPorId(id);
        Categoria categoria = categoriaRepository.findById(dadosAtualizados.getCategoria().getId())
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com o ID: " + dadosAtualizados.getCategoria().getId()));

        produtoExistente.setNome(dadosAtualizados.getNome());
        produtoExistente.setDescricao(dadosAtualizados.getDescricao());
        produtoExistente.setPreco(dadosAtualizados.getPreco());
        produtoExistente.setEstoque(dadosAtualizados.getEstoque());
        produtoExistente.setAtivo(dadosAtualizados.getAtivo() != null ? dadosAtualizados.getAtivo() : produtoExistente.getAtivo());
        produtoExistente.setCategoria(categoria);

        return repository.save(produtoExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Produto produto = buscarPorId(id);
        repository.delete(produto);
    }
}
