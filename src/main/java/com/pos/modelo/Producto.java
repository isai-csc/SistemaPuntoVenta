package com.pos.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Producto del catálogo. Las existencias se gestionan por separado. */
public class Producto {
    private final int id;
    private final String codigo;
    private String nombre;
    private String descripcion;
    private BigDecimal precioCompra;
    private BigDecimal precioVenta;
    private boolean activo;

    public Producto(int id, String codigo, String nombre, String descripcion,
                    BigDecimal precioCompra, BigDecimal precioVenta) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser positivo.");
        }
        this.id = id;
        this.codigo = validarTexto(codigo, "El código");
        setNombre(nombre);
        setDescripcion(descripcion);
        setPrecioCompra(precioCompra);
        setPrecioVenta(precioVenta);
        this.activo = true;
    }

    public int getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getPrecioCompra() {
        return precioCompra;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setNombre(String nombre) {
        this.nombre = validarTexto(nombre, "El nombre");
    }

    /** La descripción es opcional; un valor nulo se representa como texto vacío. */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion == null ? "" : descripcion.strip();
    }

    public void setPrecioCompra(BigDecimal precioCompra) {
        this.precioCompra = validarPrecio(precioCompra);
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = validarPrecio(precioVenta);
    }

    /** Margen monetario por unidad, no porcentaje. Puede ser negativo. */
    public BigDecimal calcularMargen() {
        return precioVenta.subtract(precioCompra);
    }

    public void desactivar() {
        activo = false;
    }

    @Override
    public String toString() {
        return "Producto{id=" + id + ", codigo='" + codigo + "', nombre='" + nombre
                + "', precioCompra=" + precioCompra + ", precioVenta=" + precioVenta
                + ", activo=" + activo + "}";
    }

    private static String validarTexto(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(campo + " es obligatorio.");
        }
        return texto.strip();
    }

    private static BigDecimal validarPrecio(BigDecimal precio) {
        if (precio == null || precio.signum() < 0) {
            throw new IllegalArgumentException("El precio debe ser un importe no negativo.");
        }
        return precio.setScale(2, RoundingMode.HALF_UP);
    }
}
