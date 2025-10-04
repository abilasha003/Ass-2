import java.io.*;

public class Serializer {
    public static void save(Object object, File file) {
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(file))) {
            outputStream.writeObject(object);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save: " + e.getMessage(), e);
        }
    }

    public static <T> T load(File file, Class<T> type) {
        try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream(file))) {
            Object loadedObject = inputStream.readObject();
            return type.cast(loadedObject);
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load: " + e.getMessage(), e);
        }
    }
}
