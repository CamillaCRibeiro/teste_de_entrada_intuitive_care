package br.gov.ans.despesas.processamento;

import br.gov.ans.despesas.util.LoggerAvisos;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;

public class LeitorXlsx {

    private final IdentificadorEsquema identificadorEsquema = new IdentificadorEsquema();
    private final DataFormatter formatter = new DataFormatter();

    public void processar(Path arquivo, ConsumidorDespesa consumidor) throws IOException {
        try (InputStream in = Files.newInputStream(arquivo);
             Workbook workbook = WorkbookFactory.create(in)) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();
            if (!rows.hasNext()) {
                return;
            }
            Row headerRow = rows.next();
            String[] cabecalho = extrairLinha(headerRow);
            var esquemaOpt = identificadorEsquema.identificarColunas(cabecalho);
            if (esquemaOpt.isEmpty()) {
                LoggerAvisos.aviso("Arquivo XLSX ignorado (cabeçalho não reconhecido): " + arquivo.getFileName());
                return;
            }
            EsquemaArquivo esquema = esquemaOpt.get();
            while (rows.hasNext()) {
                Row row = rows.next();
                String[] colunas = extrairLinha(row);
                processarColunas(colunas, esquema, consumidor);
            }
        } catch (Exception e) {
            if (e instanceof IOException io) {
                throw io;
            }
            throw new IOException("Erro ao processar XLSX " + arquivo, e);
        }
    }

    void processarColunas(String[] colunas, EsquemaArquivo esquema, ConsumidorDespesa consumidor) throws Exception {
        String descricao = valor(colunas, esquema.indiceDescricao());
        if (!FiltroEventosSinistros.aceita(descricao)) {
            return;
        }
        String regAns = valor(colunas, esquema.indiceRegAns());
        if (regAns.isBlank()) {
            return;
        }
        BigDecimal saldoInicial = ConversorNumerico.parse(valor(colunas, esquema.indiceSaldoInicial()));
        BigDecimal saldoFinal = ConversorNumerico.parse(valor(colunas, esquema.indiceSaldoFinal()));
        consumidor.aceitar(regAns, saldoFinal.subtract(saldoInicial));
    }

    private String[] extrairLinha(Row row) {
        int last = row.getLastCellNum();
        if (last < 0) {
            return new String[0];
        }
        String[] valores = new String[last];
        for (int i = 0; i < last; i++) {
            Cell cell = row.getCell(i);
            valores[i] = cell == null ? "" : formatter.formatCellValue(cell).trim();
        }
        return valores;
    }

    private String valor(String[] colunas, int indice) {
        if (indice < 0 || indice >= colunas.length) {
            return "";
        }
        return colunas[indice] == null ? "" : colunas[indice].trim();
    }
}
