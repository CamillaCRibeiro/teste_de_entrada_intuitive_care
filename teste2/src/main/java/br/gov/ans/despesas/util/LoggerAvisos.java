package br.gov.ans.despesas.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class LoggerAvisos {

    private static final Logger LOGGER = Logger.getLogger(LoggerAvisos.class.getName());
    private static final List<String> AVISOS = Collections.synchronizedList(new ArrayList<>());

    private LoggerAvisos() {
    }

    public static void aviso(String mensagem) {
        AVISOS.add(mensagem);
        LOGGER.log(Level.WARNING, mensagem);
    }

    public static void erro(String mensagem) {
        LOGGER.log(Level.SEVERE, mensagem);
    }

    public static void info(String mensagem) {
        LOGGER.log(Level.INFO, mensagem);
    }

    public static List<String> avisosRegistrados() {
        return List.copyOf(AVISOS);
    }

    public static void limpar() {
        AVISOS.clear();
    }
}
