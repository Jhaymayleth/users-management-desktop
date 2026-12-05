package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRequest;
import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRow;
import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryId;
import com.jcaa.usersmanagement.domain.exception.CeaQueryException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Adaptador de salida para las cinco consultas del CEA.
 *
 * <p>Usa JDBC puro y PreparedStatement para todos los valores ingresados por el usuario.
 * La conexión apunta al servicio relacional remoto (Supabase/PostgreSQL); la aplicación
 * no contiene ORM ni conoce la URL de la base.</p>
 */
public final class CeaQueryJdbcAdapter implements CeaQueryPort {

  private static final String CATALOGO = """
      SELECT p.codigo AS codigo, p.nombre AS nombre, 'producto' AS tipo,
             c.nombre AS categoria, p.precio_venta AS precio_venta, p.estado AS estado
      FROM producto p
      JOIN categoria c ON p.id_categoria = c.id_categoria
      WHERE p.estado = 'disponible'
      UNION ALL
      SELECT s.codigo, s.nombre, 'servicio', c.nombre, s.precio_venta, s.estado
      FROM servicio s
      JOIN categoria c ON s.id_categoria = c.id_categoria
      WHERE s.estado = 'disponible'
      ORDER BY 4, 2
      """;

  private static final String POR_MARCA = """
      SELECT codigo, nombre, marca, precio_compra, stock
      FROM producto
      WHERE marca ILIKE ?
      ORDER BY nombre
      """;

  private static final String POR_AGOTARSE = """
      SELECT codigo, nombre, marca, stock, estado
      FROM producto
      WHERE stock <= ? AND estado = 'disponible'
      ORDER BY stock, nombre
      """;

  private static final String PROVEEDORES_POR_AGOTARSE = """
      SELECT p.codigo AS codigo_producto, p.nombre AS producto, p.stock AS stock,
             pr.razon_social AS proveedor, pr.nit AS nit, pp.precio_compra AS precio_compra
      FROM producto p
      JOIN producto_proveedor pp ON p.id_producto = pp.id_producto
      JOIN proveedor pr ON pp.id_proveedor = pr.id_proveedor
      WHERE p.stock <= ? AND p.estado = 'disponible'
      ORDER BY p.stock, pr.razon_social
      """;

  private static final String PRECIO_VENTA = """
      SELECT p.codigo AS codigo, p.nombre AS nombre, p.marca AS marca,
             p.precio_compra AS precio_compra,
             ROUND(p.precio_compra * 1.35, 2) AS nuevo_precio_venta,
             COUNT(DISTINCT pp.id_proveedor) AS proveedores,
             COALESCE(SUM(pp.precio_compra), 0) AS total_compra_proveedores
      FROM producto p
      LEFT JOIN producto_proveedor pp ON p.id_producto = pp.id_producto
      GROUP BY p.id_producto, p.codigo, p.nombre, p.marca, p.precio_compra
      ORDER BY nuevo_precio_venta DESC
      """;

  private final Connection connection;

  public CeaQueryJdbcAdapter(final Connection connection) {
    this.connection = Objects.requireNonNull(connection, "connection");
  }

  @Override
  public List<CeaQueryRow> execute(final CeaQueryRequest request) {
    final String sql = sqlDe(request.id());
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      enlazarParametros(statement, request);
      try (ResultSet resultSet = statement.executeQuery()) {
        return mapear(resultSet);
      }
    } catch (final SQLException exception) {
      throw new CeaQueryException("Fallo al ejecutar la consulta " + request.id().numero(), exception);
    }
  }

  private String sqlDe(final CeaQueryId id) {
    return switch (id) {
      case CATALOGO_DISPONIBLE -> CATALOGO;
      case PRODUCTOS_CON_MARCA -> POR_MARCA;
      case PRODUCTOS_POR_AGOTARSE -> POR_AGOTARSE;
      case PROVEEDORES_POR_AGOTARSE -> PROVEEDORES_POR_AGOTARSE;
      case PRECIO_VENTA_RECALCULADO -> PRECIO_VENTA;
    };
  }

  private void enlazarParametros(final PreparedStatement statement, final CeaQueryRequest request)
      throws SQLException {
    switch (request.id()) {
      case PRODUCTOS_CON_MARCA ->
          statement.setString(1, "%" + request.filtroTexto() + "%");
      case PRODUCTOS_POR_AGOTARSE, PROVEEDORES_POR_AGOTARSE ->
          statement.setInt(1, request.filtroEntero());
      default -> { /* las demás consultas no reciben parámetros */ }
    }
  }

  private List<CeaQueryRow> mapear(final ResultSet resultSet) throws SQLException {
    final ResultSetMetaData meta = resultSet.getMetaData();
    final List<CeaQueryRow> filas = new ArrayList<>();
    while (resultSet.next()) {
      final List<String> columnas = new ArrayList<>();
      final List<String> valores = new ArrayList<>();
      for (int i = 1; i <= meta.getColumnCount(); i++) {
        columnas.add(meta.getColumnLabel(i));
        valores.add(resultSet.getString(i));
      }
      filas.add(new CeaQueryRow(columnas, valores));
    }
    return filas;
  }
}
