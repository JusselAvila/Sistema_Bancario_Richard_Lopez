import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        SistemaTurnos sistema = new SistemaTurnos();
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                mostrarMenu();
                if (!scanner.hasNextLine()) {
                    return;
                }
                String opcion = scanner.nextLine().trim();
                switch (opcion) {
                    case "1":
                        registrar(scanner, sistema);
                        break;
                    case "2":
                        Ticket atendido = sistema.atender();
                        if (atendido == null) {
                            System.out.println("No hay tickets en espera.");
                        } else {
                            System.out.println("Atendiendo " + atendido);
                        }
                        break;
                    case "3":
                        String fila = sistema.mostrarFila();
                        if (fila.isEmpty()) {
                            System.out.println("No hay tickets en espera.");
                        } else {
                            System.out.println("Fila de espera por orden de atención");
                            System.out.print(fila);
                        }
                        break;
                    case "4":
                        retirar(scanner, sistema);
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Opción inválida.");
                }
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n--- Turnos del banco ---");
        System.out.println("1. Registrar llegada");
        System.out.println("2. Atender siguiente ticket");
        System.out.println("3. Mostrar fila de espera");
        System.out.println("4. Retirar ticket");
        System.out.println("0. Salir");
        System.out.print("Opción: ");
    }

    private static void registrar(Scanner scanner, SistemaTurnos sistema) {
        System.out.println("1. General");
        System.out.println("2. Preferencial");
        System.out.println("3. Cambio de moneda");
        System.out.print("Tipo de atención: ");
        if (!scanner.hasNextLine()) {
            return;
        }

        TipoAtencion tipo;
        switch (scanner.nextLine().trim()) {
            case "1":
                tipo = TipoAtencion.GENERAL;
                break;
            case "2":
                tipo = TipoAtencion.PREFERENCIAL;
                break;
            case "3":
                tipo = TipoAtencion.CAMBIO_MONEDA;
                break;
            default:
                System.out.println("Tipo de atención inválido.");
                return;
        }
        System.out.println("Registrado " + sistema.registrar(tipo));
    }

    private static void retirar(Scanner scanner, SistemaTurnos sistema) {
        System.out.print("Número de ticket: ");
        if (!scanner.hasNextLine()) {
            return;
        }

        int numero;
        try {
            numero = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Introduce un número de ticket válido.");
            return;
        }
        if (numero <= 0) {
            System.out.println("Introduce un número de ticket válido.");
            return;
        }

        Ticket retirado = sistema.retirar(numero);
        if (retirado == null) {
            System.out.println("El ticket #" + numero + " no está en espera.");
        } else {
            System.out.println("Retirado " + retirado);
        }
    }
}
