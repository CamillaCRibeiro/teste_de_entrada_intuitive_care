package br.gov.ans.despesas.download;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ExtratorZip {

    public Path extrair(Path arquivoZip, Path diretorioDestino) throws IOException {
        Files.createDirectories(diretorioDestino);
        try (InputStream in = Files.newInputStream(arquivoZip);
             ZipInputStream zip = new ZipInputStream(in)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    Files.createDirectories(diretorioDestino.resolve(entry.getName()));
                } else {
                    Path destino = diretorioDestino.resolve(entry.getName());
                    Files.createDirectories(destino.getParent());
                    Files.copy(zip, destino);
                }
                zip.closeEntry();
            }
        }
        return diretorioDestino;
    }

    public void limparDiretorio(Path diretorio) throws IOException {
        if (diretorio == null || !Files.exists(diretorio)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(diretorio)) {
            walk.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    // limpeza best-effort
                }
            });
        }
    }
}
