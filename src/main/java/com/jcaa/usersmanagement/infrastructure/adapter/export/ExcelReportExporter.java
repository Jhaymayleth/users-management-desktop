package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import com.jcaa.usersmanagement.application.service.dto.export.ReportData;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/** Estrategia de exportación a Excel (.xlsx) usando Apache POI. */
public final class ExcelReportExporter implements ReportExporter {

  @Override
  public String format() {
    return "EXCEL";
  }

  @Override
  public String extension() {
    return "xlsx";
  }

  @Override
  public byte[] export(final ReportData data) {
    try (XSSFWorkbook workbook = new XSSFWorkbook();
         ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
      final XSSFSheet hoja = workbook.createSheet("Reporte");
      int indice = 0;
      final Row cabecera = hoja.createRow(indice++);
      for (int c = 0; c < data.columnas().size(); c++) {
        final Cell celda = cabecera.createCell(c);
        celda.setCellValue(data.columnas().get(c));
      }
      for (final java.util.List<String> valores : data.filas()) {
        final Row fila = hoja.createRow(indice++);
        for (int c = 0; c < valores.size(); c++) {
          fila.createCell(c).setCellValue(valores.get(c));
        }
      }
      for (int c = 0; c < data.columnas().size(); c++) {
        hoja.autoSizeColumn(c);
      }
      workbook.write(salida);
      return salida.toByteArray();
    } catch (final IOException exception) {
      throw new IllegalStateException("No se pudo generar el Excel del reporte", exception);
    }
  }
}
