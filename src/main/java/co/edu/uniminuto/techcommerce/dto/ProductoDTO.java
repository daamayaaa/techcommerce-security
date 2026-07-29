package co.edu.uniminuto.techcommerce.dto;

import lombok.Data;

import javax.validation.constraints.*;

/**
 * DTO de entrada. Las validaciones aqui son un mecanismo de verificacion
 * de seguridad de primera linea (input validation) que ayuda a mitigar
 * inyeccion, fuzzing malicioso y manipulacion de datos (mass assignment).
 */
@Data
public class ProductoDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    // Evita caracteres de control, etiquetas HTML/script y payloads de inyeccion basicos
    @Pattern(regexp = "^[\\p{L}0-9 .,\\-_]+$", message = "El nombre contiene caracteres no permitidos")
    private String nombre;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor que cero")
    @DecimalMax(value = "1000000.0", message = "El precio excede el maximo permitido")
    private Double precio;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    @Max(value = 100000, message = "El stock excede el maximo permitido")
    private Integer stock;

    @NotBlank(message = "La categoria es obligatoria")
    @Size(max = 50)
    @Pattern(regexp = "^[\\p{L}0-9 .,\\-_]+$", message = "La categoria contiene caracteres no permitidos")
    private String categoria;
}
