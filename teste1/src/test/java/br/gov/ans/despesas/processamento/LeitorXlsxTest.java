package br.gov.ans.despesas.processamento;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LeitorXlsxTest {

    @TempDir
    Path tempDir;

    private Path arquivoXlsx;

    @BeforeEach
    void criarTemplateXlsx() throws Exception {
        arquivoXlsx = tempDir.resolve("despesa_exemplo.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             OutputStream out = Files.newOutputStream(arquivoXlsx)) {
            var sheet = workbook.createSheet("dados");
            var header = sheet.createRow(0);
            header.createCell(0).setCellValue("VL_SALDO_FINAL");
            header.createCell(1).setCellValue("CONTA");
            header.createCell(2).setCellValue("SALDO_INICIAL");
            header.createCell(3).setCellValue("REG ANS");

            var row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue("999");
            row1.createCell(1).setCellValue("Outras despesas");
            row1.createCell(2).setCellValue("100");
            row1.createCell(3).setCellValue("111");

            var row2 = sheet.createRow(2);
            row2.createCell(0).setCellValue("3200");
            row2.createCell(1).setCellValue("Despesas com Eventos / Sinistros de assistência médico-hospitalar");
            row2.createCell(2).setCellValue("3000");
            row2.createCell(3).setCellValue("111");

            workbook.write(out);
        }
    }

    @Test
    void deveProcessarXlsxComColunasReordenadas() throws Exception {
        LeitorXlsx leitor = new LeitorXlsx();
        List<BigDecimal> valores = new ArrayList<>();

        leitor.processar(arquivoXlsx, (regAns, valor) -> valores.add(valor));

        assertEquals(1, valores.size());
        assertEquals(new BigDecimal("200"), valores.get(0));
    }
}
