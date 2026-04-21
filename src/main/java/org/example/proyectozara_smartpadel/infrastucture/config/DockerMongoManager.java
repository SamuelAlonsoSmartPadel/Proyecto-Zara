package org.example.proyectozara_smartpadel.infrastucture.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import jakarta.annotation.PreDestroy;

@Component
@ConditionalOnProperty(name = "spring.docker.compose.enabled", havingValue = "true", matchIfMissing = true)
public class DockerMongoManager {
    private static final Logger logger = LoggerFactory.getLogger(DockerMongoManager.class);
    private static final String CONTAINER_NAME = "mongo";
    private static final int MAX_RETRIES = 5;
    private static final int RETRY_DELAY_MS = 2000;

    @EventListener(ApplicationReadyEvent.class)
    public void startMongoContainer() {
        logger.info("Iniciando contenedor MongoDB Docker...");
        try {
            // Verificar si el contenedor ya está en ejecución
            if (isContainerRunning()) {
                logger.info("Contenedor MongoDB '{}' ya está en ejecución", CONTAINER_NAME);
                return;
            }

            // Intentar iniciar el contenedor si existe pero no está corriendo
            if (isContainerExists()) {
                logger.info("Iniciando contenedor MongoDB existente: {}", CONTAINER_NAME);
                executeCommand("docker", "start", CONTAINER_NAME);
                waitForMongoDB();
                logger.info("Contenedor MongoDB iniciado exitosamente");
            } else {
                logger.warn("Contenedor MongoDB '{}' no existe. Asegúrate de tenerlo creado.", CONTAINER_NAME);
            }
        } catch (Exception e) {
            logger.error("Error al iniciar contenedor MongoDB", e);
        }
    }

    @PreDestroy
    public void stopMongoContainer() {
        logger.info("Deteniendo contenedor MongoDB Docker...");
        try {
            if (isContainerRunning()) {
                executeCommand("docker", "stop", CONTAINER_NAME);
                logger.info("Contenedor MongoDB detenido exitosamente");
            }
        } catch (Exception e) {
            logger.error("Error al detener contenedor MongoDB", e);
        }
    }

    private boolean isContainerRunning() throws Exception {
        try {
            ProcessBuilder pb = new ProcessBuilder("docker", "ps", "--filter", "name=" + CONTAINER_NAME, "--format", "{{.Names}}");
            Process process = pb.start();
            String output = new String(process.getInputStream().readAllBytes()).trim();
            return !output.isEmpty() && output.contains(CONTAINER_NAME);
        } catch (Exception e) {
            logger.warn("No se pudo verificar si el contenedor está corriendo", e);
            return false;
        }
    }

    private boolean isContainerExists() throws Exception {
        try {
            ProcessBuilder pb = new ProcessBuilder("docker", "ps", "-a", "--filter", "name=" + CONTAINER_NAME, "--format", "{{.Names}}");
            Process process = pb.start();
            String output = new String(process.getInputStream().readAllBytes()).trim();
            return !output.isEmpty() && output.contains(CONTAINER_NAME);
        } catch (Exception e) {
            logger.warn("No se pudo verificar si el contenedor existe", e);
            return false;
        }
    }

    private void waitForMongoDB() throws InterruptedException {
        for (int i = 0; i < MAX_RETRIES; i++) {
            try {
                ProcessBuilder pb = new ProcessBuilder("docker", "exec", CONTAINER_NAME, "mongosh", "--eval", "db.adminCommand('ping')");
                Process process = pb.start();
                int exitCode = process.waitFor();
                if (exitCode == 0) {
                    logger.info("MongoDB está listo después de {} intentos", i + 1);
                    return;
                }
            } catch (Exception e) {
                logger.debug("Intento {} de conexión a MongoDB fallido", i + 1);
            }

            if (i < MAX_RETRIES - 1) {
                Thread.sleep(RETRY_DELAY_MS);
            }
        }
        logger.warn("MongoDB no respondió después de {} intentos", MAX_RETRIES);
    }

    private void executeCommand(String... command) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.inheritIO();
        Process process = pb.start();
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new RuntimeException("Comando fallido: " + String.join(" ", command));
        }
    }
}



