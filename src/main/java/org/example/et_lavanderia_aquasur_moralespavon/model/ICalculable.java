package org.example.et_lavanderia_aquasur_moralespavon.model;

public interface ICalculable {
    double calcularValorBase();

    double calcularDescuento();

    double calcularSubtotal();

    double calcularRecargo();

    double calcularValorFinal();
}
