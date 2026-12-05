package com.jcaa.usersmanagement.application.service.dto.query;

/**
 * Identificadores de las cinco consultas del CEA implementadas en la Unidad 4.
 * El número coincide con el enunciado original del caso de estudio.
 */
public enum CeaQueryId {

  CATALOGO_DISPONIBLE(3, "Catálogo detallado de productos y servicios disponibles"),
  PRODUCTOS_CON_MARCA(5, "Listar todos los productos con marca, precio de compra y stock"),
  PRODUCTOS_POR_AGOTARSE(6, "Mostrar los productos que están por agotarse"),
  PROVEEDORES_POR_AGOTARSE(7, "Consultar los proveedores de los productos que están por agotarse"),
  PRECIO_VENTA_RECALCULADO(16, "Listar los productos con su nuevo precio de venta");

  private final int numero;
  private final String enunciado;

  CeaQueryId(final int numero, final String enunciado) {
    this.numero = numero;
    this.enunciado = enunciado;
  }

  public int numero() {
    return numero;
  }

  public String enunciado() {
    return enunciado;
  }
}
