<script>
	import '../app.css';
	let { children } = $props();

	// PP Kyoto is licensed, so its files stay out of the repository. Any that are
	// in src/lib/fonts are picked up here; without them the page uses Besley, which
	// is wider, so the big name has its own size for each font.
	const files = import.meta.glob('../lib/fonts/PPKyoto-*.woff', { eager: true, query: '?url', import: 'default' });
	const faces = Object.entries(files).map(([path, url]) =>
		`@font-face{font-family:Kyoto;src:url('${url}') format('woff');font-style:${path.includes('Italic') ? 'italic' : 'normal'};font-weight:${path.includes('Medium') ? 500 : 400};font-display:swap}`
	).join('');
</script>

<svelte:head>
	<link rel="icon" href="data:," />
	{#if faces}{@html `<style>${faces}html:root{--name-size:14.4vw}</style>`}{/if}
</svelte:head>

{@render children()}
