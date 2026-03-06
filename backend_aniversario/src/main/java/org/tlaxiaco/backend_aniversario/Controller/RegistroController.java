package org.tlaxiaco.backend_aniversario.Controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.tlaxiaco.backend_aniversario.Domain.DTO.RegistroCreateDTO;
import org.tlaxiaco.backend_aniversario.Domain.DTO.RegistroResponseDTO;
import org.tlaxiaco.backend_aniversario.Domain.Model.Registro;
import org.tlaxiaco.backend_aniversario.Domain.Repository.RegistroRepository;
import org.tlaxiaco.backend_aniversario.Services.RegistroService;
import org.tlaxiaco.backend_aniversario.Domain.Model.Enums.EstadoRegistro;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/registros")
@RequiredArgsConstructor
@Tag(name = "Registros API", description = "Endpoints para la consola web y la app móvil")
public class RegistroController {
    // Definimos Variables inyectadas (El servicio de negocio)
    private final RegistroService registroService;
    private final RegistroRepository registroRepository;

    // Metodo POST para crear un registro desde Vue
    @PostMapping
    @Operation(summary = "Crear un nuevo registro (Vue)", description = "Crea un registro en estado PENDIENTE")
    public ResponseEntity<RegistroResponseDTO> crearRegistro(@Valid @RequestBody RegistroCreateDTO createDTO) {
        // El @Valid activa las reglas del DTO. Si falla, se va al GlobalExceptionHandler automáticamente
        RegistroResponseDTO nuevoRegistro = registroService.crearRegistro(createDTO);

        // Devolvemos el mensaje del resultado con exito (Status 201 Created)
        return new ResponseEntity<>(nuevoRegistro, HttpStatus.CREATED);
    }

    // Metodo GET para traer todo el registro filtrado por estado (Consola Vue)
    @GetMapping
    @Operation(summary = "Obtener registros paginados", description = "Ideal para las consolas web filtrando por estado")
    public ResponseEntity<Page<Registro>> obtenerRegistrosConsola(
            @RequestParam EstadoRegistro estado,
            Pageable pageable) {

        Page<Registro> registros = registroRepository.findByEstado(estado, pageable);
        return ResponseEntity.ok(registros);
    }

    // Metodo GET especial para la App Móvil (El Escáner)
    @GetMapping("/scan/{qrUuid}")
    @Operation(summary = "Escanear QR (Móvil)", description = "Devuelve los datos solo si el registro está APROBADO")
    public ResponseEntity<RegistroResponseDTO> escanearQr(@PathVariable String qrUuid) {

        RegistroResponseDTO registro = registroService.escanearQrMovil(qrUuid);
        return ResponseEntity.ok(registro);
    }

    // Metodo GET para traer solo la imagen del QR en Base64 para imprimir en Vue
    @GetMapping("/{qrUuid}/qr-image")
    @Operation(summary = "Obtener imagen QR", description = "Devuelve el string Base64 del código QR")
    public ResponseEntity<Map<String, String>> obtenerImagenQr(@PathVariable String qrUuid) {

        String qrBase64 = registroService.generarImagenQrBase64(qrUuid);

        Map<String, String> response = new HashMap<>();
        response.put("qrImage", qrBase64);

        return ResponseEntity.ok(response);
    }

    // Metodo PATCH para modificar unicamente el estado del registro
    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado", description = "Cambia el estado de PENDIENTE a APROBADO o POR_APROBAR")
    public ResponseEntity<RegistroResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam EstadoRegistro nuevoEstado) {

        RegistroResponseDTO actualizado = registroService.actualizarEstado(id, nuevoEstado);

        return ResponseEntity.ok(actualizado);
    }
}
