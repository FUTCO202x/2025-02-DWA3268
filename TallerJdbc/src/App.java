import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class App {
    //credenciales de conexion
    private static final String URL = "jdbc:postgresql://localhost:5432/Taller";
    private static final String USER = "postgres";
    private static final String PASSWORD = "Abc123456";

    public static void main(String[] args) throws Exception {
        // Carga del driver
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException ignored) {}

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Scanner sc = new Scanner(System.in)) {

            EstudianteDAO dao = new EstudianteDAO(conn);

            int opcion;
            do {
                mostrarMenu();
                opcion = leerEntero(sc, "Elige una opción: ");
                switch (opcion) {
                    case 1 -> insertarEstudiante(sc, dao);
                    case 2 -> actualizarEstudiante(sc, dao);
                    case 3 -> eliminarEstudiante(sc, dao);
                    case 4 -> listarTodos(dao);
                    case 5 -> consultarPorEmail(sc, dao);
                    case 6 -> System.out.println("Saliendo... ¡Hasta luego!");
                    default -> System.out.println("Opción inválida.");
                }
                System.out.println();
            } while (opcion != 6);

        } catch (SQLException e) {
            System.err.println("[ERROR DB] " + e.getMessage());
        }
    }

    private static void mostrarMenu() {
        System.out.println("============== MENÚ ==============");
        System.out.println("1. Insertar Estudiante");
        System.out.println("2. Actualizar Estudiante (nombre, apellido, edad, estado civil)");
        System.out.println("3. Eliminar Estudiante");
        System.out.println("4. Consultar todos los estudiantes");
        System.out.println("5. Consultar Estudiante por email");
        System.out.println("6. Salir");
        System.out.println("==================================");
    }
   // verificar numero
    private static int leerEntero(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException ignored) {
                System.out.println("Ingresa un número válido.");
            }
        }
    }
//verificar numero
    private static long leerLong(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                return Long.parseLong(s);
            } catch (NumberFormatException ignored) {
                System.out.println("Ingresa un número válido.");
            }
        }
    }
    //validar si esta vacio
    private static String leerNoVacio(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Este campo no puede estar vacío.");
        }
    }
// valida si el estado civil esta en las opciones
    private static Estudiante.EstadoCivil leerEstadoCivil(Scanner sc) {
        System.out.println("Estado civil:");
        Estudiante.EstadoCivil[] values = Estudiante.EstadoCivil.values();
        for (int i = 0; i < values.length; i++) {
            System.out.printf("%d) %s%n", i + 1, values[i].name());
        }
        while (true) {
            int v = leerEntero(sc, "Elige 1-" + values.length + ": ");
            if (v >= 1 && v <= values.length) return values[v - 1];
            System.out.println("Opción inválida.");
        }
    }

    //OPCIONES DEL MENÚ

    private static void insertarEstudiante(Scanner sc, EstudianteDAO dao) {
        String nombre = leerNoVacio(sc, "Nombre: ");
        String apellido = leerNoVacio(sc, "Apellido: ");
        String correo = leerNoVacio(sc, "Correo: ");
        int edad = leerEntero(sc, "Edad: ");
        Estudiante.EstadoCivil ec = leerEstadoCivil(sc);

        Estudiante e = new Estudiante(0L, nombre, apellido, correo, edad, ec);
        try {
            dao.insertar(e);
            System.out.println("Insertado correctamente.");
        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                System.out.println("No se pudo insertar: correo ya existe.");
            } else {
                System.out.println("[DB] " + ex.getMessage());
            }
        }
    }

    private static void actualizarEstudiante(Scanner sc, EstudianteDAO dao) {
        String correo = leerNoVacio(sc, "Correo del estudiante a actualizar: ");

        try {
            Estudiante actual = dao.buscarPorCorreo(correo);
            if (actual == null) {
                System.out.println("No existe un estudiante con ese correo.");
                return;
            }
            System.out.println("Estudiante actual: " + actual);

            String nombre = leerNoVacio(sc, "Nuevo nombre: ");
            String apellido = leerNoVacio(sc, "Nuevo apellido: ");
            int edad = leerEntero(sc, "Nueva edad: ");
            Estudiante.EstadoCivil ec = leerEstadoCivil(sc);

            actual.setNombre(nombre);
            actual.setApellido(apellido);
            actual.setEdad(edad);
            actual.setEstadoCivil(ec);

            int rows = dao.actualizarPorCorreo(actual);
            System.out.println(rows > 0 ? "Actualizado correctamente." : "No se actualizó.");
        } catch (SQLException ex) {
            System.out.println("[DB] " + ex.getMessage());
        }
    }

    private static void eliminarEstudiante(Scanner sc, EstudianteDAO dao) {
        String correo = leerNoVacio(sc, "Correo del estudiante a eliminar: ");
        try {
            int rows = dao.eliminarPorCorreo(correo);
            System.out.println(rows > 0 ? "Eliminado correctamente." : "No se encontró el correo.");
        } catch (SQLException ex) {
            System.out.println("[DB] " + ex.getMessage());
        }
    }

    private static void listarTodos(EstudianteDAO dao) {
        try {
            List<Estudiante> lista = dao.listarTodos();
            if (lista.isEmpty()) {
                System.out.println("No hay estudiantes.");
            } else {
                lista.forEach(System.out::println);
            }
        } catch (SQLException ex) {
            System.out.println("[DB] " + ex.getMessage());
        }
    }

    private static void consultarPorEmail(Scanner sc, EstudianteDAO dao) {
        String correo = leerNoVacio(sc, "Correo a consultar: ");
        try {
            Estudiante e = dao.buscarPorCorreo(correo);
            if (e == null) System.out.println("No existe un estudiante con ese correo.");
            else System.out.println(e);
        } catch (SQLException ex) {
            System.out.println("[DB] " + ex.getMessage());
        }
    }

}

