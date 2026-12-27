package portfolio.content;

import java.util.List;
import portfolio.content.Exploration.Spot;

/** Everything on the pinboard. */
public final class Explorations {
    private static final String GITHUB = "https://github.com/itzz-inbathamizhanS/";

    public static final List<Exploration> ALL = List.of(
            new Exploration("The Amazing Web", "A 3D map of the Spider-Verse", GITHUB + "the-amazing-web",
                    new Spot(37, 10, 0), Category.PLAY, "explorations/spider.webp", 900, 621),
            new Exploration("Kavach", "A threat console. Its blocking is simulated.", GITHUB + "kavach",
                    new Spot(77, 0, 3), Category.SAFE, "explorations/kavach.webp", 900, 620),
            new Exploration("Backstop", "Handovers where every claim has a source", GITHUB + "BackStop",
                    new Spot(-4, 205, -4), Category.SAFE, "explorations/backstop.webp", 900, 621),
            new Exploration("DHṚTI", "Repair for faulty quantum circuits", GITHUB + "dhriti",
                    new Spot(17, 285, 1), Category.LAB, "explorations/dhriti.webp", 900, 690),
            new Exploration("Mugamoodi", "A party game for one Wi-Fi network", GITHUB + "Mugamoodi",
                    new Spot(59, 150, -2), Category.PLAY, "explorations/mugamoodi.webp", 512, 512),
            new Exploration("IterEV", "EV routing that weighs battery risk", GITHUB + "IterEV",
                    new Spot(70, 290, 2), Category.LAB, "explorations/iterev.webp", 900, 441));

    private Explorations() {
    }
}
