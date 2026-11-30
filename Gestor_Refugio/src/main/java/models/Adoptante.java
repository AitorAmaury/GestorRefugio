package models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Adoptante {

    private String dni;
    private String nombre;
    private String apellidos;
    private String telefono;
    private String direccion;
    private String email;
    private LocalDate fechaRegistro;
    private List<String> especiesPreferidas = new ArrayList<>();
    private int edadMaximaPreferida;
    private boolean eliminado;

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public List<String> getEspeciesPreferidas() {
        return especiesPreferidas;
    }

    public void setEspeciesPreferidas(List<String> especiesPreferidas) {
        this.especiesPreferidas = especiesPreferidas;
    }

    public int getEdadMaximaPreferida() {
        return edadMaximaPreferida;
    }

    public void setEdadMaximaPreferida(int edadMaximaPreferida) {
        this.edadMaximaPreferida = edadMaximaPreferida;
    }

    public boolean isEliminado() {
        return eliminado;
    }

    public void setEliminado(boolean eliminado) {
        this.eliminado = eliminado;
    }
}