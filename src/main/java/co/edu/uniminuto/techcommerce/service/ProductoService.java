package co.edu.uniminuto.techcommerce.service;

import co.edu.uniminuto.techcommerce.dto.ProductoDTO;
import co.edu.uniminuto.techcommerce.model.Producto;
import co.edu.uniminuto.techcommerce.repository.ProductoRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    private final ProductoRepository repository;

    public ProductoService(ProductoRepository repository) {
        this.repository = repository;
    }

    public List<Producto> listar() {
        return repository.findAll();
    }

    public Optional<Producto> obtenerPorId(Long id) {
        return repository.findById(id);
    }

    public List<Producto> buscarPorNombre(String nombre) {
        // nombre llega parametrizado al repositorio (sin concatenacion de SQL)
        return repository.findByNombreContainingIgnoreCase(nombre);
    }

    public Producto crear(ProductoDTO dto) {
        Producto producto = new Producto();
        BeanUtils.copyProperties(dto, producto);
        return repository.save(producto);
    }

    public Optional<Producto> actualizar(Long id, ProductoDTO dto) {
        return repository.findById(id).map(existente -> {
            BeanUtils.copyProperties(dto, existente);
            existente.setId(id);
            return repository.save(existente);
        });
    }

    public boolean eliminar(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
