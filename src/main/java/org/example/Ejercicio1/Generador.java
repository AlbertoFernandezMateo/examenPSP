package org.example.Ejercicio1;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class Generador {

    private static final int RANGO = 100;

    public Generador(int cantidad, int minimo, String ruta) throws IOException {

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0.");
        }

        File fichero = new File(ruta);
        File directorio = fichero.getParentFile();

        if (directorio != null && !directorio.exists()) {
            if (!directorio.mkdirs()) {
                throw new IOException("No se pudo crear el directorio.");
            }
        }
        Random aleatorio = new Random();

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(fichero))) {

            for (int i = 0; i < cantidad; i++) {
                int numero = minimo + aleatorio.nextInt(RANGO);

                if (i > 0) {
                    escritor.write(",");
                }

                escritor.write(String.valueOf(numero));
            }
        }
    }
    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Uso: java Generador <cantidad> <minimo> <ruta_fichero>");
            System.exit(1);
        }

        try {
            int cantidad = Integer.parseInt(args[0]);
            int minimo = Integer.parseInt(args[1]);

            new Generador(cantidad, minimo, args[2]);

        } catch (NumberFormatException e) {
            System.err.println("La cantidad y el minimo deben ser numeros enteros.");
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Error al escribir el fichero: " + e.getMessage());
            System.exit(2);
        }
    }
}