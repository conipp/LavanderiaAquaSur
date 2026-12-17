package org.example.et_lavanderia_aquasur_moralespavon.model;

import java.util.Locale;

public class Cliente {
    private final String rut;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombres, String apellidos, String telefono, String correo) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT es obligatorio.");
        }
        String rutNormalizado = rut.strip().toUpperCase(Locale.ROOT);
        if (!rutNormalizado.matches("[0-9]{7,8}-[0-9K]")) {
            throw new IllegalArgumentException("Formato de RUT inválido. Ejemplo: 12345678-K.");
        }
        this.rut = rutNormalizado;
        setNombres(nombres);
        setApellidos(apellidos);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() { return rut; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }

    public void setNombres(String nombres) {
        if (nombres == null || nombres.isBlank()) throw new IllegalArgumentException("Los nombres son obligatorios.");
        this.nombres = nombres.strip();
    }

    public void setApellidos(String apellidos) {
        if (apellidos == null || apellidos.isBlank()) throw new IllegalArgumentException("Los apellidos son obligatorios.");
        this.apellidos = apellidos.strip();
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) throw new IllegalArgumentException("El teléfono es obligatorio.");
        this.telefono = telefono.strip();
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) throw new IllegalArgumentException("El correo es obligatorio.");
        String limpio = correo.strip();
        if (!limpio.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Formato de correo inválido. Ejemplo: correo@gmail.com.");
        }
        this.correo = limpio;
    }

    @Override
    public String toString() {
        return rut + " - " + nombres + " " + apellidos;
    }
}
