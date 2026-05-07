package sentiment_analyzer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public class SentimentAnalyzer {

    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_GREEN = "\u001B[32m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_YELLOW = "\u001B[33m";

    // Usamos Set<String> para búsquedas porque contains() en un Set es O(1) promedio.
    // Con una List<String>, contains() sería O(n) y se volvería lento con muchos tokens.
    public static Set<String> cargarLexicon(String ruta) {
        try {
            return Files.readAllLines(Path.of(ruta), StandardCharsets.UTF_8).stream()
                    .map(String::trim)
                    .filter(linea -> !linea.isEmpty())
                    .map(String::toLowerCase)
                    .collect(Collectors.toSet());
        } catch (NoSuchFileException e) {
            System.err.println("Error: no se encontró el archivo de lexicón en '" + ruta + "'. Verifique la ruta y el nombre del archivo.");
        } catch (IOException e) {
            System.err.println("Error leyendo el archivo de lexicón '" + ruta + "': " + e.getMessage());
        }
        return Set.of();
    }

    public static String[] tokenizar(String texto) {
        if (texto == null || texto.isBlank()) {
            return new String[0];
        }
        return texto.toLowerCase()
                .replaceAll("[^a-záéíóúüñ\\s]", "")
                .trim()
                .split("\\s+");
    }

    public static ResultadoAnalisis analizar(String texto, Set<String> lexPos, Set<String> lexNeg) {
        String[] tokens = tokenizar(texto);
        int positivas = 0;
        int negativas = 0;
        List<String> palabrasPos = new ArrayList<>();
        List<String> palabrasNeg = new ArrayList<>();

        for (String token : tokens) {
            if (token.isBlank()) {
                continue;
            }
            if (lexPos.contains(token)) {
                positivas++;
                palabrasPos.add(token);
            } else if (lexNeg.contains(token)) {
                negativas++;
                palabrasNeg.add(token);
            }
        }

        return new ResultadoAnalisis(positivas, negativas, palabrasPos, palabrasNeg);
    }

    public static void main(String[] args) {
        String rutaPos = Path.of("sentiment_analyzer", "palabras_positivas.txt").toString();
        String rutaNeg = Path.of("sentiment_analyzer", "palabras_negativas.txt").toString();

        Set<String> lexPos = cargarLexicon(rutaPos);
        Set<String> lexNeg = cargarLexicon(rutaNeg);

        if (lexPos.isEmpty() || lexNeg.isEmpty()) {
            System.err.println("No se pudo cargar uno o ambos lexicones. El programa no puede continuar.");
            return;
        }

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            System.out.println("Analizador de sentimientos. Escribe una frase y presiona Enter. Escribe 'Exit', 'Kill' o 'salir' para terminar.");
            while (true) {
                System.out.print("Ingrese texto: ");
                if (!scanner.hasNextLine()) {
                    break;
                }

                String texto = scanner.nextLine().trim();
                if (texto.equalsIgnoreCase("salir") || texto.equalsIgnoreCase("Exit") || texto.equalsIgnoreCase("Kill")) {
                    System.out.println("Saliendo del analizador. ¡Hasta luego!");
                    break;
                }
                if (texto.isBlank()) {
                    continue;
                }

                ResultadoAnalisis resultado = analizar(texto, lexPos, lexNeg);
                String color;
                switch (resultado.veredicto()) {
                    case "POSITIVO" -> color = ANSI_GREEN;
                    case "NEGATIVO" -> color = ANSI_RED;
                    default -> color = ANSI_YELLOW;
                }

                System.out.println(color + "Resultado: " + resultado.veredicto() + ANSI_RESET);
                System.out.println("Positivas: " + resultado.positivas() + "  Negativas: " + resultado.negativas());
                System.out.println("Palabras positivas encontradas: " + resultado.palabrasPos());
                System.out.println("Palabras negativas encontradas: " + resultado.palabrasNeg());
                System.out.println();
            }
        }
    }

    public static record ResultadoAnalisis(int positivas, int negativas, List<String> palabrasPos, List<String> palabrasNeg) {
        public String veredicto() {
            if (positivas > negativas) {
                return "POSITIVO";
            } else if (negativas > positivas) {
                return "NEGATIVO";
            } else {
                return "NEUTRO";
            }
        }
    }
}
