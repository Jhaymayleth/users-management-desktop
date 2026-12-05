package com.jcaa.usersmanagement.application.port.out.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fila genérica devuelta por una consulta del CEA.
 * Conserva el orden de las columnas del ResultSet para poder exportarlo tal cual.
 */
public final class CeaQueryRow {

  private final List<String> columnas;
  private final List<String> valores;

  public CeaQueryRow(final List<String> columnas, final List<String> valores) {
    this.columnas = Collections.unmodifiableList(new ArrayList<>(columnas));
    this.valores = Collections.unmodifiableList(new ArrayList<>(valores));
  }

  public List<String> columnas() {
    return columnas;
  }

  public List<String> valores() {
    return valores;
  }

  public String get(final String columna) {
    final int indice = columnas.indexOf(columna);
    return indice < 0 ? "" : valores.get(indice);
  }

  public Map<String, String> toMap() {
    final Map<String, String> mapa = new LinkedHashMap<>();
    for (int i = 0; i < columnas.size(); i++) {
      mapa.put(columnas.get(i), valores.get(i));
    }
    return mapa;
  }
}
