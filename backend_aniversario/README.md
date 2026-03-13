# 🚀 API Aniversario - Sistema de Validación y Consumo Móvil

Este proyecto es el núcleo (Backend) de un sistema integral diseñado para gestionar, validar y distribuir registros de acontecimientos históricos/aniversarios. Está construido bajo los principios de **Arquitectura Limpia (Clean Architecture)** para garantizar escalabilidad y fácil mantenimiento.



## 🛠 Stack Tecnológico
- **Lenguaje:** Java 21
- **Framework:** Spring Boot 3.x
- **Base de Datos:** MySQL 8
- **Persistencia:** JPA / Hibernate
- **Generación QR:** ZXing
- **Testing:** JUnit 5 + Mockito
- **Infraestructura:** Docker & Docker Compose
- **CI/CD:** GitHub Actions

## 📦 Arquitectura y Flujo
El sistema divide las responsabilidades en capas estrictas (Dominio, Aplicación, Infraestructura). Cuenta con dos flujos principales:
1. **Consola Web (Vue.js):** Creación de registros y consola de validación (flujo de aprobación de PENDIENTE a APROBADO).
2. **App Móvil (Escáner):** Endpoint optimizado y seguro para consumir dinámicamente registros mediante la lectura de códigos QR.

## 🚀 Cómo levantar el entorno local (Docker)
No necesitas tener MySQL ni Java instalados en tu máquina para correr este proyecto.
1. Clona el repositorio.
2. Ejecuta en la raíz del proyecto:
   `docker compose up -d --build`
3. La API estará disponible en `http://localhost:8080`.
4. Documentación interactiva (Swagger) en: `http://localhost:8080/swagger-ui.html`

## ✅ Pruebas Unitarias
Para correr la suite de pruebas automatizadas:
`./mvnw test`