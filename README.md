# Aakkam

The portfolio of Inbathamizhan S, written in Java.

The page, its styles, the 3D ID card, the physics of the swing and the pinboard are all Java. There is no JavaScript to edit and no JavaScript library: [TeaVM](https://teavm.org) compiles the Java for the browser, and the 3D card is drawn straight on WebGL.

The page design, the 3D ID card and the pinboard are Sam Cheng's work (samfcheng.com), used with his permission. The words, projects and pictures are Inbathamizhan's.

## Run it on your computer

Install a [JDK](https://adoptium.net), version 17 or newer. Nothing else is needed.

Open a terminal in this folder (on Windows: right-click the folder, "Open in Terminal"), then:

```sh
java Build.java
```

Your browser opens the site by itself. The first time needs the internet and takes a little longer, because `Build.java` downloads its tools into `lib/`. After a change, stop it with Ctrl+C and run it again.

| Command | What it does |
| --- | --- |
| `java Build.java` | Builds the site and opens it in the browser |
| `java Build.java site` | Runs the tests and writes the finished site to `target/site/` |
| `java Build.java test` | Runs the tests |
| `java Build.java print` | Writes the design of the ID card (see below) |

The finished site is plain files, so any host can serve them.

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

## What the build writes

All the source is Java. Styles, page structure and the graphics card's programs are Java calls too, made with the small packages `css`, `html` and `glsl` in `src/main/java/portfolio/`. The build is Java as well: `Build.java`.

Browsers only read HTML, CSS, JavaScript and, for graphics, GLSL. So the build writes `target/site/index.html` and `portfolio.js` from the Java. Never edit those two; the next build replaces them.

## The print on the ID card

The 3D card shows `static/assets/badge-artwork.png` (1800 x 2640). Its source is `build/CardPrint.java`: change the words there, run `java Build.java print`, open the `target/card-print.html` it writes and save a picture of it. `badge-still.webp` (shown while the 3D card loads) and `badge-lanyard.webp` (shown on phones) are pictures of the finished card, so they need to be made again when the print changes.

## Fonts

The site uses [Besley](https://github.com/indestructible-type/Besley), a free font, as it comes from this repository. It was designed for PP Kyoto, which is licensed and therefore not included.

The Tamil letters are [Noto Serif Tamil](https://github.com/notofonts/tamil), also free. The file holds only the letters of the name இன்பத்தமிழன்.

To use Kyoto, get your own copy from [Pangram Pangram](https://pangrampangram.com/products/kyoto) and put these files in `static/fonts/`. The site picks them up by itself, and Git ignores them:

- `PPKyoto-Regular.woff`
- `PPKyoto-RegularItalic.woff` (only for the print on the ID card)
- `PPKyoto-Medium.woff`
