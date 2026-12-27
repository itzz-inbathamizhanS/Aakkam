package portfolio;

import portfolio.card.CardView;
import portfolio.page.About;
import portfolio.page.Hero;
import portfolio.page.Pinboard;
import portfolio.page.Work;

/** Brings the page to life. This class runs in the browser. */
public final class Portfolio {
    private Portfolio() {
    }

    public static void main(String[] args) {
        Hero.start();
        Work.start();
        About.start();
        Pinboard.start();
        CardView.start();
    }
}
