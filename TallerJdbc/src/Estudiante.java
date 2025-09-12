import java.util.Locale;

public class Estudiante {
    private long id;
    private String nombre;
    private String apellido;
    private String correo;
    private int edad;
    private EstadoCivil estadoCivil;

    public Estudiante(long id, String nombre, String apellido, String correo, int edad, EstadoCivil estadoCivil) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.edad = edad;
        this.estadoCivil = estadoCivil;
    }

    public long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getCorreo() { return correo; }
    public int getEdad() { return edad; }
    public EstadoCivil getEstadoCivil() { return estadoCivil; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public void setEdad(int edad) { this.edad = edad; }
    public void setEstadoCivil(EstadoCivil estadoCivil) { this.estadoCivil = estadoCivil; }

    @Override
    public String toString() {
        return String.format(Locale.US,
                "Estudiante{id=%d, nombre='%s', apellido='%s', correo='%s', edad=%d, estado_civil=%s}",
                id, nombre, apellido, correo, edad, estadoCivil.name());
    }
    enum EstadoCivil {
        SOLTERO, CASADO, VIUDO, UNION_LIBRE, DIVORCIADO
    }
}
