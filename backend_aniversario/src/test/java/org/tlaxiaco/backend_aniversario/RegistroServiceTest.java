package org.tlaxiaco.backend_aniversario;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.tlaxiaco.backend_aniversario.Domain.DTO.RegistroCreateDTO;
import org.tlaxiaco.backend_aniversario.Domain.DTO.RegistroResponseDTO;
import org.tlaxiaco.backend_aniversario.Domain.Model.Registro;
import org.tlaxiaco.backend_aniversario.Domain.Repository.RegistroRepository;
import org.tlaxiaco.backend_aniversario.Services.RegistroService;
import org.tlaxiaco.backend_aniversario.Domain.Model.Enums.EstadoRegistro;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
// Definimos que usaremos Mockito para crear una base de datos "de mentiras" en la memoria RAM
@ExtendWith(MockitoExtension.class)
public class RegistroServiceTest {
    // Definimos Variables: Nuestro repositorio falso que no necesita conectarse a MySQL
    @Mock
    private RegistroRepository registroRepository;

    // Inyectamos el repositorio falso dentro de nuestro servicio real
    @InjectMocks
    private RegistroService registroService;

    // Metodo para probar que al crear un registro, siempre nace con estado PENDIENTE
    @Test
    void deberiaCrearRegistroYAsignarEstadoPendiente() {
        // Definimos Variables con los datos falsos que enviaria Vue
        RegistroCreateDTO dto = new RegistroCreateDTO();
        dto.setAno(2026);
        dto.setDescripcion("Prueba de descripcion para LinkedIn");
        dto.setImagenes(List.of("img1.png", "img2.png", "img3.png"));

        // Definimos cómo se vería el registro una vez guardado
        Registro registroSimulado = Registro.builder()
                .id(1L)
                .qrUuid("uuid-falso-123")
                .ano(2026)
                .descripcion("Prueba de descripcion para LinkedIn")
                .estado(EstadoRegistro.PENDIENTE)
                .imagenes(dto.getImagenes())
                .build();

        // Le decimos al robot: "Cuando el servicio intente guardar, devuélvele el registroSimulado"
        when(registroRepository.save(any(Registro.class))).thenReturn(registroSimulado);

        // Ejecutamos el metodo real
        RegistroResponseDTO resultado = registroService.crearRegistro(dto);

        // Devolvemos el mensaje del resultado con exito verificando que todo coincida
        assertNotNull(resultado);
        assertEquals(EstadoRegistro.PENDIENTE, resultado.getEstado());
        assertEquals("uuid-falso-123", resultado.getQrUuid());

        // Verificamos que sí se intentó guardar en la base de datos exactamente 1 vez
        verify(registroRepository, times(1)).save(any(Registro.class));
    }

    // Metodo GET especial: Probar que el móvil sí recibe la data si el QR está APROBADO
    @Test
    void deberiaDevolverDataSiElQrEstaAprobado() {
        // Definimos Variables
        String qrUuid = "qr-valido-123";
        Registro registroAprobado = Registro.builder()
                .id(10L)
                .qrUuid(qrUuid)
                .estado(EstadoRegistro.APROBADO)
                .build();

        // Simulamos la búsqueda en base de datos
        when(registroRepository.findByQrUuidAndEstado(qrUuid, EstadoRegistro.APROBADO))
                .thenReturn(Optional.of(registroAprobado));

        // Ejecutamos la lectura del QR
        RegistroResponseDTO resultado = registroService.escanearQrMovil(qrUuid);

        // Devolvemos el mensaje del resultado con exito
        assertNotNull(resultado);
        assertEquals(EstadoRegistro.APROBADO, resultado.getEstado());
    }

    // Metodo que traduce los errores: Probar que explota si el móvil escanea un QR PENDIENTE
    @Test
    void deberiaLanzarErrorSiElQrNoEstaAprobado() {
        // Definimos Variables
        String qrUuid = "qr-tramposo-123";

        // Simulamos que la base de datos NO encuentra el registro con estado aprobado
        when(registroRepository.findByQrUuidAndEstado(qrUuid, EstadoRegistro.APROBADO))
                .thenReturn(Optional.empty());

        // Verificamos que al ejecutarlo, lance nuestro error personalizado
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            registroService.escanearQrMovil(qrUuid);
        });

        assertEquals("Registro no encontrado o no está aprobado para visualización.", exception.getMessage());
    }
}
