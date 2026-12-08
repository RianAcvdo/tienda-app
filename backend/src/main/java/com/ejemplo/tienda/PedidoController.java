package com.ejemplo.tienda;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    public record PedidoRequest(@NotNull Long clienteId, @NotNull Long productoId, @Min(1) int cantidad) {}

    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final ProductoRepository productos;

    public PedidoController(PedidoRepository pedidos, ClienteRepository clientes, ProductoRepository productos) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.productos = productos;
    }

    @GetMapping
    public List<Pedido> listar() { return pedidos.findAll(Sort.by("id")); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido crear(@Valid @RequestBody PedidoRequest req) {
        return guardar(new Pedido(), req);
    }

    @PutMapping("/{id}")
    public Pedido actualizar(@PathVariable Long id, @Valid @RequestBody PedidoRequest req) {
        return guardar(buscar(id), req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        pedidos.delete(buscar(id));
    }

    private Pedido buscar(Long id) {
        return pedidos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Pedido guardar(Pedido pedido, PedidoRequest req) {
        Cliente cliente = clientes.findById(req.clienteId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cliente no existe"));
        Producto producto = productos.findById(req.productoId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto no existe"));
        pedido.setCliente(cliente);
        pedido.setProducto(producto);
        pedido.setCantidad(req.cantidad());
        // El total se calcula en el servidor, nunca se recibe del cliente
        pedido.setTotal(producto.getPrecio().multiply(BigDecimal.valueOf(req.cantidad())));
        return pedidos.save(pedido);
    }
}
