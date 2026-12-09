package br.edu.iftm.api.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import br.edu.iftm.api.entity.ItemVenda;
import br.edu.iftm.api.service.ItemVendaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/itens-venda")
@CrossOrigin("http://localhost:5501")
public class ItemVendaController {

    private final ItemVendaService service;

    public ItemVendaController(ItemVendaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ItemVenda>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/venda/{vendaId}")
    public ResponseEntity<List<ItemVenda>> listarPorVenda(@PathVariable Long vendaId) {
        return ResponseEntity.ok(service.listarPorVenda(vendaId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemVenda> buscarPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.buscarPorId(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/venda/{vendaId}")
    public ResponseEntity<ItemVenda> adicionarItem(
            @PathVariable Long vendaId,
            @Valid @RequestBody ItemVenda item) {
        ItemVenda salvo = service.adicionarItem(vendaId, item);
        URI uri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/itens-venda/{id}")
                .buildAndExpand(salvo.getId())
                .toUri();
        return ResponseEntity.created(uri).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemVenda> atualizar(@PathVariable Long id, @Valid @RequestBody ItemVenda item) {
        return ResponseEntity.ok(service.atualizar(id, item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
