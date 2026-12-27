# Aakkam

The portfolio of Inbathamizhan S.

SvelteKit, Three.js and Rapier physics.

The page design, the 3D ID card and the pinboard are Sam Cheng's work
(samfcheng.com), used with his permission. The words, projects and pictures are
Inbathamizhan's.

## Run it on your computer

Install [Node.js](https://nodejs.org) 22.12 or newer.

**Windows:** double-click `start.bat`. Your browser opens the site by itself.

**Any computer:** open a terminal in this folder, then:

```sh
npm install
npm run dev -- --open
```

`npm run build` writes the finished site to `build/`. Those are plain files, so any host can serve them. `npm test` checks the card's physics and the pinboard.

## Where things are

| To change | Open |
| --- | --- |
| The four large projects | `src/lib/projects.js` |
| The pinboard cards | `src/lib/explorations/explorations.js` |
| Intro text and the big name | `src/routes/+page.svelte` |
| About panel | `src/lib/components/About.svelte` |
| Footer and links | `src/lib/components/Footer.svelte` |
| Card weight, light and strap colour | `src/lib/badge/settings.js` |
| Pictures | `static/work/` and `static/explorations/` |

A pinboard card can play a clip: put the video in `static/explorations/` and add `src` and `full` to that card.

## The print on the ID card

The 3D card shows `static/assets/badge-artwork.png` (1800 x 2640). Its source is `scripts/badge-artwork.html`: change the words there, open it in a browser and save a picture of it. `badge-still.webp` (shown while the 3D card loads) and `badge-lanyard.webp` (shown on phones) are pictures of the finished card, so they need to be made again when the print changes.

## Fonts

The site uses [Besley](https://github.com/indestructible-type/Besley), a free font, as it comes from this repository. It was designed for PP Kyoto, which is licensed and therefore not included.

To use Kyoto, get your own copy from [Pangram Pangram](https://pangrampangram.com/products/kyoto) and put these files in `src/lib/fonts/`. The site picks them up by itself, and Git ignores them:

- `PPKyoto-Regular.woff`
- `PPKyoto-RegularItalic.woff`
- `PPKyoto-Medium.woff`
- `PPKyoto-MediumItalic.woff`
