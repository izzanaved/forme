// Forme exercise figures: side view, drawn from joint positions.
// Units: body height = 300. World y points up; paths are flipped for SVG.
// Segment lengths are fractions of height (Drillis and Contini, 1966).
const H = 300;
const LEN = { thigh: .245 * H, shank: .246 * H, torso: .288 * H, upperArm: .186 * H, foreArm: .146 * H, grip: .05 * H, foot: .152 * H };
// The approved look from milestone 1, as in the app.
const INK = { skin: '#9C8CC4', skinFar: '#C3B8DC', arm: '#9C8CC4', armFar: '#C3B8DC', top: '#F2A98C', topFar: '#D98F73', sleeve: '#F2A98C', pelvis: '#40355F', legs: '#40355F', legsFar: '#75699A', shoe: '#FFFFFF', shoeFar: '#E9E4F3', shoeLine: '#2B2440', shoeLineFar: '#75699A', line: '#2B2440', pad: '#5C5470', frame: '#A9A3B5', frameDark: '#7E778D', plate: '#3A3447', bellFar: '#BDB8C7', stop: '#E0703F', floor: '#D8D0E6', footplate: '#2F2A3D', contact: '#12805F', skinLine: '#6F5F9C' };
// Proposed in milestone 3.1: one abstract purple body and neutral equipment. plain leaves out the shorts and sleeves.
// Only colours and those two shapes differ, so no joint moves.
const ABSTRACT = { plain: true, skin: '#9580D6', skinFar: '#C4B8EA', arm: '#4C3391', armFar: '#BBADE6', top: '#9580D6', topFar: '#C4B8EA', sleeve: '#4C3391', pelvis: '#9580D6', legs: '#6B4FBD', legsFar: '#BBADE6', shoe: '#6B4FBD', shoeFar: '#BBADE6', shoeLine: '#6B4FBD', shoeLineFar: '#BBADE6', line: '#2B2440', pad: '#5E6169', frame: '#ABAEB5', frameDark: '#7F838B', plate: '#3C3F46', bellFar: '#BFC2C8', stop: '#E0703F', floor: '#D6D3DC', footplate: '#2E3137', contact: '#12805F', skinLine: '#C4B8EA' };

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
    shape(smooth([s(-10, -9), s(-12, -2), s(-7, 5), s(3, 6), s(14, 0), s(27, -4), s(34, -7.5), s(33, -11.7), s(10, -11.7), s(-8, -11.7)]), far ? INK.shoeFar : INK.shoe, { stroke: far ? INK.shoeLineFar : INK.shoeLine, width: 1.6 }),
  ];
}
// A dumbbell seen at an angle, so both heads, the handle and the hand are visible.
// axis points along the handle, away from the viewer. Returned in two layers: behind and in front of the hand.
const BELL = { spread: 15.5, half: 3, narrow: 3.4, tall: 11.5, fist: 5.2 };
function dumbbell(hand, axis, far) {
  const up = [-axis[1], axis[0]], at = (x, y) => add(add(hand, mul(axis, x)), mul(up, y));
  const disc = (x, k) => smooth(Array.from({ length: 12 }, (_, i) => at(x + k * BELL.narrow * Math.cos(i * Math.PI / 6), k * BELL.tall * Math.sin(i * Math.PI / 6))));
  const head = (x) => [
    shape(disc(x + BELL.half, 1), far ? INK.frame : INK.plate),
    shape(poly([at(x - BELL.half, BELL.tall), at(x + BELL.half, BELL.tall), at(x + BELL.half, -BELL.tall), at(x - BELL.half, -BELL.tall)]), far ? INK.frame : INK.plate),
    shape(disc(x - BELL.half, 1), far ? INK.bellFar : INK.pad), shape(disc(x - BELL.half, .5), far ? INK.frame : INK.plate),
  ];
  return { back: [...head(BELL.spread), line(at(-BELL.spread, 0), at(BELL.spread - BELL.half, 0), far ? INK.bellFar : INK.frame, 4.5)], front: head(-BELL.spread), at };
}
// A closed fist around the handle, with the thumb on the forward side.
function fist(wrist, hand, at, far) {
  const c = far ? INK.armFar : INK.arm;
  const parts = [shape(chain([[wrist, 4], [at(0, 2.5), 5], [at(0, -1.5), BELL.fist]]), c)];
  if (!far) parts.push(line(at(3.6, 4.5), at(4.4, -3.2), INK.skinLine, 1.1), line(at(-2.2, -5.6), at(-2.2, -2.4), INK.skinLine, .9), line(at(.8, -5.8), at(.8, -2.6), INK.skinLine, .9));
  return parts;
}
function arm(shoulder, elbow, wrist, far, open) {
  const c = far ? INK.armFar : INK.arm, end = add(wrist, mul(sub(wrist, elbow), 11 / len(sub(wrist, elbow))));
  return [
    shape(chain([[shoulder, 8], [along(shoulder, elbow, .4, 0), 7.6], [elbow, 6.1], [along(elbow, wrist, .3, 0), 6.1], [wrist, 4]]), c),
    ...(open ? [] : [shape(chain([[wrist, 4], [end, 5.4]]), c)]),
  ];
}
const line = (a, b, colour, width) => shape('M' + pt(a) + 'L' + pt(b), 'none', { stroke: colour, width });
const sleeve = (s, e, far) => INK.plain ? [] : shape(chain([[s, 9.4], [along(s, e, .3, 0), 9]]), far ? INK.topFar : INK.sleeve);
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
    pelvis: INK.plain ? [] : [shape(limb(hip, add(hip, mul(u, 18)), f([[-.2, 13, 16.5], [.4, 13.6, 17], [.95, 13.6, 16]]), 13, 2), INK.pelvis)],
  };
}

// ---------- Dumbbell Romanian deadlift. p: 0 standing, 1 lowest point ----------
function deadlift(p) {
  const shankLean = mix(3, -5, p), thighLean = mix(5, 30, p), lean = mix(2, 72, p);
  const ankle = [0, 11.7];
  const knee = add(ankle, mul(dir(90 - shankLean), LEN.shank));
  const hip = add(knee, mul(dir(90 + thighLean), LEN.thigh));
  const shoulder = add(hip, mul(dir(90 - lean), LEN.torso));
  const lower = LEN.foreArm + LEN.grip, soft = rad(8); // elbow bend
  const reach = Math.sqrt(LEN.upperArm ** 2 + lower ** 2 + 2 * LEN.upperArm * lower * Math.cos(soft));
  const legFront = (y) => {
    if (y > knee[1]) { const t = Math.min(1, (y - knee[1]) / (hip[1] - knee[1])); return mix(knee[0], hip[0], t) + mix(9.5, 14.5, t); }
    const t = Math.max(0, (y - ankle[1]) / (knee[1] - ankle[1])); return mix(ankle[0], knee[0], t) + mix(5.5, 9.5, t);
  };
  // Hang the arm so the fist just clears the front of the leg.
  let hand = [0, 0], x = 20, clear = 0;
  for (let i = 0; i < 30; i++) {
    const y = shoulder[1] - Math.sqrt(reach * reach - (x - shoulder[0]) ** 2);
    hand = [x, y]; clear = -99;
    for (let k = -5; k <= 5; k += 2.5) clear = Math.max(clear, legFront(y + k));
    x = mix(x, clear + BELL.fist + 2.5, .5);
  }
  const elbow = joint(shoulder, hand, LEN.upperArm, lower, -1), wrist = add(elbow, mul(sub(hand, elbow), LEN.foreArm / lower));
  const headDir = 90 - lean; // the head moves with the spine
  const b = trunk(hip, shoulder, headDir, -1), off = (q) => add(q, [7, 2.5]);
  const down = mul(sub(hand, wrist), 1 / LEN.grip), axis = [-down[1], down[0]];
  const near = dumbbell(hand, axis, false), farBell = dumbbell(off(hand), axis, true);
  return {
    joints: { ankle, knee, hip, shoulder, elbow, wrist, hand, sole: [0, -1], lean, headDir, legGap: hand[0] - BELL.fist - clear, bell: { heads: [near.at(-BELL.spread, 0), near.at(BELL.spread, 0)], headHalf: BELL.half + BELL.narrow, fistHalf: BELL.fist } },
    shapes: [
      shape(bar([-105, -1.5], [130, -1.5], 3), INK.floor),
      ...farBell.back, ...arm(off(shoulder), off(elbow), off(wrist), true, true), ...fist(off(wrist), off(hand), farBell.at, true), ...farBell.front,
      ...leg(off(hip), off(knee), off(ankle), [0, -1], [1, 0], -1, true),
      ...b.head, ...(INK.plain ? [...b.body, ...leg(hip, knee, ankle, [0, -1], [1, 0], -1, false)] : [...leg(hip, knee, ankle, [0, -1], [1, 0], -1, false), ...b.pelvis, ...b.body]),
      ...near.back, ...arm(shoulder, elbow, wrist, false, true), ...fist(wrist, hand, near.at, false), ...[sleeve(shoulder, elbow, false)].flat(), ...near.front,
      line([-9, .4], [33, .4], INK.contact, 2.6),
    ],
  };
}

const SLED = { half: 13, stop: 5 }; // half-lengths along the rail
// ---------- 45-degree leg press. p: 0 legs nearly straight, 1 lowest point ----------
function legPress(p) {
  const back = 152, plateFacing = 35, rail = dir(45), hip = [0, 0];
  const lowest = add(mul(dir(102), LEN.thigh), mul(dir(17), LEN.shank)); // knee bent 85 degrees
  const ankle = add(lowest, mul(rail, 38 * (1 - p)));
  const knee = joint(hip, ankle, LEN.thigh, LEN.shank, 1);
  const shoulder = mul(dir(back), LEN.torso);
  const handle = [8, -7], wristAim = sub(handle, mul(dir(-25), 8));
  const elbow = joint(shoulder, wristAim, LEN.upperArm, LEN.foreArm, -1);
  const N = dir(plateFacing), toe = [-N[1], N[0]], face = add(ankle, mul(N, 12));
  const slideAt = (a) => { const c = add(add(a, mul(N, 21)), mul(toe, -6)); return (c[0] - 78) * rail[0] + (c[1] - 32) * rail[1]; };
  // The stop catches the sled just after the lowest working position.
  const lowestSlide = slideAt(lowest), stop = lowestSlide - SLED.half - 5 - SLED.stop;
  const plateBase = add(face, mul(toe, -34)), plateTop = add(face, mul(toe, 52));
  const carriage = add(add(face, mul(N, 9)), mul(toe, -6));
  const track = (s) => add([78, 32], mul(rail, s)); // rail under the sled
  const slide = slideAt(ankle), shoe = track(slide);
  const bd = dir(back), bn = [-bd[1], bd[0]], pad = (s, o) => add(mul(bd, s), mul(bn, o));
  const seat = dir(14), sn = [-seat[1], seat[0]], st = (s, o) => add(mul(seat, s), mul(sn, o));
  const floor = -78, b = trunk(hip, shoulder, back - 4, -1, true), off = (q) => add(q, [3, 5]);
  const round = (d, fill, w) => shape(d, fill, { stroke: fill, width: w, join: 'round' });
  const disc = add(carriage, mul(N, 17));
  return {
    joints: { ankle, knee, hip, shoulder, elbow, wrist: wristAim, sole: N, trunkDir: back, stopGap: slide - SLED.half - stop - SLED.stop, foot: { heel: add(add(ankle, mul(toe, -8)), mul(N, 11.7)), ball: add(add(ankle, mul(toe, 28)), mul(N, 11.7)), plate: face, normal: N } },
    shapes: [
      shape(bar([-175, floor - 1.5], [262, floor - 1.5], 3), INK.floor),
      // Frame
      shape(bar([-120, floor + 5], [232, floor + 5], 10), INK.frameDark),
      shape(bar([-92, floor + 8], pad(84, 26), 8), INK.frameDark), shape(bar([-6, floor + 8], pad(6, 24), 9), INK.frameDark),
      shape(bar([8, floor + 8], track(-22), 9), INK.frameDark), shape(bar([222, floor + 8], track(168), 9), INK.frameDark),
      shape(bar(track(-24), track(170), 8), INK.frame),
      // Pads
      round(poly([pad(-8, 19), pad(140, 19), pad(140, 26), pad(-8, 26)]), INK.pad, 5),
      round(poly([pad(104, 13), pad(136, 13), pad(136, 19), pad(104, 19)]), INK.pad, 5),
      round(poly([st(-6, -25), st(30, -25), st(30, -19), st(-6, -19)]), INK.pad, 5),
      // Far leg, then sled, then near leg
      ...leg(off(hip), off(knee), off(ankle), N, toe, 1, true),
      shape(circle(disc, 31), INK.frameDark), shape(circle(disc, 27), INK.frame), shape(circle(disc, 9), INK.frameDark),
      // Safety stop: a bright block fixed to the rail.
      shape(poly([[-SLED.stop, -6], [SLED.stop, -6], [SLED.stop, 17], [-SLED.stop, 17]].map(([a, b]) => add(track(stop + a), mul([-rail[1], rail[0]], b)))), INK.stop),
      shape(bar(carriage, shoe, 11), INK.frameDark), shape(bar(add(shoe, mul(rail, -13)), add(shoe, mul(rail, 13)), 14), INK.frameDark),
      round(poly([plateBase, plateTop, add(plateTop, mul(N, 5)), add(plateBase, mul(N, 5))]), INK.footplate, 3),
      ...b.head, ...b.body, ...b.pelvis, ...leg(hip, knee, ankle, N, toe, 1, false),
      // Green lines mark what stays in contact: back and hips on the pad, heel to toe on the plate.
      line(pad(-6, 17.6), pad(92, 17.6), INK.contact, 2.6),
      line(add(face, mul(toe, -9)), add(face, mul(toe, 33)), INK.contact, 2.6),
      shape(bar(st(2, -22), handle, 5), INK.frame),
      ...arm(shoulder, elbow, wristAim, false), ...[sleeve(shoulder, elbow, false)].flat(),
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
if (typeof module !== 'undefined') module.exports = { EXERCISES, LEN, INK, ABSTRACT, poseAt, H, sub, len, deg };
