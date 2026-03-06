package org.tlaxiaco.backend_aniversario.Domain.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.tlaxiaco.backend_aniversario.Domain.Model.Registro;
import org.tlaxiaco.backend_aniversario.Domain.Model.Enums.EstadoRegistro;

import java.util.Optional;

public interface RegistroRepository  extends JpaRepository <Registro, Long> {
    // Metodo GET para traer todo el registro filtrado por su estado y con paginacion
    Page<Registro> findByEstado(EstadoRegistro estado, Pageable pageable);

    // Metodo que trae la informacion de un registro escaneando el QR, validando que ya este APROBADO
    Optional<Registro> findByQrUuidAndEstado(String qrUuid, EstadoRegistro estado);
}

