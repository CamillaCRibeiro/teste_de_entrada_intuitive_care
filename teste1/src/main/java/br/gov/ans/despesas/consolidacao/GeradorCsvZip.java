package br.gov.ans.despesas.consolidacao;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class GeradorCsvZip {

    public Path compactar(Path arquivoCsv, Path arquivoZip) throws IOException {
        Files.createDirectories(arquivoZip.getParent());
        try (OutputStream out = Files.newOutputStream(arquivoZip);
             ZipOutputStream zip = new ZipOutputStream(out)) {
            ZipEntry entry = new ZipEntry(arquivoCsv.getFileName().toString());
            zip.putNextEntry(entry);
            Files.copy(arquivoCsv, zip);
            zip.closeEntry();
        }
        return arquivoZip;
    }
}
