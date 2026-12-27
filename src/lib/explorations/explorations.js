// `pin` is the pin colour every card in the category is put up with.
export const categories = [
  { id: 'safe', label: 'security and trust', pin: 'blue' },
  { id: 'lab', label: 'research', pin: 'orange' },
  { id: 'play', label: 'play', pin: 'pink' }
];

// Optional `spot` positions compose the current collection; new items auto-pack.
// Each card shows its `poster`. For a moving card, also give `src`, a small
// looping video for the board, and `full`, a larger one for the lightbox.
export const explorations = [
  { title: 'The Amazing Web', note: 'A 3D map of the Spider-Verse', link: 'https://github.com/itzz-inbathamizhanS/the-amazing-web', spot: { x: 37, y: 10, r: 0 }, category: 'play', poster: '/explorations/spider.webp', width: 900, height: 621 },
  { title: 'Kavach', note: 'A threat console. Its blocking is simulated.', link: 'https://github.com/itzz-inbathamizhanS/kavach', spot: { x: 77, y: 0, r: 3 }, category: 'safe', poster: '/explorations/kavach.webp', width: 900, height: 620 },
  { title: 'Backstop', note: 'Handovers where every claim has a source', link: 'https://github.com/itzz-inbathamizhanS/BackStop', spot: { x: -4, y: 205, r: -4 }, category: 'safe', poster: '/explorations/backstop.webp', width: 900, height: 621 },
  { title: 'DHṚTI', note: 'Repair for faulty quantum circuits', link: 'https://github.com/itzz-inbathamizhanS/dhriti', spot: { x: 17, y: 285, r: 1 }, category: 'lab', poster: '/explorations/dhriti.webp', width: 900, height: 690 },
  { title: 'Mugamoodi', note: 'A party game for one Wi-Fi network', link: 'https://github.com/itzz-inbathamizhanS/Mugamoodi', spot: { x: 59, y: 150, r: -2 }, category: 'play', poster: '/explorations/mugamoodi.webp', width: 512, height: 512 },
  { title: 'IterEV', note: 'EV routing that weighs battery risk', link: 'https://github.com/itzz-inbathamizhanS/IterEV', spot: { x: 70, y: 290, r: 2 }, category: 'lab', poster: '/explorations/iterev.webp', width: 900, height: 441 },
];
