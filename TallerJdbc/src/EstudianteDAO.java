import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
public class EstudianteDAO {
    private final Connection conn;

    public EstudianteDAO(Connection conn) {
        this.conn = conn;
    }
      // insertar estudiante
    public void insertar(Estudiante e) throws SQLException {
        final String sql = """
            INSERT INTO estudiantes (nombre, apellido, correo, edad, estado_civil)
            VALUES (?, ?, ?, ?, ?::estado_civil)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getApellido());
            ps.setString(3, e.getCorreo());
            ps.setInt(4, e.getEdad());
            ps.setString(5, e.getEstadoCivil().name());
            ps.executeUpdate();
        }
    }
    //actualizar estudiante
    public int actualizarPorCorreo(Estudiante e) throws SQLException {
        final String sql = """
            UPDATE estudiantes
               SET nombre = ?, apellido = ?, edad = ?, estado_civil = ?::estado_civil
             WHERE correo = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getApellido());
            ps.setInt(3, e.getEdad());
            ps.setString(4, e.getEstadoCivil().name());
            ps.setString(5, e.getCorreo());
            return ps.executeUpdate();
        }
    }
    //eliminar estudiante por correo
    public int eliminarPorCorreo(String correo) throws SQLException {
        final String sql = "DELETE FROM estudiantes WHERE correo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, correo);
            return ps.executeUpdate();
        }
    }
    //listar todos los estudiantes
    public List<Estudiante> listarTodos() throws SQLException {
        final String sql = "SELECT id, nombre, apellido, correo, edad, estado_civil FROM estudiantes ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Estudiante> out = new ArrayList<>();
            while (rs.next()) {
                out.add(mapRow(rs));
            }
            return out;
        }
    }

    //busca por correo
    public Estudiante buscarPorCorreo(String correo) throws SQLException {
        final String sql = "SELECT id, nombre, apellido, correo, edad, estado_civil FROM estudiantes WHERE correo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        }
    }

    private Estudiante mapRow(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String nombre = rs.getString("nombre");
        String apellido = rs.getString("apellido");
        String correo = rs.getString("correo");
        int edad = rs.getInt("edad");
        String ecStr = rs.getString("estado_civil");
        Estudiante.EstadoCivil ec = Estudiante.EstadoCivil.valueOf(ecStr);
        return new Estudiante(id, nombre, apellido, correo, edad, ec);
    }
}
