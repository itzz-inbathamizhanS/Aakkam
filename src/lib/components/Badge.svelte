<script>
  import { asset } from '$app/paths';
  import { badgeSettings } from '$lib/badge/settings.js';
  const badgeImage = asset('/assets/badge-artwork.png');
  // Captures of the scene's first frame, before physics runs.
  const stillImage = asset('/assets/badge-still.webp');
  const settings = {
    ...badgeSettings,
    material: { ...badgeSettings.material, unlitArtwork: true, wear: .2 },
    lighting: { ...badgeSettings.lighting, reflections: .9 },
    filters: { ...badgeSettings.filters, enabled: false },
    plotter: { ...badgeSettings.plotter, enabled: false }
  };
  let canvas;
  let status = $state('loading');
  let ready = $state(false);
  $effect(() => {
    const cardUrl = badgeImage;
    const sceneSettings = settings;
    let cancelled = false, scene, idle, frame;
    ready = false;
    // Wait for the rest of the page before pulling in three.js, Rapier, and
    // the card texture; the still image stands in until then.
    const start = () => {
      idle = (window.requestIdleCallback ?? (fn => setTimeout(fn, 1)))(() => {
        import('$lib/badge/badge-scene.js')
          .then(({ createBadgeScene }) => cancelled ? null : createBadgeScene(canvas, () => sceneSettings, value => { if (!cancelled) status = value; }, cardUrl))
          .then(value => {
            if (cancelled) return value?.dispose();
            scene = value;
            // The scene schedules its first render as it resolves; swap once
            // that frame is on screen.
            frame = requestAnimationFrame(() => frame = requestAnimationFrame(() => ready = true));
          })
          .catch(error => { if (!cancelled) { status = 'error'; console.error('Badge could not start:', error); } });
      }, { timeout: 1500 });
    };
    if (document.readyState === 'complete') start();
    else window.addEventListener('load', start, { once: true });
    return () => {
      cancelled = true;
      window.removeEventListener('load', start);
      if (idle !== undefined) (window.cancelIdleCallback ?? clearTimeout)(idle);
      cancelAnimationFrame(frame);
      scene?.dispose();
    };
  });
</script>

<div class="badge">
  <img class="still" class:hidden={ready} src={stillImage} alt={ready ? '' : 'Inbathamizhan S, ID badge'} width="704" height="1768" fetchpriority="high" decoding="async" />
  <canvas bind:this={canvas} class:hidden={!ready} data-state={status} aria-label="ID badge on a lanyard: Inbathamizhan S, B.Tech CSE, 3rd year at KARE. Previously at RGreen Technologies and KARE ACM-W. Drag to move it."></canvas>
</div>

<style>
  /* The still sits where the camera frames the badge: its size tracks the
     hero's height (fixed vertical FOV) and it is centred horizontally. */
  .badge { position: absolute; inset: 0; z-index: 2; container-type: size; }
  canvas { width: 100%; height: 100%; display: block; touch-action: pan-y; }
  .still { position: absolute; top: 0; left: calc(50% - 15.6cqh); width: 35.2cqh; height: 88.4cqh; pointer-events: none; user-select: none; }
  .hidden { visibility: hidden; }
</style>
