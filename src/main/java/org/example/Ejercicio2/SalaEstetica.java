package org.example.Ejercicio2;

import org.iesalandalus.programacion.utilidades.Entrada;

public class SalaEstetica {

    private final int numSillas;
    private final int numClientes;

    private final Cliente[] salaEspera;
    private int primeraSilla = 0;
    private int clientesEnEspera = 0;

    private boolean duenaDormida = true;
    private int clientesLlegados = 0;

    private static class Cliente {
        private final int id;
        private boolean atendido = false;

        private Cliente(int id) {
            this.id = id;
        }
    }

    public SalaEstetica() {
        int cantidadSillas;
        int cantidadClientes;

        do {
            System.out.print("Cuantas sillas hay en la sala de espera: ");
            cantidadSillas = Entrada.entero();
        } while (cantidadSillas <= 0);

        do {
            System.out.print("Cuantos clientes llegaran: ");
            cantidadClientes = Entrada.entero();
        } while (cantidadClientes <= 0);

        numSillas = cantidadSillas;
        numClientes = cantidadClientes;
        salaEspera = new Cliente[numSillas];
    }

    public void llegaCliente(int id) {
        synchronized (this) {
            clientesLlegados++;

            System.out.println("Cliente " + id + " llega a la sala.");

            if (duenaDormida) {
                duenaDormida = false;
                System.out.println(">>> Duena: Me despertaron! Voy a atender al cliente.");
            }

            if (clientesEnEspera >= numSillas) {
                System.out.println("Cliente " + id + " encuentra la sala llena y se va enfadado.");
                notifyAll();
                return;
            }

            Cliente cliente = new Cliente(id);

            int posicion = (primeraSilla + clientesEnEspera) % numSillas;

            salaEspera[posicion] = cliente;
            clientesEnEspera++;

            System.out.println("Cliente " + id + " entra y se sienta en la sala de espera. " + "(Sillas libres: " + (numSillas - clientesEnEspera) + ")");

            notifyAll();

            while (!cliente.atendido) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            System.out.println("Cliente " + id + " abandona la sala.");
        }
    }

    public void trabaja() {
        while (true) {
            Cliente cliente;

            synchronized (this) {
                while (clientesEnEspera == 0 && clientesLlegados < numClientes) {

                    if (!duenaDormida) {
                        duenaDormida = true;
                        System.out.println("La duena se queda dormida...");
                    }

                    try {
                        wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }

                if (clientesEnEspera == 0 && clientesLlegados >= numClientes) {
                    break;
                }

                cliente = salaEspera[primeraSilla];
                salaEspera[primeraSilla] = null;

                primeraSilla = (primeraSilla + 1) % numSillas;
                clientesEnEspera--;

                System.out.println(">>> Duena: Atendiendo al cliente... (Tardare 10s)");
            }

            try {
                Thread.sleep(10_000);
            } catch (InterruptedException e) {
                synchronized (this) {
                    cliente.atendido = true;
                    notifyAll();
                }

                Thread.currentThread().interrupt();
                return;
            }

            synchronized (this) {
                cliente.atendido = true;

                System.out.println(">>> Duena: Cliente finalizado. Adios!");

                notifyAll();
            }
        }
    }

    public static void main(String[] args) {
        SalaEstetica sala = new SalaEstetica();

        System.out.println();
        System.out.println("===== INICIANDO SALA DE ESTETICA =====");
        System.out.println("Sillas en sala de espera: " + sala.numSillas);
        System.out.println("Clientes previstos: " + sala.numClientes);
        System.out.println("======================================");
        System.out.println("La duena se queda dormida...");

        Thread duena = new Thread(() -> sala.trabaja());
        duena.start();

        Thread[] clientes = new Thread[sala.numClientes];

        for (int i = 0; i < sala.numClientes; i++) {
            int id = i + 1;

            clientes[i] = new Thread(() -> sala.llegaCliente(id));
            clientes[i].start();
        }

        for (Thread cliente : clientes) {
            try {
                cliente.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        try {
            duena.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}