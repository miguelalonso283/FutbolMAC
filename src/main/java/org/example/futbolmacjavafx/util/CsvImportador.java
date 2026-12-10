package org.example.futbolmacjavafx.util;

import org.example.futbolmacjavafx.dao.PaisDB;
import org.example.futbolmacjavafx.modelo.Pais;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class CsvImportador {

    /** Devuelve {insertados, omitidos}. columna = nombre de la cabecera, p. ej. "NOMPAIS". */
    public static int[] importarPaises(File fichero, String columna) throws IOException {
        return importarPaises(fichero, columna, StandardCharsets.UTF_8);
    }

    public static int[] importarPaises(File fichero, String columna, Charset charset) throws IOException {
        int insertados = 0, omitidos = 0;
        try (BufferedReader br = Files.newBufferedReader(fichero.toPath(), charset)) {
            String cabecera = br.readLine();
            if (cabecera == null) return new int[]{0, 0};
            cabecera = cabecera.replace("\uFEFF", ""); // quita el BOM si existe

            // Detectamos el separador: el que más aparezca en la cabecera
            String sep = cuenta(cabecera, ';') >= cuenta(cabecera, ',') ? ";" : ",";

            // Buscamos en qué posición está la columna que queremos
            String[] cols = cabecera.split(sep, -1);
            int pos = -1;
            for (int i = 0; i < cols.length; i++) {
                if (cols[i].replace("\"", "").trim().equalsIgnoreCase(columna)) { pos = i; break; }
            }
            if (pos == -1) throw new IOException("No existe la columna " + columna + " en el CSV");

            String linea;
            while ((linea = br.readLine()) != null) {
                String[] campos = linea.split(sep, -1);
                if (campos.length <= pos) { omitidos++; continue; }

                String nombre = campos[pos].replace("\"", "").trim();
                if (nombre.isEmpty()) { omitidos++; continue; }

                if (PaisDB.insertarPais(new Pais(0, nombre)) > 0) insertados++;
                else omitidos++; // ya existía o falló
            }
        }
        return new int[]{insertados, omitidos};
    }

    private static int cuenta(String s, char c) {
        return (int) s.chars().filter(ch -> ch == c).count();
    }
}
