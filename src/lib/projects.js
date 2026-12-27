// `images` holds three pictures, or plain facts for work without screenshots.
export const projects = [
  {
    name: 'Aran', slug: 'aran', link: 'https://github.com/itzz-inbathamizhanS/Aran', date: 'Team lead',
    description: 'A data-flow firewall for Indian banks. It cut false OTP alarms from 67,481 to 6 on 32,000 real log lines, compared with plain pattern matching.',
    images: ['/work/aran-1.webp', '/work/aran-2.webp', '/work/aran-3.webp']
  },
  {
    name: 'Q-Lure', slug: 'q-lure', link: 'https://github.com/itzz-inbathamizhanS/QLure', date: 'Team project',
    description: 'Decoy services that explain every verdict. Seven fake services show, rule by rule, why each visit was flagged.',
    images: [
      { big: '7', small: 'fake services, waiting for visitors', color: '#1400ff' },
      { big: 'Why?', small: 'every verdict names the rule behind it', color: '#080808' },
      { big: '0 of 9', small: 'held-out attacks caught in our own test. Still work to do.', color: '#c94f0e' }
    ]
  },
  {
    name: 'Unbox', slug: 'unbox', link: 'https://github.com/itzz-inbathamizhanS/unbox', date: 'Built alone',
    description: 'Unpacks an archive while it downloads, so the archive itself never has to be saved.',
    images: ['/work/unbox-1.webp', '/work/unbox-2.webp', '/work/unbox-3.webp']
  },
  {
    name: 'Q-CAPS', slug: 'q-caps', link: 'https://q-caps.vercel.app', date: 'Team of four',
    description: 'Learn, test and scan post-quantum cryptography. 36 modules and 599 quiz items, marked on the server.',
    images: ['/work/qcaps-1.webp', '/work/qcaps-2.webp', '/work/qcaps-3.webp']
  }
];
