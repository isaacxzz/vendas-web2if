package br.edu.iftm.api.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import br.edu.iftm.api.entity.ItemVenda;
import br.edu.iftm.api.entity.Produto;
import br.edu.iftm.api.entity.Venda;
import br.edu.iftm.api.repository.ProdutoRepository;
import br.edu.iftm.api.repository.VendaRepository;

@Service
public class VendaService {

    private final VendaRepository repository;
    private final ProdutoRepository produtoRepository;

    public VendaService(VendaRepository repository, ProdutoRepository produtoRepository) {
        this.repository = repository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional(readOnly = true)
    public List<Venda> listarTodas() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Venda buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venda não encontrada com o ID: " + id));
    }

    @Transactional
    public Venda salvar(Venda venda) {
        BigDecimal total = BigDecimal.ZERO;
        boolean finalizada = "FINALIZADA".equals(venda.getStatus());

        if (venda.getItens() == null || venda.getItens().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe pelo menos um item.");
        }
        for (ItemVenda item : venda.getItens()) {
            if (item == null || item.getProduto() == null || item.getProduto().getId() == null
                    || item.getQuantidade() == null || item.getQuantidade() < 1) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produto ou quantidade inválida.");
            }
        }
        // Mantém uma ordem de bloqueio consistente para vendas simultâneas.
        venda.getItens().sort(java.util.Comparator.comparing(i -> i.getProduto().getId()));
        for (ItemVenda item : venda.getItens()) {
            item.setVenda(venda);
            Long produtoId = item.getProduto().getId();
            Produto produto = (finalizada ? produtoRepository.buscarParaVenda(produtoId)
                    : produtoRepository.findById(produtoId))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado."));
            if (finalizada) {
                if (!Boolean.TRUE.equals(produto.getAtivo()) || produto.getEstoque() < item.getQuantidade()) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Estoque insuficiente ou produto inativo: " + produto.getNome());
                }
                if (item.getPrecoUnitario() != null && item.getPrecoUnitario().compareTo(produto.getPreco()) != 0) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "O preço foi alterado. Atualize os produtos e tente novamente.");
                }
                produto.setEstoque(produto.getEstoque() - item.getQuantidade());
                item.setPrecoUnitario(produto.getPreco());
            } else if (item.getPrecoUnitario() == null) {
                item.setPrecoUnitario(produto.getPreco());
            }
            item.setProduto(produto);
            total = total.add(item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade())));
        }
        if (total.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valor total acima do limite permitido.");
        }

        venda.setValorTotal(total);
        return repository.save(venda);
    }

    @Transactional
    public Venda atualizar(Long id, Venda dadosAtualizados) {
        Venda vendaExistente = buscarPorId(id);
        if (dadosAtualizados.getStatus() != null) {
            vendaExistente.setStatus(dadosAtualizados.getStatus());
        }
        if (dadosAtualizados.getUsuario() != null) {
            vendaExistente.setUsuario(dadosAtualizados.getUsuario());
        }
        return repository.save(vendaExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Venda venda = buscarPorId(id);
        repository.delete(venda);
    }
}
