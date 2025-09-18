package vista;

import java.util.Scanner;
import model.EstadoCivil;
import model.estudiante;
import servicio.EstudianteDAO;

public class Main {

    public static void main(String[] args) {
        EstudianteDAO dao = new EstudianteDAO();
        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n--- Menú Estudiantes ---");
            System.out.println("1. Insertar Estudiante");
            System.out.println("2. Actualizar Estudiante");
            System.out.println("3. Eliminar Estudiante");
            System.out.println("4. Listar Estudiantes");
            System.out.println("5. Consultar por Email");
            System.out.println("6. Salir");
            System.out.print("Elija opción: ");
            opcion = sc.nextInt();

            switch (opcion) {
                case 1:
                    System.out.print("Nombre: ");
                    String nombre = sc.next();
                    System.out.print("Apellido: ");
                    String apellido = sc.next();
                    System.out.print("Email: ");
                    String email = sc.next();
                    System.out.print("Edad: ");
                    int edad = sc.nextInt();
                    System.out.print("Estado civil (SOLTERO, CASADO, VIUDO, UNION_LIBRE, DIVORCIADO): ");
                    EstadoCivil estado = EstadoCivil.valueOf(sc.next().toUpperCase());
                    dao.insertar(new estudiante(0, nombre, apellido, email, edad, estado));
                    break;
                case 2:
                    System.out.print("ID del estudiante a actualizar: ");
                    int idUp = sc.nextInt();
                    System.out.print("Nuevo nombre: ");
                    String nuevoNombre = sc.next();
                    System.out.print("Nuevo apellido: ");
                    String nuevoApellido = sc.next();
                    System.out.print("Nueva edad: ");
                    int nuevaEdad = sc.nextInt();
                    System.out.print("Nuevo estado civil (SOLTERO, CASADO, VIUDO, UNION_LIBRE, DIVORCIADO): ");
                    EstadoCivil nuevoEstado = EstadoCivil.valueOf(sc.next().toUpperCase());
                    dao.actualizar(idUp, nuevoNombre, nuevoApellido, nuevaEdad, nuevoEstado);
                    break;
                case 3:
                    System.out.print("ID del estudiante a eliminar: ");
                    int idDel = sc.nextInt();
                    dao.eliminar(idDel);
                    break;
                case 4:
                    dao.listar().forEach(System.out::println);
                    break;
                case 5:
                    System.out.print("Email: ");
                    String buscarEmail = sc.next();
                    System.out.println(dao.buscarPorEmail(buscarEmail));
                    break;
            }
        } while (opcion != 6);

        sc.close();
    }
}
