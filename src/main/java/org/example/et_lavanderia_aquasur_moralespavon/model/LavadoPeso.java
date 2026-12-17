package org.example.et_lavanderia_aquasur_moralespavon.model;

public class LavadoPeso extends Servicio {
    private double peso;
    private static final double TARIFA_KILO = 3500.0;

    public LavadoPeso(ModalidadAtencion modalidad, double peso) {
        super(modalidad);
        setPeso(peso);
    }

    public double getPeso() { return peso; }

    public void setPeso(double peso) {
        if (!Double.isFinite(peso) || peso < 1.0) {
            throw new IllegalArgumentException("El peso debe ser un número válido e igual o superior a 1 kg.");
        }
        this.peso = peso;
    }

    @Override
    public double calcularValorBase() {
            return peso * TARIFA_KILO;
        }

}
