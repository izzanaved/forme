// Anatomy checks for the pilots. Run: node check.js
const { EXERCISES, LEN, poseAt, sub, len, deg } = require('./figure.js');
const inner = (a, b, c) => { const u = sub(a, b), v = sub(c, b); return deg(Math.acos(Math.max(-1, Math.min(1, (u[0] * v[0] + u[1] * v[1]) / (len(u) * len(v)))))); };
const tilt = (a, b) => { const d = sub(b, a); return deg(Math.atan2(d[0], -d[1])); }; // 0 = hanging straight down
let failed = 0;
const expect = (label, ok, value) => { if (!ok) failed++; console.log((ok ? 'pass ' : 'FAIL ') + label + ': ' + value); };
const range = (xs) => Math.min(...xs).toFixed(1) + ' to ' + Math.max(...xs).toFixed(1);
for (const [id, ex] of Object.entries(EXERCISES)) {
  console.log('\n' + ex.name);
  const J = Array.from({ length: 300 }, (_, i) => ex.draw(poseAt(i / 60).p).joints);
  const wrap = [poseAt(4.999).p, poseAt(0).p];
  expect('loop joins without a jump', Math.abs(wrap[0] - wrap[1]) < .001, 'five seconds');
  const drift = Math.max(...J.map((j) => Math.max(Math.abs(len(sub(j.hip, j.knee)) - LEN.thigh), Math.abs(len(sub(j.knee, j.ankle)) - LEN.shank), Math.abs(len(sub(j.shoulder, j.hip)) - LEN.torso), Math.abs(len(sub(j.shoulder, j.elbow)) - LEN.upperArm))));
  expect('bone lengths never change', drift < .1, drift.toFixed(3) + ' units');
  const knee = J.map((j) => 180 - inner(j.hip, j.knee, j.ankle)), hip = J.map((j) => inner(j.shoulder, j.hip, j.knee));
  const ankle = J.map((j) => 90 - inner(j.knee, j.ankle, [j.ankle[0] + -j.sole[1], j.ankle[1] + j.sole[0]]));
  if (id === 'romanian-deadlift') {
    expect('knee stays softly bent, 5 to 30 degrees', Math.min(...knee) >= 5 && Math.max(...knee) <= 30, range(knee));
    expect('torso never passes horizontal', Math.max(...J.map((j) => j.lean)) <= 80, range(J.map((j) => j.lean)) + ' degrees from upright');
    const neck = J.map((j) => { const s = sub(j.shoulder, j.hip); return Math.abs(deg(Math.atan2(s[1], s[0])) - j.headDir); });
    expect('head stays in line with the spine, within 5 degrees', Math.max(...neck) <= 5, range(neck));
    const h = J.map((j) => (j.hand[1] - j.ankle[1]) / LEN.shank);
    expect('lowest dumbbell is between mid-shin and knee', Math.min(...h) > .4 && Math.min(...h) < 1, (Math.min(...h) * 100).toFixed(0) + '% of shin height');
    const bend = J.map((j) => 180 - inner(j.shoulder, j.elbow, j.wrist));
    expect('elbow is soft, 3 to 15 degrees', Math.min(...bend) >= 3 && Math.max(...bend) <= 15, range(bend));
    const wrist = J.map((j) => 180 - inner(j.elbow, j.wrist, j.hand));
    expect('wrist is straight, within 5 degrees', Math.max(...wrist) <= 5, range(wrist));
    const hang = J.map((j) => tilt(j.shoulder, j.hand));
    expect('arm hangs within 20 degrees of vertical', hang.every((a) => Math.abs(a) <= 20), range(hang));
    const bell = J.map((j) => j.bell);
    const off = J.map((j, i) => { const [a, b] = bell[i].heads, d = sub(b, a), v = sub(j.hand, a); return Math.abs(d[0] * v[1] - d[1] * v[0]) / (len(d) || 1e-9); });
    expect('hand is centred on the handle', Math.max(...off) < .1, range(off));
    const open = J.map((j, i) => len(sub(bell[i].heads[0], j.hand)) - bell[i].headHalf - bell[i].fistHalf);
    expect('handle shows on both sides of the hand', Math.min(...open) >= 1, range(open) + ' units');
    const near = J.map((j) => j.legGap);
    expect('hands stay close to the legs without touching, 1 to 9 units', Math.min(...near) >= 1 && Math.max(...near) <= 9, range(near));
    const step = J.map((j, i) => Math.abs(j.hand[0] - J[(i + 1) % 300].hand[0]));
    expect('dumbbell path is smooth', Math.max(...step) < 2, Math.max(...step).toFixed(2) + ' units per frame');
    const heel = J.map((j) => (j.hip[0] + j.shoulder[0]) / 2); expect('trunk stays balanced over the feet', Math.min(...heel) > -10 && Math.max(...heel) < 34, range(heel));
  } else {
    expect('knee never locks (5 degrees or more)', Math.min(...knee) >= 5, range(knee));
    expect('knee reaches about 90 degrees', Math.max(...knee) >= 80 && Math.max(...knee) <= 95, Math.max(...knee).toFixed(1));
    expect('thigh stays off the ribs (40 degrees or more at hip)', Math.min(...hip) >= 40, range(hip));
    const sole = J.map((j) => { const s = sub(j.ankle, j.knee); return deg(Math.atan2(j.sole[1], j.sole[0]) - Math.atan2(s[1], s[0])); });
    expect('ankle within a flat-footed range (20 up, 30 down)', Math.max(...sole) <= 20 && Math.min(...sole) >= -30, range(sole));
    const gap = J.map((j) => { const f = j.foot; const d = (q) => Math.abs((q[0] - f.plate[0]) * f.normal[0] + (q[1] - f.plate[1]) * f.normal[1]); return Math.max(d(f.heel), d(f.ball)); });
    expect('heel and ball of the foot both touch the plate', Math.max(...gap) < .5, range(gap) + ' units away');
    const slack = J.map((j) => j.stopGap);
    expect('safety stop sits just below the lowest sled position, 2 to 8 units', Math.min(...slack) >= 2 && Math.min(...slack) <= 8, Math.min(...slack).toFixed(1));
    expect('hip stays on the pad', J.every((j) => len(j.hip) < .01), 'fixed');
  }
}
console.log(failed ? '\n' + failed + ' failed' : '\nall passed'); process.exit(failed ? 1 : 0);
