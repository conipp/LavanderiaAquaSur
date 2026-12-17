package org.example.et_lavanderia_aquasur_moralespavon.model;

public abstract class Servicio implements ICalculable {
    private ModalidadAtencion modalidad;

    public Servicio(ModalidadAtencion modalidad) {
        setModalidad(modalidad);
    }

    public ModalidadAtencion getModalidad() {
        return modalidad;
    }

    public void setModalidad(ModalidadAtencion modalidad) {
        if(modalidad == null){
            throw new IllegalArgumentException("La modalidad es obligatoria");
        }
        this.modalidad = modalidad;
    }

    @Override
    public double calcularDescuento() {
        double base = calcularValorBase();
        if (base >= 30000){
            return base * 0.10;
        }else{
            return 0.0;
        }
    }

    @Override
    public double calcularSubtotal() {
        return calcularValorBase() - calcularDescuento();
    }

    @Override
    public double calcularRecargo() {
        if (this.modalidad == ModalidadAtencion.EXPRESS){
            return calcularSubtotal() * 0.20;
        }
        return 0.0;
    }

    @Override
    public double calcularValorFinal() {
        return Math.round(calcularSubtotal() + calcularRecargo());
    }
}
