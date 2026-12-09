package br.edu.iftm.api.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.iftm.api.entity.ItemVenda;
import br.edu.iftm.api.entity.Produto;
import br.edu.iftm.api.entity.Venda;
import br.edu.iftm.api.repository.ItemVendaRepository;
import br.edu.iftm.api.repository.ProdutoRepository;
import br.edu.iftm.api.repository.VendaRepository;

@Service
public class ItemVendaService {

    private final ItemVendaRepository repository;
    private final VendaRepository vendaRepository;
    private final ProdutoRepository produtoRepository;

    public ItemVendaService(
            ItemVendaRepository repository,
            VendaRepository vendaRepository,
            ProdutoRepository produtoRepository) {
        this.repository = repository;
        this.vendaRepository = vendaRepository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional(readOnly = true)
    public List<ItemVenda> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<ItemVenda> listarPorVenda(Long vendaId) {
        return repository.findByVendaId(vendaId);
    }

    @Transactional(readOnly = true)
    public ItemVenda buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item de venda não encontrado com o ID: " + id));
    }

    @Transactional
    public ItemVenda adicionarItem(Long vendaId, ItemVenda item) {
        Venda venda = vendaRepository.findById(vendaId)
                .orElseThrow(() -> new RuntimeException("Venda não encontrada com o ID: " + vendaId));
        Produto produto = produtoRepository.findById(item.getProduto().getId())
                .orElseThrow(() -> new RuntimeException("Produto não encontrado com o ID: " + item.getProduto().getId()));

        item.setVenda(venda);
        item.setProduto(produto);
        if (item.getPrecoUnitario() == null) {
            item.setPrecoUnitario(produto.getPreco());
        }

        ItemVenda salvo = repository.save(item);
        recalcularTotalVenda(venda);
        return salvo;
    }

    @Transactional
    public ItemVenda atualizar(Long id, ItemVenda dadosAtualizados) {
        ItemVenda itemExistente = buscarPorId(id);
        itemExistente.setQuantidade(dadosAtualizados.getQuantidade());
        if (dadosAtualizados.getPrecoUnitario() != null) {
            itemExistente.setPrecoUnitario(dadosAtualizados.getPrecoUnitario());
        }

        ItemVenda salvo = repository.save(itemExistente);
        recalcularTotalVenda(itemExistente.getVenda());
        return salvo;
    }

    @Transactional
    public void deletar(Long id) {
        ItemVenda item = buscarPorId(id);
        Venda venda = item.getVenda();
        repository.delete(item);
        repository.flush();
        recalcularTotalVenda(venda);
    }

    private void recalcularTotalVenda(Venda venda) {
        List<ItemVenda> itens = repository.findByVendaId(venda.getId());
        BigDecimal total = itens.stream()
                .map(i -> i.getPrecoUnitario().multiply(BigDecimal.valueOf(i.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        venda.setValorTotal(total);
        vendaRepository.save(venda);
    }
}
