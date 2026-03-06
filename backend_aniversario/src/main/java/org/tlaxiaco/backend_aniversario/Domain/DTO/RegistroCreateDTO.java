package org.tlaxiaco.backend_aniversario.Domain.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
@Data
public class RegistroCreateDTO {
    // Validamos que el año no venga vacio
    @NotNull(message = "El año es obligatorio")
    private Integer ano;

    // Validamos que la descripcion traiga texto
    @NotBlank(message = "La descripción no puede estar vacía")
    private String descripcion;

    // Definimos Variables para los acontecimientos (puede ser opcional)
    private String acontecimientos;

    // Validamos que las imagenes sean minimo 3 y maximo 6
    @NotNull(message = "Debes enviar una lista de imágenes")
    @Size(min = 3, max = 6, message = "Debes subir mínimo 3 imágenes y máximo 6")
    private List<String> imagenes;
}
