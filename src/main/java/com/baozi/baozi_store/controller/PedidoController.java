package com.baozi.baozi_store.controller;

import com.baozi.baozi_store.dto.PedidoRequest;
import com.baozi.baozi_store.model.Cliente;
import com.baozi.baozi_store.model.Pedido;
import com.baozi.baozi_store.model.Produto;
import com.baozi.baozi_store.repository.ClienteRepository;
import com.baozi.baozi_store.repository.PedidoRepository;
import com.baozi.baozi_store.repository.ProdutoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private final PedidoRepository pedidoRepo;
    private final ClienteRepository clienteRepo;
    private final ProdutoRepository produtoRepo;

    public PedidoController(PedidoRepository pedidoRepo,
                            ClienteRepository clienteRepo,
                            ProdutoRepository produtoRepo) {
        this.pedidoRepo = pedidoRepo;
        this.clienteRepo = clienteRepo;
        this.produtoRepo = produtoRepo;
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody PedidoRequest req) {
        if (req.getClienteId() == null || req.getProdutoId() == null || req.getQuantidade() == null) {
            return ResponseEntity.badRequest().body("clienteId, produtoId e quantidade são obrigatórios");
        }

        Cliente cliente = clienteRepo.findById(req.getClienteId()).orElse(null);
        if (cliente == null) return ResponseEntity.badRequest().body("Cliente não encontrado");

        Produto produto = produtoRepo.findById(req.getProdutoId()).orElse(null);
        if (produto == null) return ResponseEntity.badRequest().body("Produto não encontrado");

        if (produto.getEstoque() == null || !produto.getEstoque()) {
            return ResponseEntity.badRequest().body("Produto sem estoque");
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setProduto(produto);
        pedido.setQuantidade(req.getQuantidade());

        Pedido salvo = pedidoRepo.save(pedido);
        return ResponseEntity.ok(salvo);
    }

    @GetMapping
    public List<Pedido> listar() {
        return pedidoRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscar(@PathVariable Long id) {
        return pedidoRepo.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!pedidoRepo.existsById(id)) return ResponseEntity.notFound().build();
        pedidoRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
