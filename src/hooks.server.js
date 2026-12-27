// Ask for the fonts early, so the big name appears in the right one.
export const handle = ({ event, resolve }) =>
	resolve(event, { preload: ({ type, path }) => type === 'font' ? /Medium\.|besley-latin-500-normal/.test(path) : type !== 'asset' });
