package cinelost.persistencia;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

public class PersistenciaArchivo {

    private final Path destino;

    public PersistenciaArchivo(String rutaArchivo) {
        destino = Path.of(rutaArchivo).toAbsolutePath();
    }

    public void guardar(Serializable datos) throws IOException {
        Path carpeta = Files.createDirectories(destino.getParent());
        Path temporal = Files.createTempFile(carpeta, "cinelost-", ".tmp");

        try {
            try (ObjectOutputStream salida =
                         new ObjectOutputStream(Files.newOutputStream(temporal))) {
                salida.writeObject(datos);
            }

            // Reemplaza el archivo anterior cuando termina de escribir la copia.
            Files.move(temporal, destino,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    public <T> Optional<T> cargar(Class<T> tipo) throws IOException {
        try (ObjectInputStream entrada =
                     new ObjectInputStream(Files.newInputStream(destino))) {
            Object datos = entrada.readObject();

            if (!tipo.isInstance(datos)) {
                throw new IOException("El contenido del archivo no es del tipo esperado.");
            }

            return Optional.of(tipo.cast(datos));
        } catch (NoSuchFileException e) {
            // En el primer inicio todavía no existe un archivo guardado.
            return Optional.empty();
        } catch (ClassNotFoundException e) {
            throw new IOException("Falta una clase necesaria para recuperar los datos.", e);
        }
    }
}