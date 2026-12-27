import adapter from '@sveltejs/adapter-static';
import { sveltekit } from '@sveltejs/kit/vite';
import { defineConfig } from 'vite';

export default defineConfig({
	plugins: [
		sveltekit({
			compilerOptions: { runes: true },
			appDir: 'app',
			// Builds plain files into build/, so any host can serve the site.
			adapter: adapter()
		})
	],
	// three.js and the physics engine are large, and load after the page.
	build: { chunkSizeWarningLimit: 3000 }
});
