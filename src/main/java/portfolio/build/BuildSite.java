package portfolio.build;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import portfolio.page.Page;

/**
 * Writes the finished page and copies the pictures and fonts next to it.
 * portfolio.js, compiled into the same folder, is left alone.
 */
public final class BuildSite {
    private static final String BESLEY_CHARACTERS = "U+0, U+D, U+20-7E, U+A0-FF, U+131, U+152-153, U+2C6, U+2DA, "
            + "U+2DC, U+300-301, U+303-304, U+308, U+323, U+2002, U+2009, U+200B, U+2013-2014, U+2018-201A, "
            + "U+201C-201E, U+2022, U+2026, U+2039-203A, U+2044, U+20AC, U+2212, U+2215";

    private BuildSite() {
    }

    public static void main(String[] args) throws IOException {
        Path source = Path.of(args[0]);
        Path site = Path.of(args[1]);
        copy(source, site);
        List<String> kyoto = kyotoFiles(source.resolve("fonts"));
        Files.writeString(site.resolve("index.html"), Page.html(fontLinks(kyoto), fontStyles(kyoto)));
        System.out.println("Wrote " + site.resolve("index.html").toAbsolutePath().normalize());
    }

    private static void copy(Path source, Path target) throws IOException {
        try (Stream<Path> paths = Files.walk(source)) {
            for (Path from : (Iterable<Path>) paths::iterator) {
                Path to = target.resolve(source.relativize(from).toString());
                if (Files.isDirectory(from)) {
                    Files.createDirectories(to);
                } else {
                    Files.copy(from, to, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    /** PP Kyoto is licensed, so its files are not in the repository. Any that were added are used. */
    private static List<String> kyotoFiles(Path fonts) throws IOException {
        try (Stream<Path> files = Files.list(fonts)) {
            return files.map(file -> file.getFileName().toString())
                    .filter(name -> name.matches("PPKyoto-.*\\.woff"))
                    .sorted()
                    .toList();
        }
    }

    /** Asks for the medium weight early, so the big name appears in the right typeface. */
    private static String fontLinks(List<String> kyoto) {
        return Stream.concat(Stream.of("besley-latin-500-normal.woff2"), kyoto.stream().filter(name -> name.contains("Medium.")))
                .map(name -> "<link rel=\"preload\" as=\"font\" type=\"font/%s\" href=\"fonts/%s\" crossorigin>"
                        .formatted(name.substring(name.lastIndexOf('.') + 1), name))
                .collect(Collectors.joining("\n"));
    }

    private static String fontStyles(List<String> kyoto) {
        StringBuilder css = new StringBuilder();
        for (int weight : new int[] {400, 500}) {
            for (String style : new String[] {"normal", "italic"}) {
                css.append(face("Besley", "besley-latin-" + weight + "-" + style + ".woff2", style, weight,
                        " unicode-range: " + BESLEY_CHARACTERS + ";"));
            }
        }
        for (String name : kyoto) {
            css.append(face("Kyoto", name, name.contains("Italic") ? "italic" : "normal",
                    name.contains("Medium") ? 500 : 400, ""));
        }
        if (!kyoto.isEmpty()) {
            // Kyoto is narrower than Besley, so the big name can be larger.
            css.append("html:root { --name-size: 14.4vw; }\n");
        }
        return css.toString();
    }

    private static String face(String family, String file, String style, int weight, String extra) {
        return "@font-face { font-family: %s; src: url('fonts/%s') format('%s'); font-style: %s; font-weight: %d; font-display: swap;%s }\n"
                .formatted(family, file, file.substring(file.lastIndexOf('.') + 1), style, weight, extra);
    }
}
