package org.example.Ejercicio1;

import org.iesalandalus.programacion.utilidades.Entrada;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

public class Orquestador {

    public static void main(String[] args) {
        try {
            System.out.print("Cantidad de numeros a generar: ");
            int cantidad = Entrada.entero();

            System.out.print("Valor mas pequeno del intervalo: ");
            int minimo = Entrada.entero();

            System.out.print("Cantidad de valores del primer fichero temporal: ");
            int cantidadParte1 = Entrada.entero();

            System.out.print("Cantidad de valores del segundo fichero temporal: ");
            int cantidadParte2 = Entrada.entero();

            String ruta = "src/main/java/Recursos";
            String rutaNumeros = ruta + "/numeros.txt";

            if (cantidad <= 0) {
                System.err.println("La cantidad debe ser mayor que cero.");
                return;
            }

            if (cantidadParte1 < 0 || cantidadParte2 < 0 || cantidadParte1 + cantidadParte2 != cantidad) {
                System.err.println("Las cantidades de los ficheros temporales " + "deben sumar " + cantidad + ".");
                return;
            }

            if (!lanzarProcesoGenerador(cantidad, minimo, rutaNumeros)) {
                System.err.println("El proceso Generador no termino correctamente.");
                return;
            }

            File[] partes = dividirFichero(rutaNumeros, cantidadParte1, cantidadParte2);

            Process sumador1 = lanzarProcesoSumador(partes[0].getPath());
            Process sumador2 = lanzarProcesoSumador(partes[1].getPath());

            System.out.println("--- Lanzando Sumadores ---");

            long suma1 = leerResultado(sumador1);
            long suma2 = leerResultado(sumador2);

            System.out.println("========== RESULTADOS ==========");
            System.out.println("Valor sumador 1: " + suma1);
            System.out.println("Valor sumador 2: " + suma2);
            System.out.println("TOTAL FINAL: " + (suma1 + suma2));
            System.out.println("===============================");

        } catch (NumberFormatException e) {
            System.err.println("Los valores deben ser numeros enteros.");
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("El Orquestador fue interrumpido.");
        }
    }

    private static boolean lanzarProcesoGenerador(int cantidad, int minimo, String ruta) throws IOException, InterruptedException {

        System.out.println("--- Inicio: Lanzando Generador ---");

        ProcessBuilder pb = new ProcessBuilder("java", "-cp", System.getProperty("java.class.path"), "org.example.Ejercicio1.Generador", String.valueOf(cantidad), String.valueOf(minimo), ruta);

        pb.redirectError(ProcessBuilder.Redirect.INHERIT);

        Process proceso = pb.start();
        int codigoSalida = proceso.waitFor();

        if (codigoSalida == 0) {
            System.out.println("--- Generador: Fichero numeros.txt creado con exito ---");
            return true;
        }

        return false;
    }

    private static Process lanzarProcesoSumador(String ruta) throws IOException {

        ProcessBuilder pb = new ProcessBuilder("java", "-cp", System.getProperty("java.class.path"), "org.example.Ejercicio1.Sumador", ruta);

        pb.redirectError(ProcessBuilder.Redirect.INHERIT);

        return pb.start();
    }

    private static File[] dividirFichero(String ruta, int cantidadParte1, int cantidadParte2) throws IOException {

        System.out.println("--- Generador finalizado. Dividiendo ficheros ---");

        String contenido;

        try (BufferedReader lector = new BufferedReader(new FileReader(ruta))) {
            contenido = lector.readLine();
        }

        String[] datos;

        if (contenido == null || contenido.trim().isEmpty()) {
            datos = new String[0];
        } else {
            datos = contenido.split(",");
        }

        if (cantidadParte1 + cantidadParte2 != datos.length) {
            throw new IOException("Las cantidades indicadas no coinciden con " + "los numeros del fichero.");
        }

        File ficheroNumeros = new File(ruta);
        File parte1 = new File(ficheroNumeros.getParent(), "parte1.txt");
        File parte2 = new File(ficheroNumeros.getParent(), "parte2.txt");

        escribirFichero(parte1, datos, 0, cantidadParte1 - 1);

        escribirFichero(parte2, datos, cantidadParte1, datos.length - 1);

        return new File[]{parte1, parte2};
    }

    private static void escribirFichero(File fichero, String[] datos, int inicio, int fin) throws IOException {

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(fichero))) {

            for (int i = inicio; i <= fin; i++) {
                if (i > inicio) {
                    escritor.write(",");
                }

                escritor.write(datos[i]);
            }
        }
    }

    private static long leerResultado(Process proceso) throws IOException, InterruptedException {

        try (BufferedReader lector = new BufferedReader(new InputStreamReader(proceso.getInputStream()))) {

            String linea = lector.readLine();
            int codigoSalida = proceso.waitFor();

            if (codigoSalida != 0 || linea == null) {
                throw new IOException("El proceso Sumador termino con codigo " + codigoSalida);
            }

            try {
                return Long.parseLong(linea.trim());
            } catch (NumberFormatException e) {
                throw new IOException("El Sumador devolvio un resultado no valido.");
            }
        }
    }
}