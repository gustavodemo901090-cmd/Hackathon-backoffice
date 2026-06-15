package br.edu.unialfa.util;

import java.io.File;
import java.io.IOException;

public interface Relatorio {
    File gerar(File destino) throws IOException;
}
