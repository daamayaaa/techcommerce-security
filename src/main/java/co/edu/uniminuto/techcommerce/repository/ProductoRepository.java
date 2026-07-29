package co.edu.uniminuto.techcommerce.repository;

import co.edu.uniminuto.techcommerce.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA genera consultas parametrizadas internamente,
 * lo cual mitiga inyeccion SQL siempre que no se concatenen
 * cadenas manualmente (ver nota en ProductoService sobre busqueda).
 */
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Consulta derivada -> Spring Data la parametriza automaticamente (PreparedStatement).
    // Punto clave de prueba de seguridad: nunca reemplazar esto por concatenacion de String + JPQL/SQL nativo.
    java.util.List<Producto> findByNombreContainingIgnoreCase(String nombre);
}
