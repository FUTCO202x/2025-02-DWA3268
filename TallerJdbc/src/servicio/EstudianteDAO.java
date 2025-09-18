package servicio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import connection.conexion;
import model.EstadoCivil;
import model.estudiante;

public class EstudianteDAO {

    public void insertar(estudiante e) {
        String sql = "INSERT INTO estudiantes(nombre, apellido, email, edad, estado_civil) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = conexion.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getApellido());
            ps.setString(3, e.getEmail());
            ps.setInt(4, e.getEdad());
            ps.setString(5, e.getEstadoCivil().name()); // Enum a String
            ps.executeUpdate();
            System.out.println("✅ Estudiante insertado con éxito.");
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public void actualizar(int id, String nombre, String apellido, int edad, EstadoCivil estadoCivil) {
        String sql = "UPDATE estudiantes SET nombre=?, apellido=?, edad=?, estado_civil=? WHERE id=?";
        try (Connection conn = conexion.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, apellido);
            ps.setInt(3, edad);
            ps.setString(4, estadoCivil.name());
            ps.setInt(5, id);
            ps.executeUpdate();
            System.out.println("✅ Estudiante actualizado.");
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public void eliminar(int id) {
        String sql = "DELETE FROM estudiantes WHERE id=?";
        try (Connection conn = conexion.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("✅ Estudiante eliminado.");
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public List<estudiante> listar() {
        List<estudiante> lista = new ArrayList<>();
        String sql = "SELECT * FROM estudiantes";
        try (Connection conn = conexion.getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                estudiante e = new estudiante(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("email"),
                        rs.getInt("edad"),
                        EstadoCivil.valueOf(rs.getString("estado_civil")) // String → Enum
                );
                lista.add(e);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return lista;
    }

    public estudiante buscarPorEmail(String email) {
        estudiante e = null;
        String sql = "SELECT * FROM estudiantes WHERE email=?";
        try (Connection conn = conexion.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                e = new estudiante(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("email"),
                        rs.getInt("edad"),
                        EstadoCivil.valueOf(rs.getString("estado_civil"))
                );
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return e;
    }
}
