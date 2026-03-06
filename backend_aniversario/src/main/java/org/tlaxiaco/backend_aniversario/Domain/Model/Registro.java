package org.tlaxiaco.backend_aniversario.Domain.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.tlaxiaco.backend_aniversario.Domain.Model.Enums.EstadoRegistro;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "registros")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Registro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // AQUI VIVE EL QR: Es solo una columna de texto dentro de tu tabla
    @Column(name = "qr_uuid", unique = true, updatable = false, nullable = false)
    private String qrUuid;

    @Column(nullable = false)
    private Integer ano;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String descripcion;

    @Column(columnDefinition = "TEXT")
    private String acontecimientos;

    // AQUI VIVE EL ESTADO: Es solo otra columna dentro de tu tabla
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoRegistro estado;

    @ElementCollection
    @CollectionTable(name = "registro_imagenes", joinColumns = @JoinColumn(name = "registro_id"))
    @Column(name = "imagen_url")
    private List<String> imagenes;

    // Esto genera el código del QR y pone el estado en PENDIENTE automáticamente al crearlo
    @PrePersist
    public void prePersist() {
        if (this.qrUuid == null) {
            this.qrUuid = UUID.randomUUID().toString();
        }
        if (this.estado == null) {
            this.estado = EstadoRegistro.PENDIENTE;
        }
    }
}
