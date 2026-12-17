package org.example.et_lavanderia_aquasur_moralespavon.model;

public enum ModalidadAtencion {
    NORMAL("Normal"),
    EXPRESS("Exprés");

    private final String nombre;

    ModalidadAtencion(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
