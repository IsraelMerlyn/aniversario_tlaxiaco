package org.tlaxiaco.backend_aniversario.Config;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
// Definimos la configuracion global para permitir que Vue y la App Movil consuman la API
@Configuration
public class CorsConfig implements WebMvcConfigurer{
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // Permitimos el acceso a todas las rutas de nuestra API
        registry.addMapping("/api/v1/**")
                // Definimos Variables para los origenes permitidos (Aqui pondras la URL de tu Vue en produccion)
                .allowedOrigins("http://localhost:5173", "http://localhost:3000", "*")
                // Permitimos los metodos HTTP que usamos
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
