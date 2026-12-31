// Forme exercise figures: side view, drawn from joint positions.
// Units: body height = 300. World y points up; paths are flipped for SVG.
// Segment lengths are fractions of height (Drillis and Contini, 1966).
const H = 300;
const LEN = { thigh: .245 * H, shank: .246 * H, torso: .288 * H, upperArm: .186 * H, foreArm: .146 * H, grip: .05 * H, foot: .152 * H };
const INK = { skin: '#9C8CC4', skinFar: '#C3B8DC', top: '#F2A98C', topFar: '#D98F73', legs: '#40355F', legsFar: '#75699A', shoe: '#FFFFFF', shoeFar: '#E9E4F3', line: '#2B2440', pad: '#5C5470', frame: '#A9A3B5', frameDark: '#7E778D', plate: '#3A3447', stop: '#E0703F', floor: '#D8D0E6' };

const rad = (d) => d * Math.PI / 180, deg = (r) => r * 180 / Math.PI;
const add = (a, b) => [a[0] + b[0], a[1] + b[1]], sub = (a, b) => [a[0] - b[0], a[1] - b[1]];
const mul = (a, k) => [a[0] * k, a[1] * k], len = (a) => Math.hypot(a[0], a[1]);
const dir = (d) => [Math.cos(rad(d)), Math.sin(rad(d))];
const mix = (a, b, t) => a + (b - a) * t;
const n1 = (v) => Math.round(v * 100) / 100;
const pt = (p) => n1(p[0]) + ' ' + n1(-p[1]);
const ease = (t) => (1 - Math.cos(Math.PI * t)) / 2;

// Middle joint of a two-bone chain. side +1 or -1 picks which way it bends.
function joint(a, b, l1, l2, side) {
  const d = sub(b, a), D = Math.min(len(d), l1 + l2 - .01);
  const u = mul(d, 1 / len(d)), k = (l1 * l1 - l2 * l2 + D * D) / (2 * D), h = Math.sqrt(Math.max(0, l1 * l1 - k * k));
  return add(add(a, mul(u, k)), mul([-u[1], u[0]], side * h));
}
function smooth(ps) {
  const n = ps.length, at = (i) => ps[(i + n) % n];
  let d = 'M' + pt(ps[0]);
  for (let i = 0; i < n; i++) {
    const c1 = add(at(i), mul(sub(at(i + 1), at(i - 1)), 1 / 6)), c2 = sub(at(i + 1), mul(sub(at(i + 2), at(i)), 1 / 6));
    d += 'C' + pt(c1) + ' ' + pt(c2) + ' ' + pt(at(i + 1));
  }
  return d + 'Z';
}
// Outline around a bone from a to b. rows: [position along bone, left half-width, right half-width].
function limb(a, b, rows, capA, capB) {
  const L = len(sub(b, a)), u = mul(sub(b, a), 1 / L), v = [-u[1], u[0]];
  const p = (t, w) => add(add(a, mul(u, t * L)), mul(v, w));
  const left = rows.map((r) => p(r[0], r[1])), right = rows.map((r) => p(r[0], -r[2])).reverse();
  return smooth([...left, add(b, mul(u, capB)), ...right, sub(a, mul(u, capA))]);
}
const circle = (c, r) => 'M' + pt([c[0] - r, c[1]]) + 'a' + r + ' ' + r + ' 0 1 0 ' + 2 * r + ' 0a' + r + ' ' + r + ' 0 1 0 ' + -2 * r + ' 0Z';
// Tapered chain through circles [centre, radius]. Bones share a radius at each joint, so joints stay smooth.
function chain(cs) {
  const disc = ([c, r]) => 'M' + pt([c[0] - r, c[1]]) + 'a' + r + ' ' + r + ' 0 1 1 ' + 2 * r + ' 0a' + r + ' ' + r + ' 0 1 1 ' + -2 * r + ' 0Z';
  let d = cs.map(disc).join('');
  for (let i = 0; i + 1 < cs.length; i++) {
    const [a, ra] = cs[i], [b, rb] = cs[i + 1], L = len(sub(b, a)), u = mul(sub(b, a), 1 / L), v = [-u[1], u[0]];
    const s = (ra - rb) / L, c = Math.sqrt(1 - s * s), on = (q, r, k) => add(add(q, mul(u, r * s)), mul(v, k * r * c));
    d += poly([on(a, ra, 1), on(b, rb, 1), on(b, rb, -1), on(a, ra, -1)]);
  }
  return d;
}
const along = (a, b, t, off) => { const u = mul(sub(b, a), 1 / len(sub(b, a))); return add(add(a, mul(sub(b, a), t)), mul([-u[1], u[0]], off)); };
// Smooth egg shape: long half-length l along direction u, half-width w.
const oval = (c, u, l, w) => smooth(Array.from({ length: 12 }, (_, i) => { const a = i * Math.PI / 6; return add(add(c, mul(u, l * Math.cos(a))), mul([-u[1], u[0]], w * Math.sin(a) * (1 + .06 * Math.cos(a)))); }));
const poly = (ps) => 'M' + ps.map(pt).join('L') + 'Z';
const bar = (a, b, w) => { const u = mul(sub(b, a), 1 / len(sub(b, a))), v = mul([-u[1], u[0]], w / 2); return poly([add(a, v), add(b, v), sub(b, v), sub(a, v)]); };
// The hairline stroke hides seams where parts of one shape meet.
const shape = (d, fill, more) => ({ d, fill, stroke: fill, width: .5, ...more });

// front: +1 when the knee cap / toes are on the left of the bone's direction, else -1.
function leg(hip, knee, ankle, sole, toe, front, far) {
  const c = far ? INK.legsFar : INK.legs, up = mul(sole, -1);
  const s = (x, y) => add(add(ankle, mul(toe, x)), mul(up, y));
  return [
    shape(chain([[hip, 13.8], [along(hip, knee, .35, front * .8), 13], [knee, 9.2], [along(knee, ankle, .3, -front * 1.8), 9], [along(knee, ankle, .65, -front * .8), 6.8], [ankle, 5.3]]), c),
    shape(smooth([s(-10, -9), s(-12, -2), s(-7, 5), s(3, 6), s(14, 0), s(27, -4), s(34, -7.5), s(33, -11.7), s(10, -11.7), s(-8, -11.7)]), far ? INK.shoeFar : INK.shoe, { stroke: far ? INK.legsFar : INK.line, width: 1.6 }),
  ];
}
function arm(shoulder, elbow, wrist, far) {
  const c = far ? INK.skinFar : INK.skin, end = add(wrist, mul(sub(wrist, elbow), 11 / len(sub(wrist, elbow))));
  return [
    shape(chain([[shoulder, 8], [along(shoulder, elbow, .4, 0), 7.6], [elbow, 6.1], [along(elbow, wrist, .3, 0), 6.1], [wrist, 4]]), c),
    shape(chain([[wrist, 4], [end, 5.4]]), c),
  ];
}
const sleeve = (s, e, far) => shape(chain([[s, 9.4], [along(s, e, .3, 0), 9]]), far ? INK.topFar : INK.top);
// flat: the back is pressed against a pad, so its outline is straight.
function trunk(hip, shoulder, headDir, front, flat) {
  const f = (rows) => rows.map(([t, fr, b]) => [t, fr, flat ? 16.5 : b]).map(([t, fr, bk]) => front > 0 ? [t, fr, bk] : [t, bk, fr]);
  const u = mul(sub(shoulder, hip), 1 / len(sub(shoulder, hip))), base = add(shoulder, mul(u, 5)), h = dir(headDir);
  const head = add(base, mul(h, 31)), side = mul([-h[1], h[0]], front * 2.5);
  return {
    head: [
      shape(limb(base, add(base, mul(h, 20)), [[0, 8, 8], [1, 7.2, 7.2]], 5, 4), INK.skin),
      shape(oval(add(head, side), h, 18.5, 14.8), INK.skin),
    ],
    body: [shape(limb(hip, shoulder, f([[-.03, 13, 16.5], [.14, 13.5, 16.5], [.38, 13.5, 12], [.68, 16.5, 14.5], [.93, 13, 13]]), 13, 9), INK.top)],
    pelvis: [shape(limb(hip, add(hip, mul(u, 18)), f([[-.2, 13, 16.5], [.4, 13.6, 17], [.95, 13.6, 16]]), 13, 2), INK.legs)],
  };
}

// ---------- Dumbbell Romanian deadlift. p: 0 standing, 1 lowest point ----------
function deadlift(p) {
  const shankLean = mix(3, -5, p), thighLean = mix(5, 30, p), lean = mix(2, 72, p);
  const ankle = [0, 11.7];
  const knee = add(ankle, mul(dir(90 - shankLean), LEN.shank));
  const hip = add(knee, mul(dir(90 + thighLean), LEN.thigh));
  const shoulder = add(hip, mul(dir(90 - lean), LEN.torso));
  const reach = LEN.upperArm + LEN.foreArm + LEN.grip - .5;
  // Slide the straight arm until the dumbbell just clears the front of the leg.
  const legFront = (y) => {
    if (y > knee[1]) { const t = Math.min(1, (y - knee[1]) / (hip[1] - knee[1])); return mix(knee[0], hip[0], t) + mix(9.5, 14.5, t); }
    const t = Math.max(0, (y - ankle[1]) / (knee[1] - ankle[1])); return mix(ankle[0], knee[0], t) + mix(5.5, 9.5, t);
  };
  let hand = [0, 0], x = 20;
  for (let i = 0; i < 30; i++) {
    const y = shoulder[1] - Math.sqrt(reach * reach - (x - shoulder[0]) ** 2);
    hand = [x, y];
    let clear = -99; for (let k = -12; k <= 12; k += 3) clear = Math.max(clear, legFront(y + k) + Math.sqrt(144 - k * k));
    x = mix(x, clear + 1.5, .5);
  }
  const elbow = add(shoulder, mul(sub(hand, shoulder), LEN.upperArm / reach)), wrist = add(shoulder, mul(sub(hand, shoulder), (LEN.upperArm + LEN.foreArm) / reach));
  const headDir = 90 - lean; // the head moves with the spine
  const b = trunk(hip, shoulder, headDir, -1), off = (q) => add(q, [7, 2.5]);
  const bell = (c, far) => far ? [shape(circle(c, 12), INK.frame)] : [shape(circle(c, 12), INK.plate), shape(circle(c, 8), INK.pad), shape(circle(c, 3), INK.frame)];
  return {
    joints: { ankle, knee, hip, shoulder, elbow, wrist, hand, sole: [0, -1], lean, headDir },
    shapes: [
      shape(bar([-105, -1.5], [130, -1.5], 3), INK.floor),
      ...bell(off(hand), true), ...arm(off(shoulder), off(elbow), off(wrist), true),
      ...leg(off(hip), off(knee), off(ankle), [0, -1], [1, 0], -1, true),
      ...b.head, ...leg(hip, knee, ankle, [0, -1], [1, 0], -1, false), ...b.pelvis, ...b.body,
      ...arm(shoulder, elbow, wrist, false), sleeve(shoulder, elbow, false), ...bell(hand, false),
    ],
  };
}

// ---------- 45-degree leg press. p: 0 legs nearly straight, 1 lowest point ----------
function legPress(p) {
  const back = 152, plateFacing = 35, rail = dir(45), hip = [0, 0];
  const lowest = add(mul(dir(102), LEN.thigh), mul(dir(17), LEN.shank)); // knee bent 85 degrees
  const ankle = add(lowest, mul(rail, 38 * (1 - p)));
  const knee = joint(hip, ankle, LEN.thigh, LEN.shank, 1);
  const shoulder = mul(dir(back), LEN.torso);
  const handle = [8, -7], wristAim = sub(handle, mul(dir(-25), 8));
  const elbow = joint(shoulder, wristAim, LEN.upperArm, LEN.foreArm, -1);
  const N = dir(plateFacing), toe = [-N[1], N[0]], face = add(ankle, mul(N, 12.5));
  const plateBase = add(face, mul(toe, -34)), plateTop = add(face, mul(toe, 52));
  const carriage = add(add(face, mul(N, 9)), mul(toe, -6));
  const line = (s) => add([78, 32], mul(rail, s)); // rail under the sled
  const slide = (carriage[0] - 78) * rail[0] + (carriage[1] - 32) * rail[1], shoe = line(slide);
  const bd = dir(back), bn = [-bd[1], bd[0]], pad = (s, o) => add(mul(bd, s), mul(bn, o));
  const seat = dir(14), sn = [-seat[1], seat[0]], st = (s, o) => add(mul(seat, s), mul(sn, o));
  const floor = -78, b = trunk(hip, shoulder, back - 4, -1, true), off = (q) => add(q, [3, 5]);
  const round = (d, fill, w) => shape(d, fill, { stroke: fill, width: w, join: 'round' });
  const disc = add(carriage, mul(N, 17));
  return {
    joints: { ankle, knee, hip, shoulder, elbow, wrist: wristAim, sole: N, trunkDir: back },
    shapes: [
      shape(bar([-175, floor - 1.5], [262, floor - 1.5], 3), INK.floor),
      // Frame
      shape(bar([-120, floor + 5], [232, floor + 5], 10), INK.frameDark),
      shape(bar([-92, floor + 8], pad(84, 26), 8), INK.frameDark), shape(bar([-6, floor + 8], pad(6, 24), 9), INK.frameDark),
      shape(bar([8, floor + 8], line(-22), 9), INK.frameDark), shape(bar([222, floor + 8], line(168), 9), INK.frameDark),
      shape(bar(line(-24), line(170), 8), INK.frame),
      shape(bar(add(line(-9), mul([-rail[1], rail[0]], 0)), add(line(-9), mul([-rail[1], rail[0]], 15)), 8), INK.stop),
      // Pads
      round(poly([pad(-8, 19), pad(140, 19), pad(140, 26), pad(-8, 26)]), INK.pad, 5),
      round(poly([pad(104, 13), pad(136, 13), pad(136, 19), pad(104, 19)]), INK.pad, 5),
      round(poly([st(-6, -25), st(30, -25), st(30, -19), st(-6, -19)]), INK.pad, 5),
      // Far leg, then sled, then near leg
      ...leg(off(hip), off(knee), off(ankle), N, toe, 1, true),
      shape(circle(disc, 31), INK.frame), shape(circle(disc, 27), INK.plate), shape(circle(disc, 9), INK.frame),
      shape(bar(carriage, shoe, 11), INK.frameDark), shape(bar(add(shoe, mul(rail, -13)), add(shoe, mul(rail, 13)), 14), INK.frameDark),
      round(poly([plateBase, plateTop, add(plateTop, mul(N, 5)), add(plateBase, mul(N, 5))]), INK.frameDark, 3),
      ...b.head, ...b.body, ...b.pelvis, ...leg(hip, knee, ankle, N, toe, 1, false),
      shape(bar(st(2, -22), handle, 5), INK.frame),
      ...arm(shoulder, elbow, wristAim, false), sleeve(shoulder, elbow, false),
    ],
  };
}

const EXERCISES = {
  'romanian-deadlift': { name: 'Dumbbell Romanian deadlift', draw: deadlift, box: '-105 -312 245 322', phases: ['Lower', 'Stretch', 'Stand', 'Reset'] },
  'leg-press': { name: 'Leg press', draw: legPress, box: '-172 -196 436 280', phases: ['Lower', 'Hold', 'Press', 'Reset'] },
};
// Five-second loop: 2.2 s down, 0.4 s hold, 1.8 s up, 0.6 s rest.
function poseAt(seconds) {
  const t = ((seconds % 5) + 5) % 5;
  if (t < 2.2) return { p: ease(t / 2.2), phase: 0 };
  if (t < 2.6) return { p: 1, phase: 1 };
  if (t < 4.4) return { p: 1 - ease((t - 2.6) / 1.8), phase: 2 };
  return { p: 0, phase: 3 };
}
if (typeof module !== 'undefined') module.exports = { EXERCISES, LEN, INK, poseAt, H, sub, len, deg };
