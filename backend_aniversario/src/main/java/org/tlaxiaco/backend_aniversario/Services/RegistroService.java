package org.tlaxiaco.backend_aniversario.Services;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.tlaxiaco.backend_aniversario.Domain.DTO.RegistroCreateDTO;
import org.tlaxiaco.backend_aniversario.Domain.DTO.RegistroResponseDTO;
import org.tlaxiaco.backend_aniversario.Domain.Model.Registro;
import org.tlaxiaco.backend_aniversario.Domain.Repository.RegistroRepository;
import org.tlaxiaco.backend_aniversario.Domain.Model.Enums.EstadoRegistro;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
@Service
@RequiredArgsConstructor
public class RegistroService {
    // Definimos Variables inyectadas (El repositorio para guardar en MySQL)
    private final RegistroRepository registroRepository;

    // Metodo para crear el registro que viene desde Vue
    public RegistroResponseDTO crearRegistro(RegistroCreateDTO createDTO) {

        // Convertimos el DTO que llego de Vue a nuestra Entidad de base de datos
        Registro nuevoRegistro = Registro.builder()
                .ano(createDTO.getAno())
                .descripcion(createDTO.getDescripcion())
                .acontecimientos(createDTO.getAcontecimientos())
                .imagenes(createDTO.getImagenes())
                // El qrUuid y el estado PENDIENTE se asignan solos gracias al @PrePersist que hicimos en el modelo
                .build();

        // Guardamos en la base de datos
        Registro registroGuardado = registroRepository.save(nuevoRegistro);

        // Devolvemos el mensaje del resultado con exito convertido a DTO
        return mapearAResponseDTO(registroGuardado);
    }

    // Metodo que traduce la informacion del registro (el UUID) a una imagen QR real para el frontend
    public String generarImagenQrBase64(String qrUuid) {
        try {
            QRCodeWriter barcodeWriter = new QRCodeWriter();
            // Generamos un QR de 300x300 pixeles
            BitMatrix bitMatrix = barcodeWriter.encode(qrUuid, BarcodeFormat.QR_CODE, 300, 300);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);

            // Convertimos la imagen a texto Base64 para que Vue pueda ponerla en un <img src="data:image/png;base64,...">
            byte[] pngData = outputStream.toByteArray();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(pngData);

        } catch (Exception e) {
            // Metodo que traduce los errores si el generador falla
            throw new RuntimeException("Error al generar el código QR", e);
        }
    }

    // Metodo GET para traer todo el registro cuando el movil escanea el QR
    public RegistroResponseDTO escanearQrMovil(String qrUuidEscaneado) {
        // Buscamos en MySQL el UUID, pero exigimos que el estado sea APROBADO
        Registro registroEncontrado = registroRepository
                .findByQrUuidAndEstado(qrUuidEscaneado, EstadoRegistro.APROBADO)
                .orElseThrow(() -> new RuntimeException("Registro no encontrado o no está aprobado para visualización."));

        return mapearAResponseDTO(registroEncontrado);
    }

    // Utilidad interna para no repetir codigo al convertir de Entidad a DTO
    private RegistroResponseDTO mapearAResponseDTO(Registro registro) {
        return RegistroResponseDTO.builder()
                .id(registro.getId())
                .qrUuid(registro.getQrUuid())
                .ano(registro.getAno())
                .descripcion(registro.getDescripcion())
                .acontecimientos(registro.getAcontecimientos())
                .imagenes(registro.getImagenes())
                .estado(registro.getEstado())
                .build();
    }
    // Metodo para actualizar el estado del registro desde la consola de Vue
    public RegistroResponseDTO actualizarEstado(Long id, EstadoRegistro nuevoEstado) {

        // Buscamos el registro, si no existe lanzamos error
        Registro registro = registroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro no encontrado con el ID: " + id));

        // Actualizamos el estado
        registro.setEstado(nuevoEstado);

        // Guardamos los cambios en base de datos
        Registro actualizado = registroRepository.save(registro);

        // Devolvemos el mensaje del resultado con exito convertido a DTO
        return mapearAResponseDTO(actualizado);
    }
}
