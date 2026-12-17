package org.example.et_lavanderia_aquasur_moralespavon.model;

public class LavadoSeco extends Servicio{
    private CategoriaPrenda categoria;
    private int cantidad;

    public LavadoSeco(ModalidadAtencion modalidad, CategoriaPrenda categoria, int cantidad) {
        super(modalidad);
        setCategoria(categoria);
        setCantidad(cantidad);
    }

    public CategoriaPrenda getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaPrenda categoria) {
        if(categoria == null){
            throw new IllegalArgumentException("Categoría es obligatoria");
        }
        this.categoria = categoria;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0){
            throw new IllegalArgumentException("Debe ser mayor que cero");
        }
        this.cantidad = cantidad;
    }

    @Override
    public double calcularValorBase() {
        return categoria.getTarifa() * cantidad;
    }
}
