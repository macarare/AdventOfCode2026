package library;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GetPuzzle {

    private static final int YEAR = 2026;
    private static final int DAY = 8;

    public static void main(String[] args) throws IOException, InterruptedException {
        int day = DAY;
        if (day < 1 || day > 25) {
            throw new IllegalArgumentException("DAY must be between 1 and 25.");
        }
        Path directory = Path.of("day" + day);

        Files.createDirectories(directory);
        createFileIfMissing(directory.resolve("Day" + day + ".java"), partSource(day, false));
        createFileIfMissing(directory.resolve("Day" + day + "_2.java"), partSource(day, true));
        createFileIfMissing(directory.resolve("input_test.txt"), "");

        System.out.println("Puzzle " + day + " starter classes are ready in " + directory + "/");
        downloadTestInputIfMissing(day, directory);
        downloadInputIfMissing(day, directory);
    }

    private static void downloadTestInputIfMissing(int day, Path directory)
            throws IOException, InterruptedException {
        Path input = directory.resolve("input_test.txt");
        if (Files.exists(input) && Files.size(input) > 0) {
            System.out.println("Keeping existing " + input);
            return;
        }

        URI uri = URI.create("https://adventofcode.com/" + YEAR + "/day/" + day);
        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("User-Agent", "AdventOfCode2026-GetPuzzle (personal input downloader)")
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new IOException("Example download failed (HTTP " + response.statusCode()
                    + "). Check whether the puzzle is unlocked.");
        }
        String example = extractExample(response.body());
        if (example == null) {
            System.out.println("No example input block found. Paste the example into " + input);
            return;
        }

        if (Files.exists(input)) {
            if (Files.size(input) > 0) {
                System.out.println("Keeping existing " + input);
                return;
            }
            Files.writeString(input, example, StandardCharsets.UTF_8,
                    StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        } else {
            createFileIfMissing(input, example);
        }
        System.out.println("Example input is ready in " + input);
    }

    private static String extractExample(String page) {
        Matcher article = Pattern.compile(
                "<article\\b[^>]*class=[\"']day-desc[\"'][^>]*>(.*?)</article>", Pattern.DOTALL)
                .matcher(page);
        if (!article.find()) {
            return null;
        }
        Matcher block = Pattern.compile("<pre>\\s*<code>(.*?)</code>\\s*</pre>", Pattern.DOTALL)
                .matcher(article.group(1));
        if (!block.find()) {
            return null;
        }
        String example = decodeHtml(block.group(1).replaceAll("<[^>]*>", ""));
        return example.isBlank() ? null : example;
    }

    private static String decodeHtml(String value) {
        Matcher entity = Pattern.compile("&(amp|lt|gt|quot|apos|nbsp|#[0-9]+|#[xX][0-9a-fA-F]+);")
                .matcher(value);
        StringBuilder decoded = new StringBuilder();
        while (entity.find()) {
            String name = entity.group(1);
            String replacement = switch (name) {
                case "amp" -> "&";
                case "lt" -> "<";
                case "gt" -> ">";
                case "quot" -> "\"";
                case "apos" -> "'";
                case "nbsp" -> "\u00a0";
                default -> {
                    boolean hexadecimal = name.startsWith("#x") || name.startsWith("#X");
                    try {
                        int codePoint = Integer.parseInt(name.substring(hexadecimal ? 2 : 1),
                                hexadecimal ? 16 : 10);
                        yield new String(Character.toChars(codePoint));
                    } catch (IllegalArgumentException ignored) {
                        yield entity.group();
                    }
                }
            };
            entity.appendReplacement(decoded, Matcher.quoteReplacement(replacement));
        }
        entity.appendTail(decoded);
        return decoded.toString();
    }

    private static void downloadInputIfMissing(int day, Path directory)
            throws IOException, InterruptedException {
        Path input = directory.resolve("input.txt");
        if (Files.exists(input)) {
            System.out.println("Keeping existing " + input);
            return;
        }

        String session = readSessionToken();
        if (session == null) {
            System.out.println("Set AOC_SESSION_TOKEN in library/.env to download " + input);
            return;
        }

        URI uri = URI.create("https://adventofcode.com/" + YEAR + "/day/" + day + "/input");
        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("Cookie", "session=" + session.trim())
                .header("User-Agent", "AdventOfCode2026-GetPuzzle (personal input downloader)")
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
        String contents = fetchInput(client, request);
        createFileIfMissing(input, contents);
        System.out.println("Input is ready in " + input);
    }

    private static String readSessionToken() throws IOException {
        for (String key : new String[] { "AOC_SESSION_TOKEN", "AOC_SESSION" }) {
            String value = System.getenv(key);
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }

        Path envFile = Path.of("library", ".env");
        if (!Files.isRegularFile(envFile)) {
            return null;
        }
        for (String line : Files.readAllLines(envFile, StandardCharsets.UTF_8)) {
            String entry = line.strip();
            if (entry.startsWith("export ")) {
                entry = entry.substring(7).strip();
            }
            String[] assignment = entry.split("=", 2);
            if (assignment.length != 2) {
                continue;
            }
            String key = assignment[0].strip();
            if (!key.equals("AOC_SESSION_TOKEN") && !key.equals("AOC_SESSION")) {
                continue;
            }
            String value = assignment[1].strip();
            if (value.startsWith("\"") || value.startsWith("'")) {
                if (value.length() < 2) {
                    throw new IOException("Unclosed session cookie quote in library/.env.");
                }
                int closingQuote = value.indexOf(value.charAt(0), 1);
                if (closingQuote < 0) {
                    throw new IOException("Unclosed session cookie quote in library/.env.");
                }
                value = value.substring(1, closingQuote).strip();
            } else {
                value = value.split("\\s+#", 2)[0].strip();
            }
            if (!value.isBlank() && !value.startsWith("#")) {
                return value;
            }
        }
        return null;
    }

    private static String fetchInput(HttpClient client, HttpRequest request)
            throws IOException, InterruptedException {
        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new IOException("Input download failed (HTTP " + response.statusCode()
                    + "). Check AOC_SESSION_TOKEN in library/.env and whether the puzzle is unlocked.");
        }
        String contentType = response.headers().firstValue("Content-Type").orElse("");
        if (!contentType.startsWith("text/plain") || response.body().isBlank()) {
            throw new IOException("Input download returned an unexpected or empty response; no input was saved.");
        }
        return response.body();
    }

    private static void createFileIfMissing(Path path, String contents) throws IOException {
        try {
            Files.writeString(path, contents, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (FileAlreadyExistsException ignored) {
            // Keep existing puzzle work and input files untouched.
        }
    }

    private static String partSource(int day, boolean secondPart) {
        String className = "Day" + day + (secondPart ? "_2" : "");
        return "package day" + day + ";\n\n"
                + "import java.time.Duration;\n"
                + "import java.time.Instant;\n"
                + "import java.util.ArrayList;\n\n"
                + "import library.FileOpener;\n\n"
                + "public class " + className + " {\n\n"
                + "    private static void run() {\n"
                + "        ArrayList<String> input = FileOpener.streamOpener(" + day + ", true);\n\n"
                + "        for (String line : input) {\n"
                + "            System.out.println(line);\n"
                + "        }\n"
                + "\n"
                + "        System.out.println(input);\n"
                + "    }\n\n"
                + "    public static void main(String[] args) {\n"
                + "        Instant start = Instant.now();\n"
                + "        run();\n"
                + "        Instant end = Instant.now();\n"
                + "        System.out.println(\"Runtime: \" + Duration.between(start, end).toMillis() + \" ms.\");\n"
                + "    }\n"
                + "}\n";
    }
}
