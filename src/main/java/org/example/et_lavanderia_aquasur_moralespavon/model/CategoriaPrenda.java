package org.example.et_lavanderia_aquasur_moralespavon.model;

public enum CategoriaPrenda {
    CAMISA("Camisa", 2500),
    PANTALON("Pantalón", 3000),
    CHAQUETA("Chaqueta", 5000),
    ABRIGO("Abrigo", 7000);

    private final String nombre;
    private final int tarifa;

    CategoriaPrenda(String nombre, int tarifa) {
        this.nombre = nombre;
        this.tarifa = tarifa;
    }

    public String getNombre() {
        return nombre;
    }

    public int getTarifa() {
        return tarifa;
    }

    @Override
    public String toString() {
        return nombre;
    }
}

