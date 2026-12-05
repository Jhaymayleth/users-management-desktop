package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRequest;
import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CeaQueryJdbcAdapterTest {

  private Connection connection;
  private PreparedStatement statement;
  private ResultSet resultSet;
  private ResultSetMetaData meta;
  private CeaQueryJdbcAdapter adapter;

  @BeforeEach
  void setUp() throws Exception {
    connection = Mockito.mock(Connection.class);
    statement = Mockito.mock(PreparedStatement.class);
    resultSet = Mockito.mock(ResultSet.class);
    meta = Mockito.mock(ResultSetMetaData.class);
    Mockito.when(connection.prepareStatement(Mockito.anyString())).thenReturn(statement);
    Mockito.when(statement.executeQuery()).thenReturn(resultSet);
    Mockito.when(resultSet.getMetaData()).thenReturn(meta);
    Mockito.when(meta.getColumnCount()).thenReturn(1);
    Mockito.when(meta.getColumnLabel(1)).thenReturn("codigo");
    Mockito.when(resultSet.next()).thenReturn(true, false);
    Mockito.when(resultSet.getString(1)).thenReturn("P-001");
    adapter = new CeaQueryJdbcAdapter(connection);
  }

  @Test
  void shouldUsePreparedStatementForTextFilter() throws Exception {
    final var filas = adapter.execute(
        CeaQueryRequest.withText(CeaQueryId.PRODUCTOS_CON_MARCA, "Simoniz"));

    assertEquals("P-001", filas.get(0).get("codigo"));
    Mockito.verify(statement).setString(1, "%Simoniz%");
    Mockito.verify(statement).executeQuery();
  }

  @Test
  void shouldUsePreparedStatementForStockThreshold() throws Exception {
    adapter.execute(CeaQueryRequest.withNumber(CeaQueryId.PRODUCTOS_POR_AGOTARSE, 5));

    Mockito.verify(statement).setInt(1, 5);
  }
}
