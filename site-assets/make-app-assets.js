// Renders the source images @capacitor/assets needs (assets/*.png) from the calendar mark.
// Run: node site-assets/make-app-assets.js && npm run assets
const sharp = require("sharp");
const glyph = (s, o = 1) => `<g transform="translate(${32 - 32 * s} ${32 - 32 * s}) scale(${s})" opacity="${o}">
  <rect x="12" y="17" width="40" height="34" rx="5" fill="none" stroke="#fff" stroke-width="4"/>
  <path d="M12 27h40M22 11v10M42 11v10" stroke="#fff" stroke-width="4" stroke-linecap="round"/>
  <circle cx="24" cy="38" r="3.4" fill="#fff"/><circle cx="34" cy="38" r="3.4" fill="#fff" opacity=".55"/>
  <circle cx="44" cy="38" r="3.4" fill="#fff" opacity=".55"/></g>`;
const svg = (body, bg) => Buffer.from(`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64">${bg ? `<rect width="64" height="64" fill="${bg}"/>` : ""}${body}</svg>`);
const RED = "#e04a2f";
const tile = `<rect x="20" y="20" width="24" height="24" rx="5.5" fill="${RED}"/>${glyph(0.375)}`; // small rounded mark for splashes
const jobs = [
  ["assets/icon-only.png", svg(glyph(0.92), RED), 1024],          // iOS + legacy Android: full bleed, no transparency
  ["assets/icon-foreground.png", svg(glyph(0.62)), 1024],         // Android adaptive: glyph inside the 66% safe zone
  ["assets/icon-background.png", svg("", RED), 1024],
  ["assets/splash.png", svg(tile, "#f5f5f2"), 2732],
  ["assets/splash-dark.png", svg(tile, "#111111"), 2732],
];
(async () => {
  for (const [out, buf, px] of jobs) {
    await sharp(buf, { density: Math.ceil((px / 64) * 72) }).resize(px, px).png().toFile(out);
    console.log("wrote", out, px);
  }
})();
