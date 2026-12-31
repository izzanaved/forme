// Writes the prototype's joint positions, which the native Android drawing is tested against.
// Run after changing figure.js: node media-review/pilots/export-joints.js
const fs = require('fs'), path = require('path');
const { EXERCISES, poseAt } = require('./figure.js');
const names = ['ankle', 'knee', 'hip', 'shoulder', 'elbow', 'wrist', 'hand'];
const rows = ['# exercise joint progress x y'];
for (const [id, ex] of Object.entries(EXERCISES)) for (const p of [0, .25, .5, .75, 1]) {
  const j = ex.draw(p).joints;
  for (const n of names) if (j[n]) rows.push([id, n, p, j[n][0].toFixed(3), j[n][1].toFixed(3)].join(' '));
}
for (const s of [0, 1.1, 2.2, 2.4, 3.5, 4.4, 4.9, 6.1]) rows.push(['timing', 'progress', s, poseAt(s).p.toFixed(5), poseAt(s).phase].join(' '));
fs.writeFileSync(path.join(__dirname, '../../app/src/testDebug/resources/pilot-joints.txt'), rows.join('\n') + '\n');
