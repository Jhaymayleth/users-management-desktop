package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRequest;
import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRow;
import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CeaQueryServiceTest {

  private CeaQueryPort port;
  private CeaQueryService service;

  @BeforeEach
  void setUp() {
    port = Mockito.mock(CeaQueryPort.class);
    service = new CeaQueryService(port);
  }

  @Test
  void shouldDelegateValidQuery() {
    final CeaQueryRow fila = new CeaQueryRow(List.of("codigo"), List.of("P-001"));
    Mockito.when(port.execute(Mockito.any())).thenReturn(List.of(fila));

    final var resultado = service.execute(CeaQueryRequest.of(CeaQueryId.CATALOGO_DISPONIBLE));

    assertEquals(1, resultado.size());
    assertEquals("P-001", resultado.get(0).get("codigo"));
    Mockito.verify(port).execute(Mockito.any());
  }

  @Test
  void shouldRejectQueryWithoutBrandFilter() {
    assertThrows(IllegalArgumentException.class,
        () -> service.execute(CeaQueryRequest.of(CeaQueryId.PRODUCTOS_CON_MARCA)));
    Mockito.verifyNoInteractions(port);
  }

  @Test
  void shouldRejectQueryWithoutStockThreshold() {
    assertThrows(IllegalArgumentException.class,
        () -> service.execute(CeaQueryRequest.withText(CeaQueryId.PRODUCTOS_POR_AGOTARSE, "x")));
    Mockito.verifyNoInteractions(port);
  }
}
