package main;

import service.EstudianteServices;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Scanner;

public class App {
    static String url = "jdbc:mysql://localhost:3306/TallerJDBC?useSSL=false&serverTimezone=UTC";
    static String userName = "root";
    static String password = "";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(url, userName, password); Scanner in = new Scanner(System.in)) {

            EstudianteServices svc = new EstudianteServices();
            svc.crearTablaSiNoExiste(conn);

            int opt;
            do {
                mostrarMenu();
                opt = leerEntero(in, "Elige opción: ");
                switch (opt) {
                    case 1 ->
                            svc.insertarEstudianteConValores(conn, in);
                    case 2 ->
                            svc.actualizarEstudianteConValores(conn, in);
                    case 3 ->
                            svc.eliminarEstudianteConValores(conn, in);
                    case 4 ->
                            svc.obtenerEstudiantes(conn);
                    case 5 ->
                            svc.consultarPorEmail(conn, in);
                    case 6 ->
                            System.out.println("Saliendo...");
                    default ->
                            System.out.println("Opción inválida.");
                }
                System.out.println();
            } while (opt != 6);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void mostrarMenu() {
        System.out.println("===== MENÚ ESTUDIANTES (TallerJDBC) =====");
        System.out.println("1) Insertar Estudiante");
        System.out.println("2) Actualizar Estudiante (nombre, apellido, edad, estado civil)");
        System.out.println("3) Eliminar Estudiante");
        System.out.println("4) Consultar todos los estudiantes");
        System.out.println("5) Consultar Estudiante por email");
        System.out.println("6) Salir");
    }

    private static int leerEntero(Scanner in, String msg) {
        while (true) {
            try {
                System.out.print(msg);
                return Integer.parseInt(in.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Ingrese un número válido.");
            }
        }
    }
}
