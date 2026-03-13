1. Crear Registro (Consola Vue)
POST /api/v1/registros

Nota: Todo registro nace automáticamente con estado PENDIENTE y un UUID interno.

Payload esperado:

JSON
{
  "ano": 2026,
  "descripcion": "Texto descriptivo",
  "acontecimientos": "Opcional",
  "imagenes": ["url1", "url2", "url3"]
}
2. Consola de Validación (Paginada)
GET /api/v1/registros?estado=PENDIENTE&page=0&size=10

Descripción: Devuelve un objeto con content (lista de registros) y metadatos (totalPages, totalElements) ideal para el manejo del estado global con Pinia.

3. Aprobar Registro (Consola Vue)
PATCH /api/v1/registros/{id}/estado?nuevoEstado=APROBADO

Descripción: Cambia el estado para que el móvil ya pueda visualizar la información.

4. Mostrar QR en Pantalla (Consola Vue)
GET /api/v1/registros/{qrUuid}/qr-image

Descripción: Devuelve un JSON con la imagen renderizada en Base64.

Uso en Vue:

HTML
<img :src="respuesta.qrImage" alt="QR del Registro" />
5. Escáner App Móvil (Endpoint Seguro)
GET /api/v1/registros/scan/{qrUuid}

Regla: Si el registro sigue PENDIENTE, este endpoint devolverá un error 400. Solo devuelve datos si el estado es APROBADO.

🛑 Manejo de Errores Estandarizado (Traducción Front)
Si envías datos incorrectos, la API devuelve un HTTP 400 Bad Request con este formato para mapear directamente a tus alertas:

JSON
{
  "imagenes": "Debes subir mínimo 3 imágenes y máximo 6",
  "ano": "El año es obligatorio"
}