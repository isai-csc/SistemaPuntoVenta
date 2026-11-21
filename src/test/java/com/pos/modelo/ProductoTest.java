package com.pos.modelo;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProductoTest {
    private Producto producto() {
        return new Producto(1, " CAF-01 ", " Café ", null,
                new BigDecimal("10.10"), new BigDecimal("15.30"));
    }

    @Test
    public void creaProductoActivoConDatosNormalizados() {
        Producto producto = producto();
        assertEquals(1, producto.getId());
        assertEquals("CAF-01", producto.getCodigo());
        assertEquals("Café", producto.getNombre());
        assertEquals("", producto.getDescripcion());
        assertTrue(producto.isActivo());
        assertEquals(new BigDecimal("5.20"), producto.calcularMargen());
    }

    @Test
    public void permiteEditarSinCambiarIdentidad() {
        Producto producto = producto();
        producto.setNombre(" Café molido ");
        producto.setDescripcion(" Bolsa de 250 g ");
        producto.setPrecioCompra(new BigDecimal("12"));
        producto.setPrecioVenta(new BigDecimal("18"));
        assertEquals("Café molido", producto.getNombre());
        assertEquals("Bolsa de 250 g", producto.getDescripcion());
        assertEquals(new BigDecimal("12.00"), producto.getPrecioCompra());
        assertEquals(new BigDecimal("18.00"), producto.getPrecioVenta());
        assertEquals(new BigDecimal("6.00"), producto.calcularMargen());
        assertEquals(1, producto.getId());
        assertEquals("CAF-01", producto.getCodigo());
    }

    @Test
    public void redondeaImportesYPermiteCeroYMargenNegativo() {
        Producto producto = producto();
        producto.setPrecioCompra(new BigDecimal("0.105"));
        producto.setPrecioVenta(new BigDecimal("0.204"));
        assertEquals(new BigDecimal("0.11"), producto.getPrecioCompra());
        assertEquals(new BigDecimal("0.20"), producto.getPrecioVenta());
        assertEquals(new BigDecimal("0.09"), producto.calcularMargen());
        producto.setPrecioVenta(BigDecimal.ZERO);
        assertEquals(new BigDecimal("-0.11"), producto.calcularMargen());
    }

    @Test
    public void rechazaIdYTextosInvalidosAlCrear() {
        for (int id : new int[] {0, -1}) {
            rechaza(() -> new Producto(id, "A", "Café", "", BigDecimal.ZERO, BigDecimal.ZERO));
        }
        for (String texto : new String[] {null, "", " \t\n"}) {
            rechaza(() -> new Producto(1, texto, "Café", "", BigDecimal.ZERO, BigDecimal.ZERO));
            rechaza(() -> new Producto(1, "A", texto, "", BigDecimal.ZERO, BigDecimal.ZERO));
        }
    }

    @Test
    public void rechazaPreciosInvalidosEnConstructorYEdicionSinAlterarDatos() {
        Producto producto = producto();
        for (BigDecimal precio : new BigDecimal[] {null, new BigDecimal("-0.001")}) {
            rechaza(() -> new Producto(1, "A", "Café", "", precio, BigDecimal.ZERO));
            rechaza(() -> new Producto(1, "A", "Café", "", BigDecimal.ZERO, precio));
            rechaza(() -> producto.setPrecioCompra(precio));
            rechaza(() -> producto.setPrecioVenta(precio));
        }
        for (String nombre : new String[] {null, "", " "}) {
            rechaza(() -> producto.setNombre(nombre));
        }
        assertEquals("Café", producto.getNombre());
        assertEquals(new BigDecimal("10.10"), producto.getPrecioCompra());
        assertEquals(new BigDecimal("15.30"), producto.getPrecioVenta());
    }

    @Test
    public void bajaLogicaConservaDatosYEsRepetible() {
        Producto producto = producto();
        producto.desactivar();
        producto.desactivar();
        assertFalse(producto.isActivo());
        assertEquals(1, producto.getId());
        assertEquals("CAF-01", producto.getCodigo());
        assertEquals(new BigDecimal("5.20"), producto.calcularMargen());
        assertTrue(producto.toString().contains("CAF-01"));
        assertTrue(producto.toString().contains("activo=false"));
    }

    private static void rechaza(Runnable operacion) {
        try {
            operacion.run();
            fail("Se esperaba IllegalArgumentException");
        } catch (IllegalArgumentException esperado) {
            assertNotNull(esperado.getMessage());
        }
    }
}
