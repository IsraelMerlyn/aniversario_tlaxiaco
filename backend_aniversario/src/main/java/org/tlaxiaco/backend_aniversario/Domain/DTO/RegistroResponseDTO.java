package org.tlaxiaco.backend_aniversario.Domain.DTO;

import lombok.Builder;
import lombok.Data;
import org.tlaxiaco.backend_aniversario.Domain.Model.Enums.EstadoRegistro;
import java.util.List;

@Data
@Builder
public class RegistroResponseDTO {
    // Definimos Variables que el front si necesita visualizar
    private Long id;
    private String qrUuid;
    private Integer ano;
    private String descripcion;
    private String acontecimientos;
    private List<String> imagenes;

    // Devolvemos el estado actual del registro (PENDIENTE, APROBADO)
    private EstadoRegistro estado;
}
