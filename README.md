# Aakkam

The portfolio of Inbathamizhan S, written in Java.

The page, its styles, the 3D ID card, the physics of the swing and the pinboard are all Java. There is no JavaScript to edit and no JavaScript library: [TeaVM](https://teavm.org) compiles the Java for the browser, and the 3D card is drawn straight on WebGL.

The page design, the 3D ID card and the pinboard are Sam Cheng's work (samfcheng.com), used with his permission. The words, projects and pictures are Inbathamizhan's.

## Run it on your computer

Install a [JDK](https://adoptium.net), version 17 or newer, and [Maven](https://maven.apache.org/download.cgi).

**Windows:** double-click `start.bat`. Your browser opens the site by itself.

**Any computer:** open a terminal in this folder, then:

```sh
mvn process-classes exec:java@serve
```

After a change, stop it with Ctrl+C and run it again.

`mvn package` runs the tests and writes the finished site to `target/site/`. Those are plain files, so any host can serve them. After removing a picture or a font, use `mvn clean package`.

## Where things are

Everything is in `src/main/java/portfolio/`.

| To change | Open |
| --- | --- |
| The four large projects | `content/Projects.java` |
| The pinboard cards | `content/Explorations.java` |
| Experience and certifications | `content/Profile.java` |
| Intro text and the big name | `page/Hero.java` |
| About panel | `page/About.java` |
| Footer and links | `page/Footer.java` |
| Card and strap colours | `card/Renderer.java` |
| How the card swings | `card/Suspension.java` |
| Pictures | `static/work/` and `static/explorations/` |

Each part of the page is one Java class that holds its words, its styles and its behaviour.

A pinboard card can play a clip: put the video in `static/explorations/` and add `.withVideos("explorations/small.mp4", "explorations/large.mp4")` to its card.

## What isn't Java

Browsers only read HTML, CSS, JavaScript and, for graphics, GLSL. So:

- `target/site/index.html` and `portfolio.js` are made by the build. Never edit them.
- Styles (CSS), page structure (HTML) and the graphics card's programs (GLSL) are text inside the Java classes.
- `start.bat` and `pom.xml` start and describe the build.

## The print on the ID card

The 3D card shows `static/assets/badge-artwork.png` (1800 x 2640). Its source is `build/CardPrint.java`: change the words there, run `mvn compile exec:java@print`, open the `card-print.html` it writes and save a picture of it. `badge-still.webp` (shown while the 3D card loads) and `badge-lanyard.webp` (shown on phones) are pictures of the finished card, so they need to be made again when the print changes.

## Fonts

The site uses [Besley](https://github.com/indestructible-type/Besley), a free font, as it comes from this repository. It was designed for PP Kyoto, which is licensed and therefore not included.

To use Kyoto, get your own copy from [Pangram Pangram](https://pangrampangram.com/products/kyoto) and put these files in `static/fonts/`. The site picks them up by itself, and Git ignores them:

- `PPKyoto-Regular.woff`
- `PPKyoto-RegularItalic.woff`
- `PPKyoto-Medium.woff`
- `PPKyoto-MediumItalic.woff`

Other people's work is listed in [THIRD-PARTY.md](THIRD-PARTY.md).
