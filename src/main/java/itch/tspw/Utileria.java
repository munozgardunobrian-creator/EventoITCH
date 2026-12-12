package itch.tspw;

import java.io.File;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

public class Utileria {

    public static String guardarArchivo(MultipartFile multiPart, String ruta) {
        String nombreOriginal = multiPart.getOriginalFilename();
        if (nombreOriginal == null || nombreOriginal.isEmpty()) {
            return null;
        }

        nombreOriginal = nombreOriginal.replace(" ", "-");
        String nombreFinal = randomAlphaNumeric(8) + "_" + nombreOriginal;

        try {
            File directorio = new File(ruta);
            if (!directorio.exists()) {
                directorio.mkdirs();
            }

            File imageFile = new File(directorio, nombreFinal);
            multiPart.transferTo(imageFile);
            return nombreFinal;
        } catch (IOException e) {
            System.out.println("Error al guardar archivo: " + e.getMessage());
            return null;
        }
    }

    public static String randomAlphaNumeric(int count) {
        String CARACTERES = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder builder = new StringBuilder();
        while (count-- != 0) {
            int character = (int) (Math.random() * CARACTERES.length());
            builder.append(CARACTERES.charAt(character));
        }
        return builder.toString();
    }
}