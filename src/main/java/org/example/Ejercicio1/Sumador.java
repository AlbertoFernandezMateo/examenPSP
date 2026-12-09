package org.example.Ejercicio1;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Sumador {

    public Sumador(String ruta) throws IOException {
        long suma = 0;
        String contenido;

        try (BufferedReader lector = new BufferedReader(new FileReader(ruta))) {
            contenido = lector.readLine();
        }

        if (contenido != null && !contenido.trim().isEmpty()) {
            String[] numeros = contenido.split(",");

            for (String numero : numeros) {
                suma += Long.parseLong(numero);
            }
        }
        System.out.println(suma);
    }
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Uso: java Sumador <ruta_fichero>");
            System.exit(1);
        }

        try {
            new Sumador(args[0]);

        } catch (NumberFormatException e) {
            System.err.println("El fichero contiene valores no numericos.");
            System.exit(1);
        } catch (IOException e) {
            System.err.println("No se pudo leer el fichero: " + e.getMessage());
            System.exit(2);
        }
    }
}