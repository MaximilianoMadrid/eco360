package cl.duoc.eco360.inventario.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duoc.eco360.inventario.dto.MovimientoRequest;
import cl.duoc.eco360.inventario.dto.ProductoRequest;
import cl.duoc.eco360.inventario.exception.ApiException;
import cl.duoc.eco360.inventario.model.Producto;
import cl.duoc.eco360.inventario.repository.ProductoRepository;

import cl.duoc.eco360.inventario.kafka.producer.InventarioKafkaProducer;

@Service
public class InventarioService {

    private final ProductoRepository repository;
    private final InventarioKafkaProducer kafkaProducer;

    public InventarioService(
            ProductoRepository repository,
            InventarioKafkaProducer kafkaProducer) {

        this.repository = repository;
        this.kafkaProducer = kafkaProducer;
    }

    public List<Producto> listar() {

        return repository.findAllByOrderByIdAsc();
    }

    public Producto obtener(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ApiException(
                    HttpStatus.NOT_FOUND,
                    "El producto " + id + " no existe"
                ));
    }

    @Transactional
    public Producto crear(ProductoRequest request) {

        String nombre = request.producto().trim();

        if (repository.existsByProductoIgnoreCase(nombre)) {

            throw new ApiException(
                HttpStatus.CONFLICT,
                "Ya existe un producto llamado '" + nombre + "'"
            );
        }

        Producto producto = repository.save(
            new Producto(
                nombre,
                request.stock(),
                request.unidad().trim()
            )
        );

        kafkaProducer.publicar("PRODUCTO_CREADO", producto);

        return producto;
    }

    @Transactional
    public Producto actualizar(
            Long id,
            ProductoRequest request) {

        Producto existente = obtener(id);

        String nombre = request.producto().trim();

        repository.findByProductoIgnoreCase(nombre)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {

                    throw new ApiException(
                        HttpStatus.CONFLICT,
                        "Ya existe un producto llamado '" + nombre + "'"
                    );
                });

        existente.setProducto(nombre);
        existente.setStock(request.stock());
        existente.setUnidad(request.unidad().trim());

        Producto actualizado = repository.save(existente);

        kafkaProducer.publicar(
            "PRODUCTO_ACTUALIZADO",
            actualizado
        );

        return actualizado;
    }

    @Transactional
    public void eliminar(Long id) {

        Producto producto = obtener(id);

        repository.delete(producto);

        kafkaProducer.publicar(
            "PRODUCTO_ELIMINADO",
            producto
        );
    }

    @Transactional
    public Producto reservar(MovimientoRequest movimiento) {

        Producto producto = buscarPorNombre(
            movimiento.producto()
        );

        int filas = repository.descontar(
            producto.getProducto(),
            movimiento.cantidad()
        );

        if (filas == 0) {

            throw new ApiException(
                HttpStatus.CONFLICT,
                "Stock insuficiente de '"
                + producto.getProducto()
                + "': disponible "
                + producto.getStock()
                + " "
                + producto.getUnidad()
                + ", solicitado "
                + movimiento.cantidad()
            );
        }

        Producto actualizado = buscarPorNombre(
            movimiento.producto()
        );

        // Obtener el stock actualizado desde la base de datos

        kafkaProducer.publicar(
            "STOCK_RESERVADO",
            actualizado
        );

        return actualizado;
    }

    @Transactional
    public Producto liberar(MovimientoRequest movimiento) {

        Producto producto = buscarPorNombre(
            movimiento.producto()
        );

        repository.reponer(
            producto.getProducto(),
            movimiento.cantidad()
        );

        Producto actualizado = buscarPorNombre(
            movimiento.producto()
        );

        // Obtener el stock actualizado desde la base de datos

        kafkaProducer.publicar(
            "STOCK_LIBERADO",
            actualizado
        );

        return actualizado;
    }

    private Producto buscarPorNombre(String nombre) {

        return repository.findByProductoIgnoreCase(nombre.trim())
                .orElseThrow(() -> new ApiException(
                    HttpStatus.NOT_FOUND,
                    "El producto '" + nombre
                    + "' no existe en el inventario"
                ));
    }
}