package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import com.jcaa.usersmanagement.application.service.dto.export.ReportData;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;

/** Estrategia de exportación a PDF usando OpenPDF. */
public final class PdfReportExporter implements ReportExporter {

  @Override
  public String format() {
    return "PDF";
  }

  @Override
  public String extension() {
    return "pdf";
  }

  @Override
  public byte[] export(final ReportData data) {
    final ByteArrayOutputStream salida = new ByteArrayOutputStream();
    try {
      final Document documento = new Document();
      PdfWriter.getInstance(documento, salida);
      documento.open();
      documento.add(new Paragraph("Reporte: " + data.consulta()));
      documento.add(new Paragraph("Registros: " + data.cantidadRegistros()));
      documento.add(new Paragraph(" "));

      final PdfPTable tabla = new PdfPTable(data.columnas().size());
      tabla.setWidthPercentage(100);
      data.columnas().forEach(columna -> tabla.addCell(new PdfPCell(new Phrase(columna))));
      data.filas().forEach(valores ->
          valores.forEach(valor -> tabla.addCell(new PdfPCell(new Phrase(valor)))));
      documento.add(tabla);
      documento.close();
      return salida.toByteArray();
    } catch (final DocumentException exception) {
      throw new IllegalStateException("No se pudo generar el PDF del reporte", exception);
    }
  }
}
