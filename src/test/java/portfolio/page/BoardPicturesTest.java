package portfolio.page;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import portfolio.content.Category;
import portfolio.content.Exploration;
import portfolio.content.Explorations;

/** A missing picture doesn't fail the build, but it does break the published board. */
class BoardPicturesTest {
    private static final Path ROOT = Path.of("static");

    @Test
    void everyCardHasItsPicturesAndNoneAreLeftOver() throws IOException {
        Set<String> used = new TreeSet<>();
        for (Category category : Category.values()) {
            used.add(category.pinPicture());
        }
        for (Exploration item : Explorations.ALL) {
            assertTrue(item.width() > 0 && item.height() > 0, item.title());
            Stream.of(item.poster(), item.boardVideo(), item.fullVideo())
                    .filter(file -> file != null)
                    .forEach(used::add);
        }
        for (String file : used) {
            assertTrue(file.startsWith("explorations/"), file);
            assertTrue(Files.size(ROOT.resolve(file)) > 0, file);
        }
        assertEquals(used, shipped());
    }

    private static Set<String> shipped() throws IOException {
        try (Stream<Path> files = Files.walk(ROOT.resolve("explorations"))) {
            return files.filter(file -> Files.isRegularFile(file) && !file.getFileName().toString().startsWith("."))
                    .map(file -> ROOT.relativize(file).toString().replace('\\', '/'))
                    .collect(Collectors.toCollection(TreeSet::new));
        }
    }
}
