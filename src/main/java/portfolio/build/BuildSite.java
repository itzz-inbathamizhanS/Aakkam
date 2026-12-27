package portfolio.build;

import static portfolio.css.PageKeyword.*;
import static portfolio.css.Properties.*;
import static portfolio.css.Rule.*;
import static portfolio.css.Selector.*;
import static portfolio.css.Values.*;
import static portfolio.html.Attributes.*;
import static portfolio.html.Html.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import portfolio.css.Declaration;
import portfolio.css.PageKeyword;
import portfolio.css.Rule;
import portfolio.html.Node;
import portfolio.page.Page;
import portfolio.page.Theme;

/**
 * Writes the finished page and copies the pictures and fonts next to it.
 * portfolio.js, compiled into the same folder, is left alone.
 */
public final class BuildSite {
    private BuildSite() {
    }

    public static void main(String[] args) throws IOException {
        Path source = Path.of(args[0]);
        Path site = Path.of(args[1]);
        copy(source, site);
        List<String> kyoto = kyotoFiles(source.resolve("fonts"));
        Files.writeString(site.resolve("index.html"), Page.document(fontLinks(kyoto), fontStyles(kyoto)));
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
    private static Node fontLinks(List<String> kyoto) {
        return group(Stream.concat(Stream.of("besley-latin-500-normal.woff2"),
                        kyoto.stream().filter(name -> name.contains("Medium.")))
                .map(name -> link(rel("preload"), as("font"),
                        type("font/" + name.substring(name.lastIndexOf('.') + 1)),
                        href("fonts/" + name), crossOrigin())));
    }

    private static List<Rule> fontStyles(List<String> kyoto) {
        List<Rule> rules = new ArrayList<>();
        for (int weight : new int[] {400, 500}) {
            for (PageKeyword style : new PageKeyword[] {NORMAL, ITALIC}) {
                rules.add(face("Besley", "besley-latin-" + weight + "-" + style + ".woff2", style, weight,
                        besleyCharacters()));
            }
        }
        for (String name : kyoto) {
            rules.add(face("Kyoto", name, name.contains("Italic") ? ITALIC : NORMAL,
                    name.contains("Medium") ? 500 : 400));
        }
        if (!kyoto.isEmpty()) {
            // Kyoto is narrower than Besley, so the big name can be larger.
            rules.add(rule(tag("html").and(root()), Theme.NAME_SIZE.is(vw(14.4))));
        }
        return rules;
    }

    /** The characters that the Besley files hold. */
    private static Declaration besleyCharacters() {
        return unicodeRange(
                character(0x0), character(0xD), range(0x20, 0x7E), range(0xA0, 0xFF), character(0x131),
                range(0x152, 0x153), character(0x2C6), character(0x2DA), character(0x2DC), range(0x300, 0x301),
                range(0x303, 0x304), character(0x308), character(0x323), character(0x2002), character(0x2009),
                character(0x200B), range(0x2013, 0x2014), range(0x2018, 0x201A), range(0x201C, 0x201E),
                character(0x2022), character(0x2026), range(0x2039, 0x203A), character(0x2044), character(0x20AC),
                character(0x2212), character(0x2215));
    }

    private static Rule face(String family, String file, PageKeyword style, int weight, Declaration... more) {
        Stream<Declaration> all = Stream.concat(Stream.of(
                fontFamily(named(family)),
                src(url("fonts/" + file), format(file.substring(file.lastIndexOf('.') + 1))),
                fontStyle(style),
                fontWeight(weight),
                fontDisplay(SWAP)), Stream.of(more));
        return fontFace(all.toArray(Declaration[]::new));
    }
}
