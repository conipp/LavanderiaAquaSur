package org.example.et_lavanderia_aquasur_moralespavon.model;

import java.time.LocalDate;

public class Orden {
    private final String codigo;
    private final Cliente cliente;
    private final LocalDate fechaIngreso;
    private final Servicio servicio;
    private EstadoOrden estado;

    public Orden(String codigo, Cliente cliente, Servicio servicio) {
        this(codigo, cliente, LocalDate.now(), servicio, EstadoOrden.PENDIENTE);
    }

    public Orden(String codigo, Cliente cliente, LocalDate fechaIngreso, Servicio servicio, EstadoOrden estado) {
        if (codigo == null || codigo.isBlank()) throw new IllegalArgumentException("El código de la orden es obligatorio.");
        if (cliente == null) throw new IllegalArgumentException("La orden debe tener un cliente registrado.");
        if (fechaIngreso == null) throw new IllegalArgumentException("La fecha de ingreso es obligatoria.");
        if (servicio == null) throw new IllegalArgumentException("La orden debe tener un servicio.");
        if (estado == null) throw new IllegalArgumentException("El estado de la orden es obligatorio.");
        this.codigo = codigo.strip();
        this.cliente = cliente;
        this.fechaIngreso = fechaIngreso;
        this.servicio = servicio;
        this.estado = estado;
    }

    public void ordenEntregada() {
        if (estado == EstadoOrden.ENTREGADA) throw new IllegalStateException("La orden ya fue entregada y no puede modificarse.");
        estado = EstadoOrden.ENTREGADA;
    }

    public void validarEliminable() {
        if (estado == EstadoOrden.ENTREGADA) {
            throw new IllegalStateException("No se puede eliminar una orden entregada.");
        }
    }

    public void cambiarModalidad(ModalidadAtencion nuevaModalidad) {
        validarPendiente();
        servicio.setModalidad(nuevaModalidad);
    }

    public void cambiarPeso(double nuevoPeso) {
        validarPendiente();
        if (!(servicio instanceof LavadoPeso lavado)) throw new IllegalStateException("Esta orden no corresponde a lavado por peso.");
        lavado.setPeso(nuevoPeso);
    }

    public void cambiarDatosSeco(CategoriaPrenda nuevaCategoria, int nuevaCantidad) {
        validarPendiente();
        if (!(servicio instanceof LavadoSeco lavado)) throw new IllegalStateException("Esta orden no corresponde a lavado en seco.");
        lavado.setCategoria(nuevaCategoria);
        lavado.setCantidad(nuevaCantidad);
    }

    private void validarPendiente() {
        if (estado == EstadoOrden.ENTREGADA) throw new IllegalStateException("No se puede modificar una orden entregada.");
    }

    public String getCodigo() { return codigo; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public Servicio getServicio() { return servicio; }
    public EstadoOrden getEstado() { return estado; }
}