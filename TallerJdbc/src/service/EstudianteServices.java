package service;

import entity.EstadoCivil;
import entity.EstudianteModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;


public class EstudianteServices {


    public void crearTablaSiNoExiste(Connection conn) throws SQLException {
        String sql = ""
                + "CREATE TABLE IF NOT EXISTS estudiantes ("
                + " id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                + " nombre VARCHAR(100) NOT NULL,"
                + " apellido VARCHAR(100) NOT NULL,"
                + " correo VARCHAR(255) NOT NULL,"
                + " edad TINYINT UNSIGNED NOT NULL,"
                + " estado_civil ENUM('SOLTERO','CASADO','VIUDO','UNION_LIBRE','DIVORCIADO') NOT NULL,"
                + " CONSTRAINT uq_estudiantes_correo UNIQUE (correo),"
                + " CONSTRAINT chk_edad CHECK (edad BETWEEN 0 AND 120)"
                + ")";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.execute();
        }
    }




    public void insertarEstudianteConValores(Connection conn, Scanner in) throws SQLException {
        System.out.print("Nombre: ");
        String nombre = in.nextLine().trim();
        System.out.print("Apellido: ");
        String apellido = in.nextLine().trim();
        System.out.print("Correo: ");
        String correo = in.nextLine().trim();
        int edad = leerEdad(in);
        EstadoCivil ec = leerEstadoCivil(in);

        String sql = "INSERT INTO estudiantes (nombre, apellido, correo, edad, estado_civil) VALUES (?,?,?,?,?)";
        try (PreparedStatement stm = conn.prepareStatement(sql)) {
            stm.setString(1, nombre);
            stm.setString(2, apellido);
            stm.setString(3, correo);
            stm.setInt(4, edad);
            stm.setString(5, ec.name());
            int rs = stm.executeUpdate();
            System.out.println(rs > 0 ? "Insertado" : "Fallo en la inserción");
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println("⚠️ Correo duplicado.");
            } else {
                throw e;
            }
        }
    }

    public void actualizarEstudianteConValores(Connection conn, Scanner in) throws SQLException {
        System.out.print("ID a actualizar: ");
        long id = Long.parseLong(in.nextLine().trim());

        EstudianteModel actual = buscarPorId(conn, id);
        if (actual == null) {
            System.out.println("⚠️ No existe el id=" + id);
            return;
        }
        System.out.println("Actual: " + actual);

        System.out.print("Nuevo nombre (enter para mantener): ");
        String nombre = in.nextLine().trim();
        if (nombre.isBlank()) {
            nombre = actual.getNombre();
        }

        System.out.print("Nuevo apellido (enter para mantener): ");
        String apellido = in.nextLine().trim();
        if (apellido.isBlank()) {
            apellido = actual.getApellido();
        }

        System.out.print("Nueva edad (enter para mantener " + actual.getEdad() + "): ");
        String edadStr = in.nextLine().trim();
        int edad = edadStr.isBlank() ? actual.getEdad() : Integer.parseInt(edadStr);
        if (edad < 0 || edad > 120) {
            System.out.println("Edad fuera de rango.");
            return;
        }

        System.out.print("¿Cambiar estado civil? (s/N): ");
        String ch = in.nextLine().trim();
        EstadoCivil ec = actual.getEstadoCivil();
        if (ch.equalsIgnoreCase("s")) {
            ec = leerEstadoCivil(in);
        }

        String sql = "UPDATE estudiantes SET nombre=?, apellido=?, edad=?, estado_civil=? WHERE id=?";
        try (PreparedStatement stm = conn.prepareStatement(sql)) {
            stm.setString(1, nombre);
            stm.setString(2, apellido);
            stm.setInt(3, edad);
            stm.setString(4, ec.name());
            stm.setLong(5, id);
            int rs = stm.executeUpdate();
            System.out.println(rs > 0 ? "Actualizado" : "Fallo en la actualización");
        }
    }

    public void eliminarEstudianteConValores(Connection conn, Scanner in) throws SQLException {
        System.out.print("ID a eliminar: ");
        long id = Long.parseLong(in.nextLine().trim());
        String sql = "DELETE FROM estudiantes WHERE id=?";
        try (PreparedStatement stm = conn.prepareStatement(sql)) {
            stm.setLong(1, id);
            int rs = stm.executeUpdate();
            System.out.println(rs > 0 ? "Eliminado" : "Eliminación fallida");
        }
    }

    public void obtenerEstudiantes(Connection conn) throws SQLException {
        String sql = "SELECT id,nombre,apellido,correo,edad,estado_civil FROM estudiantes ORDER BY id";
        try (PreparedStatement stm = conn.prepareStatement(sql); ResultSet rs = stm.executeQuery()) {
            boolean any = false;
            while (rs.next()) {
                any = true;
                long id = rs.getLong("id");
                String nombre = rs.getString("nombre");
                String apellido = rs.getString("apellido");
                String correo = rs.getString("correo");
                int edad = rs.getInt("edad");
                String estadoCivil = rs.getString("estado_civil");
                System.out.printf("ID=%d | %s %s | %s | edad=%d | %s%n",
                        id, nombre, apellido, correo, edad, estadoCivil);
            }
            if (!any) {
                System.out.println("(sin registros)");
            }
            System.out.println("Consulta finalizada.");
        }
    }

    public void consultarPorEmail(Connection conn, Scanner in) throws SQLException {
        System.out.print("Correo a buscar: ");
        String correo = in.nextLine().trim();
        EstudianteModel e = buscarPorEmail(conn, correo);
        if (e == null) {
            System.out.println("⚠️ No existe estudiante con ese correo.");
        } else {
            System.out.println(e);
        }
    }

    private EstudianteModel buscarPorId(Connection conn, long id) throws SQLException {
        String sql = "SELECT id,nombre,apellido,correo,edad,estado_civil FROM estudiantes WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                EstudianteModel e = new EstudianteModel();
                e.setId(rs.getLong("id"));
                e.setNombre(rs.getString("nombre"));
                e.setApellido(rs.getString("apellido"));
                e.setCorreo(rs.getString("correo"));
                e.setEdad(rs.getInt("edad"));
                e.setEstadoCivil(EstadoCivil.valueOf(rs.getString("estado_civil")));
                return e;
            }
        }
    }

    private EstudianteModel buscarPorEmail(Connection conn, String correo) throws SQLException {
        String sql = "SELECT id,nombre,apellido,correo,edad,estado_civil FROM estudiantes WHERE correo=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                EstudianteModel e = new EstudianteModel();
                e.setId(rs.getLong("id"));
                e.setNombre(rs.getString("nombre"));
                e.setApellido(rs.getString("apellido"));
                e.setCorreo(rs.getString("correo"));
                e.setEdad(rs.getInt("edad"));
                e.setEstadoCivil(EstadoCivil.valueOf(rs.getString("estado_civil")));
                return e;
            }
        }
    }

    private int leerEdad(Scanner in) {
        while (true) {
            try {
                System.out.print("Edad (0-120): ");
                int edad = Integer.parseInt(in.nextLine().trim());
                if (edad < 0 || edad > 120) {
                    throw new IllegalArgumentException();
                }
                return edad;
            } catch (Exception ex) {
                System.out.println("Edad inválida. Intenta de nuevo.");
            }
        }
    }

    private EstadoCivil leerEstadoCivil(Scanner in) {
        System.out.println("Estado civil: 1) SOLTERO  2) CASADO  3) VIUDO  4) UNION_LIBRE  5) DIVORCIADO");
        while (true) {
            try {
                System.out.print("Elige (1-5): ");
                int opt = Integer.parseInt(in.nextLine().trim());
                return EstadoCivil.fromMenu(opt);
            } catch (Exception ex) {
                System.out.println("Opción inválida. Intenta de nuevo.");
            }
        }
    }
}
