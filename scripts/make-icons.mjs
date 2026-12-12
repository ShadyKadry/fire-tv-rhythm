// Generates the launcher icon (96x96) and the TV banner (320x180) without dependencies.
// Same crescent-and-sun as Shift Rhythm, on its background colour.
import { writeFileSync } from 'node:fs';
import { deflateSync } from 'node:zlib';
import { resolve } from 'node:path';

const crcTable = Array.from({ length: 256 }, (_, n) => {
  let c = n;
  for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
  return c >>> 0;
});
const crc32 = (buf) => {
  let c = 0xffffffff;
  for (const b of buf) c = crcTable[(c ^ b) & 0xff] ^ (c >>> 8);
  return (c ^ 0xffffffff) >>> 0;
};
const chunk = (type, data) => {
  const len = Buffer.alloc(4); len.writeUInt32BE(data.length);
  const body = Buffer.concat([Buffer.from(type), data]);
  const crc = Buffer.alloc(4); crc.writeUInt32BE(crc32(body));
  return Buffer.concat([len, body, crc]);
};

const hex = (h) => [1, 3, 5].map((i) => parseInt(h.slice(i, i + 2), 16));
const BG = hex('#11131f'), MOON = hex('#a78bfa'), SUN = hex('#f2b84b');

/** w x h image with the crescent of diameter-ish `d` centred at (cx, cy). */
function png(w, h, cx, cy, d) {
  const s = d / 512;
  const raw = Buffer.alloc((w * 3 + 1) * h);
  for (let y = 0; y < h; y++) {
    raw[y * (w * 3 + 1)] = 0; // filter: none
    for (let x = 0; x < w; x++) {
      const px = (x + 0.5 - cx) / s + 256, py = (y + 0.5 - cy) / s + 256;
      const inMoon = (px - 256) ** 2 + (py - 256) ** 2 < 150 ** 2 && (px - 318) ** 2 + (py - 200) ** 2 > 132 ** 2;
      const inSun = (px - 352) ** 2 + (py - 150) ** 2 < 22 ** 2;
      const [r, g, b] = inSun ? SUN : inMoon ? MOON : BG;
      const o = y * (w * 3 + 1) + 1 + x * 3;
      raw[o] = r; raw[o + 1] = g; raw[o + 2] = b;
    }
  }
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4);
  ihdr[8] = 8; ihdr[9] = 2; // 8-bit RGB
  return Buffer.concat([
    Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]),
    chunk('IHDR', ihdr), chunk('IDAT', deflateSync(raw)), chunk('IEND', Buffer.alloc(0)),
  ]);
}

const res = (p) => resolve(import.meta.dirname, '../app/src/main/res', p);
writeFileSync(res('mipmap-xhdpi/ic_launcher.png'), png(96, 96, 48, 48, 96));
writeFileSync(res('drawable-xhdpi/banner.png'), png(320, 180, 160, 90, 200));
console.log('ic_launcher.png, banner.png');
