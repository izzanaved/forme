"""Builds the design proposal pages in docs/design/screens. Run: python3 docs/design/build.py
The pages open in the Claude design canvas, not on their own. The figures come from media-review/pilots/figure.js."""
import json, pathlib
ROOT = pathlib.Path(__file__).resolve().parents[2]
OUT = ROOT / 'docs/design/screens'; OUT.mkdir(exist_ok=True)
FIG = (ROOT / 'media-review/pilots/figure.js').read_text().split('if (typeof module')[0]
A = "Figtree, 'Segoe UI', Roboto, sans-serif"; B = "'Bricolage Grotesque', 'Segoe UI', Roboto, sans-serif"
INK, MUTE, DEEP, BG, LAV, PEACH, MINT, LINE = '#2B2440', '#5F5675', '#40355F', '#FCFAF8', '#EAE4F5', '#FBE2D5', '#D9EFE5', '#E6E0EC'

def svg(paths, size=24, w=2, extra=''):
    return f'<svg width="{size}" height="{size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" {extra}>{paths}</svg>'
I = {'today': '<rect x="4" y="5" width="16" height="15" rx="3"></rect><path d="M4 10h16M9 3v4M15 3v4"></path>', 'plan': '<path d="M9 6h11M9 12h11M9 18h11M4 6h.01M4 12h.01M4 18h.01"></path>',
     'progress': '<path d="M4 19h16M7 15v-3M12 15V7M17 15v-5"></path>', 'settings': '<path d="M4 7h9M17 7h3M4 17h3M11 17h9"></path><circle cx="15" cy="7" r="2"></circle><circle cx="9" cy="17" r="2"></circle>',
     'back': '<path d="M15 5l-7 7 7 7"></path>', 'next': '<path d="M9 5l7 7-7 7"></path>', 'close': '<path d="M6 6l12 12M18 6L6 18"></path>', 'check': '<path d="M5 12.5l4.5 4.5L19 7.5"></path>',
     'pause': '<path d="M9 6v12M15 6v12"></path>', 'play': '<path d="M8 5.5v13l10.5-6.5z"></path>', 'replay': '<path d="M5 12a7 7 0 1 0 2.2-5.1M5 4v4h4"></path>'}
def ic(n, size=24, w=2): return svg(I[n], size, w)

def page(file, title, body, logic='return {};', state='', methods='', props=None, w=390, h=844, font=A, bg=BG, fig=False):
    fam = 'Figtree:wght@400;500;600;700' if font == A else 'Bricolage+Grotesque:wght@400;500;600;700;800'
    p = dict(props or {}); p['$preview'] = {'width': w, 'height': h}
    (OUT / file).write_text(f'''<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>{title}</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family={fam}&display=swap">
<style>body{{margin:0}}main{{scrollbar-width:none}}button{{font-family:inherit;color:inherit}}a{{color:{INK}}}a:hover{{color:{DEEP}}}</style>
</helmet>
<div style="width: {w}px; height: {h}px; box-sizing: border-box; overflow: hidden; display: flex; flex-direction: column; background: {bg}; color: {INK}; font-family: {font}; font-size: 16px; line-height: 1.4">
{body}
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{json.dumps(p)}'>
{FIG if fig else ''}
class Component extends DCLogic {{
{state}
{methods}
renderVals() {{
{logic}
}}
}}
</script>
</body>
</html>
''')

def nav(active, line=LINE, pill=LAV):
    out = ''
    for key, name, href in [('today', 'Today', 'Main.dc.html'), ('plan', 'Plan', ''), ('progress', 'Progress', 'Progress.dc.html'), ('settings', 'Settings', 'Settings.dc.html')]:
        on = key == active; tag = 'a' if href else 'button'
        out += f'<{tag} {"href=" + chr(34) + href + chr(34) if href else "type=" + chr(34) + "button" + chr(34)} {"aria-current=" + chr(34) + "page" + chr(34) if on else ""} style="flex: 1; min-height: 60px; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 2px; background: none; border: 0; padding: 0; text-decoration: none; color: {INK if on else MUTE}; font-size: 13px; font-weight: {700 if on else 500}"><span style="display: flex; align-items: center; justify-content: center; width: 56px; height: 30px; border-radius: 15px; background: {pill if on else "transparent"}">{ic(key, 22)}</span>{name}</{tag}>'
    return f'<nav aria-label="Main" style="display: flex; border-top: 1px solid {line}; padding: 6px 12px 14px">{out}</nav>'
def primary(label, href=None, on='', bg=DEEP, radius=18):
    st = f'display: flex; align-items: center; justify-content: center; min-height: 56px; width: 100%; box-sizing: border-box; border: 0; border-radius: {radius}px; background: {bg}; color: #FFFFFF; font-size: 18px; font-weight: 600; text-decoration: none'
    return f'<a href="{href}" style="{st}">{label}</a>' if href else f'<button type="button" {on} style="{st}">{label}</button>'
def still(name, p, w, h, label=''):
    import subprocess
    js = f"const f=require('{ROOT}/media-review/pilots/figure.js');const e=f.EXERCISES['{name}'];console.log(JSON.stringify([e.box,e.draw({p}).shapes]))"
    box, shapes = json.loads(subprocess.run(['node', '-e', js], capture_output=True, text=True, check=True).stdout)
    a = f'role="img" aria-label="{label}"' if label else 'aria-hidden="true"'
    return f'<svg viewBox="{box}" width="{w}" height="{h}" {a} style="display: block; flex: none">' + ''.join(f'<path d="{s["d"]}" fill="{s["fill"]}" stroke="{s["stroke"]}" stroke-width="{s["width"]}" stroke-linejoin="round"></path>' for s in shapes) + '</svg>'
MOVING = '<svg viewBox="{{ box }}" width="100%" height="HEIGHT" role="img" aria-label="{{ label }}" style="display: block"><sc-for list="{{ shapes }}" as="s" hint-placeholder-count="20"><path d="{{ s.d }}" fill="{{ s.fill }}" stroke="{{ s.stroke }}" stroke-width="{{ s.width }}" stroke-linejoin="round"></path></sc-for></svg>'

# Shared five-second loop with pause, replay and a still for reduced motion.
LOOP = '''componentDidMount() {
  this.motion = window.matchMedia('(prefers-reduced-motion: reduce)');
  this.onMotion = () => { if (this.motion.matches) this.setState({ playing: false, time: 2.3 }); };
  this.motion.addEventListener('change', this.onMotion); this.onMotion();
  let last = performance.now();
  const step = (now) => {
    if (now - last >= 30) { const dt = Math.min(.1, (now - last) / 1000); last = now; if (this.state.playing) this.setState((s) => ({ time: (s.time + dt) % 5 })); }
    this.frame = requestAnimationFrame(step);
  };
  this.frame = requestAnimationFrame(step);
}
componentWillUnmount() { cancelAnimationFrame(this.frame); this.motion.removeEventListener('change', this.onMotion); }'''
def loop_vals(ex, label, extra=''):
    return f'''const ex = EXERCISES['{ex}'], pose = poseAt(this.state.time), playing = this.state.playing;
return {{ box: ex.box, shapes: ex.draw(pose.p).shapes, phase: ex.phases[pose.phase], playing, paused: !playing, playLabel: playing ? 'Pause' : 'Play', label: {json.dumps(label)},
  toggle: () => this.setState({{ playing: !playing }}), replay: () => this.setState({{ time: 0, playing: true }}){extra} }};'''
RDL_ALT = 'Side view. A person stands holding dumbbells, pushes the hips back and lowers them close to the legs to between knee and mid-shin with a flat back, then stands up again.'
LEG_ALT = 'Side view. A person lies back on a leg press, bends the knees to about 90 degrees as the sled comes down, then presses it away without locking the knees.'

# ---------------- Direction A: Soft daylight ----------------
def header(title, sub, right=''):
    return f'<header style="display: flex; align-items: flex-end; justify-content: space-between; padding: 40px 20px 0"><div><h1 style="margin: 0; font-size: 32px; line-height: 1.15; font-weight: 700; letter-spacing: -0.02em">{title}</h1><p style="margin: 4px 0 0; color: {MUTE}">{sub}</p></div>{right}</header>'
def week(paused=False):
    out = ''
    for i, (d, n) in enumerate(zip('MTWTFSS', range(12, 19))):
        today, done = n == 14, n == 12 and not paused
        mark = f'<span style="display: flex; align-items: center; justify-content: center; width: 18px; height: 18px; border-radius: 9px; background: {DEEP}; color: #FFFFFF">{ic("check", 12, 3)}</span>' if done else (f'<span style="display: flex; color: {MUTE if not today else "#FFFFFF"}">{ic("pause", 16)}</span>' if paused else '<span style="height: 18px"></span>')
        names = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday']
        lab = f'{names[i]} {n}' + (', today' if today else '') + (', completed' if done else '') + (', paused' if paused else '')
        out += f'<button type="button" aria-label="{lab}" {"aria-pressed=" + chr(34) + "true" + chr(34) if today else ""} style="display: flex; flex-direction: column; align-items: center; gap: 3px; padding: 9px 0 8px; border: 0; border-radius: 16px; background: {DEEP if today else "transparent"}; color: {"#FFFFFF" if today else INK}"><span style="font-size: 13px; color: {"#E4DDF2" if today else MUTE}">{d}</span><span style="font-size: 18px; font-weight: 600">{n}</span>{mark}</button>'
    return f'<div style="display: grid; grid-template-columns: repeat(7, minmax(0, 1fr)); gap: 2px; padding: 16px 16px 0">{out}</div>'
def row(name, sub, right=''):
    return f'<button type="button" style="display: flex; align-items: center; justify-content: space-between; gap: 12px; min-height: 60px; padding: 8px 4px; border: 0; border-top: 1px solid {LINE}; background: none; text-align: left; font-size: 16px"><span style="display: flex; flex-direction: column"><span style="font-weight: 600">{name}</span><span style="font-size: 14px; color: {MUTE}">{sub}</span></span><span style="display: flex; color: {MUTE}">{right or ic("next", 20)}</span></button>'
DONE = f'<span style="display: flex; align-items: center; gap: 6px; font-size: 14px; font-weight: 600; color: {INK}">{ic("check", 18, 2.5)}Done</span>'

page('Main.dc.html', 'Today', header('Today', 'Strength building, week 2 of 4') + week() + f'''
<main style="flex: 1; min-height: 0; display: flex; flex-direction: column; padding: 16px 20px 0">
<section style="background: {LAV}; border-radius: 28px; padding: 18px 0 8px 20px; display: flex; flex-direction: column">
<div style="padding-right: 20px"><p style="margin: 0; font-size: 14px; font-weight: 600; color: {MUTE}">Next workout</p>
<h2 style="margin: 2px 0 0; font-size: 26px; line-height: 1.2; font-weight: 700; letter-spacing: -0.01em">Legs and glutes</h2></div>
<div style="display: flex; align-items: flex-end; justify-content: space-between; margin-top: 4px">
<div style="display: flex; flex-direction: column; gap: 2px; padding-bottom: 6px"><span>Day 2</span><span style="color: {MUTE}">7 exercises</span><span style="color: {MUTE}">45–60 min</span><button type="button" style="min-height: 48px; padding: 0; border: 0; background: none; font-size: 15px; font-weight: 600; text-decoration: underline; text-underline-offset: 3px; text-align: left; white-space: nowrap">Mark as done</button></div>
{still('leg-press', .55, 232, 149)}</div>
</section>
<div style="display: flex; align-items: baseline; justify-content: space-between; padding: 18px 4px 8px"><h2 style="margin: 0; font-size: 18px; font-weight: 700">This week</h2><span style="color: {MUTE}">1 of 3 workouts</span></div>
{row('Chest, biceps and triceps', 'Day 1, Monday', DONE)}
{row('Back and shoulders', 'Day 3')}
</main>
<div style="padding: 10px 20px 12px">{primary('Start Day 2', 'Checklist.dc.html')}</div>''' + nav('today'))

page('TodayPaused.dc.html', 'Today during the pause', header('Today', 'Programme paused') + week(True) + f'''
<main style="flex: 1; min-height: 0; display: flex; flex-direction: column; padding: 16px 20px 0">
<section style="background: {MINT}; border-radius: 28px; padding: 18px 20px 4px; display: flex; flex-direction: column; gap: 6px">
<h2 style="margin: 0; font-size: 26px; line-height: 1.2; font-weight: 700; letter-spacing: -0.01em">You’re on a planned pause</h2>
<p style="margin: 0; max-width: 300px">Strength building starts on the day you resume, with seven lighter days first.</p>
<p style="margin: 0; color: #4A5A55">Planned until Sunday 18 October. Nothing changes until you resume.</p>
<button type="button" style="align-self: flex-start; min-height: 48px; padding: 0; border: 0; background: none; font-size: 16px; font-weight: 600; text-decoration: underline; text-underline-offset: 3px">Change pause dates</button>
</section>
<h2 style="margin: 0; padding: 16px 4px 0; font-size: 18px; font-weight: 700">Feel like moving?</h2>
<p style="margin: 0; padding: 0 4px 6px; color: {MUTE}">Workouts still count, and the pause stays on.</p>
{row('Chest, biceps and triceps', 'Day 1, two sets each')}
{row('Legs and glutes', 'Day 2, two sets each')}
{row('Back and shoulders', 'Day 3, two sets each')}
</main>
<div style="padding: 10px 20px 12px">{primary('Resume programme')}</div>''' + nav('today'))

page('Checklist.dc.html', 'Workout checklist', f'''<header style="padding: 34px 20px 14px 8px; display: flex; align-items: flex-start; gap: 4px"><a href="Main.dc.html" aria-label="Back to Today" style="display: flex; align-items: center; justify-content: center; width: 48px; height: 48px">{ic('back')}</a>
<div style="flex: 1; padding-top: 6px"><h1 style="margin: 0; font-size: 26px; line-height: 1.2; font-weight: 700; letter-spacing: -0.02em">Legs and glutes</h1><p style="margin: 2px 0 0; color: {MUTE}">Day 2, {{{{ count }}}} of 9 done</p></div></header>
<main style="flex: 1; min-height: 0; overflow-y: auto; padding: 0 20px 16px; display: flex; flex-direction: column; gap: 12px">
<sc-for list="{{{{ groups }}}}" as="g" hint-placeholder-count="5"><section style="display: flex; flex-direction: column; flex: none; border-radius: 22px; padding: 10px 14px 4px 16px; background: {{{{ g.bg }}}}">
<h2 style="margin: 0; font-size: 14px; font-weight: 600; color: {MUTE}">{{{{ g.name }}}}</h2>
<sc-for list="{{{{ g.items }}}}" as="x" hint-placeholder-count="2"><div style="display: flex; align-items: center; gap: 8px; min-height: 54px">
<a href="Guided.dc.html" style="flex: 1; display: flex; flex-direction: column; text-decoration: none; padding: 5px 0"><span style="font-weight: 600; line-height: 1.25">{{{{ x.name }}}}</span><span style="font-size: 14px; color: {MUTE}">{{{{ x.detail }}}}</span></a>
<button type="button" aria-label="{{{{ x.label }}}}" aria-pressed="{{{{ x.done }}}}" onClick="{{{{ x.toggle }}}}" style="display: flex; align-items: center; justify-content: center; flex: none; width: 48px; height: 48px; border: 0; background: none"><sc-if value="{{{{ x.done }}}}" hint-placeholder-val="{{{{ false }}}}"><span style="display: flex; align-items: center; justify-content: center; width: 28px; height: 28px; border-radius: 10px; background: {DEEP}; color: #FFFFFF">{ic('check', 18, 3)}</span></sc-if><sc-if value="{{{{ x.open }}}}" hint-placeholder-val="{{{{ true }}}}"><span style="width: 24px; height: 24px; border-radius: 10px; border: 2px solid #7A7091; background: #FFFFFF"></span></sc-if></button>
</div></sc-for></section></sc-for>
</main>
<div style="padding: 10px 20px 24px; border-top: 1px solid {LINE}; display: flex; flex-direction: column; gap: 4px">{primary('Continue: Romanian deadlifts', 'Guided.dc.html')}<button type="button" style="min-height: 48px; border: 0; background: none; font-size: 16px; font-weight: 600">Finish workout</button></div>''',
state="state = { done: [0, 1] };", logic=f'''const plan = [
  ['Warm-up', '{PEACH}', [['Easy cardio', '5 min']]],
  ['Strength', '{LAV}', [['Leg press', 'Quads, glutes · 3 sets of 12'], ['Dumbbell Romanian deadlifts', 'Hamstrings, glutes · 2 sets of 10'], ['Seated leg curls', 'Hamstrings · 2 sets of 12'], ['Hip thrust machine', 'Glutes · 2 sets of 12'], ['Standing calf raises', 'Calves · 2 sets of 15']]],
  ['Core', '{MINT}', [['Plank', '2 sets of 30 sec']]],
  ['Cardio', '{PEACH}', [['Stationary cycling', '10–15 min']]],
  ['Cool-down', '{MINT}', [['Easy stretching', 'A few minutes']]]];
let n = 0; const done = this.state.done;
return {{ count: done.length, groups: plan.map(([name, bg, items]) => ({{ name, bg, items: items.map(([name, detail]) => {{ const id = n++, on = done.includes(id); return {{ name, detail, done: on, open: !on, label: name + ', done', toggle: () => this.setState({{ done: on ? done.filter((d) => d !== id) : [...done, id] }}) }}; }}) }})) }};''')

STEPS = ['Stand tall with a dumbbell in each hand, knees soft.', 'Push your hips back. Keep your back flat, your head in line with it, and the weights close to your legs.', 'Stop between knee and mid-shin, or sooner if your back starts to round.', 'Push through your feet and squeeze your glutes to stand.']
def ctl(on, name, icon, bg='#FFFFFF'): return f'<button type="button" onClick="{{{{ {on} }}}}" aria-label="{name}" style="display: flex; align-items: center; justify-content: center; width: 48px; height: 48px; border: 0; border-radius: 24px; background: {bg}">{icon}</button>'
PLAYPAUSE = f'<sc-if value="{{{{ playing }}}}" hint-placeholder-val="{{{{ true }}}}">{ic("pause")}</sc-if><sc-if value="{{{{ paused }}}}" hint-placeholder-val="{{{{ false }}}}">{ic("play")}</sc-if>'
bars = ''.join(f'<span style="flex: 1; height: 6px; border-radius: 3px; background: {DEEP if i < 2 else ("#9C8CC4" if i == 2 else "#D9D0EA")}"></span>' for i in range(9))
page('Guided.dc.html', 'Guided exercise', f'''<section style="background: {LAV}; border-radius: 0 0 32px 32px; padding: 34px 12px 10px; display: flex; flex-direction: column">
<div style="display: flex; align-items: center; gap: 12px"><a href="Checklist.dc.html" aria-label="Close and return to the checklist" style="display: flex; align-items: center; justify-content: center; width: 48px; height: 48px">{ic('close')}</a><div aria-hidden="true" style="flex: 1; display: flex; gap: 4px">{bars}</div><span style="min-width: 52px; font-weight: 600">3 of 9</span></div>
<div style="display: flex; align-items: flex-end; margin-top: 2px"><span style="width: 48px"></span><div style="flex: 1">{MOVING.replace("HEIGHT", str(268))}</div><div style="display: flex; flex-direction: column; gap: 8px">{ctl('replay', 'Replay', ic('replay'))}{ctl('toggle', '{{ playLabel }}', PLAYPAUSE)}</div></div>
</section>
<main style="flex: 1; min-height: 0; overflow-y: auto; padding: 16px 20px 12px; display: flex; flex-direction: column; gap: 12px">
<div><h1 style="margin: 0; font-size: 25px; line-height: 1.2; font-weight: 700; letter-spacing: -0.02em">Dumbbell Romanian deadlifts</h1><p style="margin: 3px 0 0; color: {MUTE}">Hamstrings and glutes · two dumbbells</p></div>
<div style="display: flex; gap: 10px"><div style="flex: 1; background: {PEACH}; border-radius: 18px; padding: 9px 14px"><span style="display: block; font-size: 20px; font-weight: 700">2 sets of 10</span><span style="font-size: 14px; color: #6B4A3B">Rest 60–90 sec</span></div>
<label style="flex: 1; background: #FFFFFF; border: 1px solid #8A80A0; border-radius: 18px; padding: 8px 14px"><span style="display: flex; align-items: baseline; gap: 6px"><input value="8" inputmode="decimal" aria-label="Weight per hand in kilograms, optional" style="width: 16px; border: 0; padding: 0; background: none; font: 700 20px {A}; color: {INK}"><span style="font-weight: 600">kg per hand</span></span><span style="font-size: 14px; color: {MUTE}">Last time 8 kg</span></label></div>
<ol style="margin: 0; padding: 0 0 0 22px; display: flex; flex-direction: column; gap: 8px">{''.join(f'<li style="padding-left: 4px">{s}</li>' for s in STEPS)}</ol>
<p style="margin: 0"><strong>Keep safe.</strong> Finish with 2–3 reps still in you. Stop if anything feels sharp or dizzy.</p>
</main>
<div style="padding: 10px 20px 20px; border-top: 1px solid {LINE}; display: flex; flex-direction: column; gap: 2px">{primary('Complete &amp; Next')}<div style="display: flex; justify-content: space-between"><button type="button" style="min-height: 48px; padding: 0 12px; border: 0; background: none; font-size: 16px; font-weight: 600">Previous</button><button type="button" style="min-height: 48px; padding: 0 12px; border: 0; background: none; font-size: 16px; font-weight: 600">Skip this one</button></div></div>''',
state='state = { time: 0, playing: true };', methods=LOOP, logic=loop_vals('romanian-deadlift', RDL_ALT), fig=True)

# Progress: Thursday 1 October starts in column 4.
def cal():
    out = ''.join(f'<span aria-hidden="true" style="text-align: center; font-size: 13px; color: {MUTE}">{d}</span>' for d in 'MTWTFSS') + '<span></span>' * 3
    for n in range(1, 32):
        st = 'Paused' if n <= 4 else 'Completed' if n in (5, 7, 12) else 'Partial' if n == 9 else ''
        css = {'Paused': f'background: repeating-linear-gradient(135deg, #D9D3E2 0 2px, transparent 2px 6px)', 'Completed': f'background: {DEEP}; color: #FFFFFF; font-weight: 700', 'Partial': f'border: 2px solid {DEEP}; background: #EAE4F5', '': ''}[st]
        if n == 14: css = f'border: 2px dashed {DEEP}; font-weight: 700'
        inner = f'<span style="display: flex; align-items: center; justify-content: center; box-sizing: border-box; width: 34px; height: 34px; border-radius: 17px; {css}"><span style="{"background: " + BG + "; border-radius: 6px; padding: 0 3px" if st == "Paused" else ""}">{n}</span></span>'
        lab = f'{n} October' + (f', {st.lower()}' if st else ', today' if n == 14 else '')
        out += f'<button type="button" aria-label="{lab}" style="display: flex; align-items: center; justify-content: center; height: 44px; padding: 0; border: 0; background: none; font-size: 15px">{inner}</button>'
    return f'<div style="display: grid; grid-template-columns: repeat(7, minmax(0, 1fr)); row-gap: 0px">{out}</div>'
def key(css, t): return f'<span style="display: flex; align-items: center; gap: 6px"><span aria-hidden="true" style="box-sizing: border-box; width: 16px; height: 16px; border-radius: 8px; {css}"></span>{t}</span>'
pts = [(9, 35, '12 Aug'), (16, 40, '19 Aug'), (23, 45, '26 Aug'), (65, 40, '7 Oct')]
X = lambda d: 34 + (d - 9) / 56 * 268; Y = lambda k: 92 - (k - 30) / 20 * 74
chart = f'<svg viewBox="0 0 330 118" width="100%" role="img" aria-label="Leg press weight. 12 August 35 kg, 19 August 40 kg, 26 August 45 kg, 7 October 40 kg."><rect x="{X(28):.0f}" y="10" width="{X(63)-X(28):.0f}" height="82" rx="8" fill="#F1EDF5"></rect><text x="{(X(28)+X(63))/2:.0f}" y="78" text-anchor="middle" font-size="12" fill="{MUTE}">Paused</text>' + ''.join(f'<line x1="30" x2="322" y1="{Y(k):.0f}" y2="{Y(k):.0f}" stroke="{LINE}"></line><text x="22" y="{Y(k)+4:.0f}" text-anchor="end" font-size="12" fill="{MUTE}">{k}</text>' for k in (30, 40, 50)) + f'<polyline points="{" ".join(f"{X(d):.0f},{Y(k):.0f}" for d, k, _ in pts[:3])}" fill="none" stroke="{DEEP}" stroke-width="2"></polyline>' + ''.join(f'<circle cx="{X(d):.0f}" cy="{Y(k):.0f}" r="5" fill="{DEEP}" stroke="#FFFFFF" stroke-width="2"><title>{t}: {k} kg</title></circle>' for d, k, t in pts) + f'<text x="{X(23):.0f}" y="{Y(45)-10:.0f}" text-anchor="middle" font-size="12" font-weight="600" fill="{INK}">45 kg</text><text x="{X(65):.0f}" y="{Y(40)-10:.0f}" text-anchor="middle" font-size="12" font-weight="600" fill="{INK}">40 kg</text><text x="{X(9):.0f}" y="112" text-anchor="middle" font-size="12" fill="{MUTE}">12 Aug</text><text x="{X(23):.0f}" y="112" text-anchor="middle" font-size="12" fill="{MUTE}">26 Aug</text><text x="{X(65):.0f}" y="112" text-anchor="middle" font-size="12" fill="{MUTE}">7 Oct</text></svg>'
arrow = lambda i, n: f'<button type="button" aria-label="{n}" style="display: flex; align-items: center; justify-content: center; width: 48px; height: 48px; border: 0; background: none">{ic(i, 20)}</button>'
page('Progress.dc.html', 'Progress', header('Progress', 'Strength building, week 2 of 4') + f'''
<main style="flex: 1; min-height: 0; overflow-y: auto; padding: 14px 20px 12px; display: flex; flex-direction: column">
<div style="display: flex; gap: 10px"><div style="flex: 1; background: {PEACH}; border-radius: 22px; padding: 10px 16px"><span style="display: block; font-size: 28px; line-height: 1.2; font-weight: 700">14</span>workout days</div><div style="flex: 1; background: {MINT}; border-radius: 22px; padding: 10px 16px"><span style="display: block; font-size: 28px; line-height: 1.2; font-weight: 700">1 of 3</span>this week</div></div>
<div style="display: flex; align-items: center; justify-content: space-between; margin: 6px -12px 0 0"><h2 style="margin: 0; font-size: 18px; font-weight: 700">October</h2><div style="display: flex">{arrow('back', 'Previous month')}{arrow('next', 'Next month')}</div></div>
{cal()}
<div style="display: flex; flex-wrap: wrap; gap: 4px 16px; padding: 6px 0 0; font-size: 14px; color: {MUTE}">{key(f'background: {DEEP}', 'Completed')}{key(f'border: 2px solid {DEEP}; background: #EAE4F5', 'Partial')}{key('background: repeating-linear-gradient(135deg, #B4ABC4 0 2px, transparent 2px 5px)', 'Paused')}{key(f'border: 2px dashed {DEEP}', 'Today')}</div>
<div style="display: flex; align-items: center; justify-content: space-between; border-top: 1px solid {LINE}; margin-top: 12px; padding-top: 4px"><h2 style="margin: 0; font-size: 18px; font-weight: 700">Weights</h2><button type="button" style="display: flex; align-items: center; gap: 4px; min-height: 48px; border: 0; background: none; padding: 0; font-size: 16px; font-weight: 600">Leg press{ic('next', 18)}</button></div>
<p style="margin: 0 0 4px; font-size: 14px; color: {MUTE}">Load shown on the machine, in kg</p>{chart}
</main>''' + nav('progress'), h=860)

def radio(on, t, s): return f'<button type="button" role="radio" aria-checked="{"true" if on else "false"}" style="display: flex; align-items: center; gap: 14px; min-height: 64px; padding: 8px 14px; border: 2px solid {DEEP if on else "transparent"}; border-radius: 18px; background: {"#FFFFFF" if on else "transparent"}; text-align: left; font-size: 16px"><span aria-hidden="true" style="box-sizing: border-box; width: 22px; height: 22px; border-radius: 11px; border: {"7px" if on else "2px"} solid {DEEP}; background: #FFFFFF; flex: none"></span><span><strong style="font-weight: 600">{t}</strong><span style="display: block; font-size: 14px; color: {MUTE}">{s}</span></span></button>'
def setrow(t, v): return f'<button type="button" style="display: flex; align-items: center; justify-content: space-between; min-height: 52px; padding: 4px 0; border: 0; border-top: 1px solid {LINE}; background: none; font-size: 16px"><span>{t}</span><span style="display: flex; align-items: center; gap: 6px; font-weight: 600">{v}{ic("next", 18)}</span></button>'
page('Settings.dc.html', 'Settings', header('Settings', 'Changes save straight away') + f'''
<main style="flex: 1; min-height: 0; overflow-y: auto; padding: 18px 20px 12px; display: flex; flex-direction: column; gap: 20px">
<section role="radiogroup" aria-label="What to record" style="background: {LAV}; border-radius: 26px; padding: 14px 10px 10px; display: flex; flex-direction: column; gap: 4px"><h2 style="margin: 0 0 4px; padding: 0 8px; font-size: 18px; font-weight: 700">What to record</h2>{radio(False, 'Completion only', 'One tap per exercise')}{radio(True, 'Completion and weight', 'Adding a weight is always optional')}</section>
<section style="display: flex; flex-direction: column"><h2 style="margin: 0 0 8px; font-size: 18px; font-weight: 700">Your programme</h2>{setrow('Started', 'Mon 3 Aug')}{setrow('Pause', '31 Aug – 4 Oct')}{setrow('Resumed', 'Mon 5 Oct')}
<p style="margin: 0; padding-top: 10px; border-top: 1px solid {LINE}; font-size: 15px; color: {MUTE}">Changing a date moves the weeks ahead. Workouts you’ve already logged stay exactly as they were.</p></section>
<section style="background: {PEACH}; border-radius: 26px; padding: 14px 18px 16px"><h2 style="margin: 0 0 4px; font-size: 18px; font-weight: 700">Your data stays here</h2><p style="margin: 0">Everything is stored only on this phone. Removing Forme or changing phones erases it.</p></section>
</main>''' + nav('settings'))

# ---------------- Direction B: Colour block ----------------
C1, C2, NIGHT = '#BFE3D3', '#BFE3D3', '#1F1A33'
def tabs(active): return f'<nav aria-label="Main" style="display: flex; background: {NIGHT}; padding: 4px 8px 16px">' + ''.join(f'<button type="button" {"aria-current=" + chr(34) + "page" + chr(34) if t == active else ""} style="flex: 1; min-height: 52px; border: 0; background: none; font-size: 16px; font-weight: {700 if t == active else 500}; color: {"#FFFFFF" if t == active else "#C9C2DB"}; text-decoration: {"underline" if t == active else "none"}; text-underline-offset: 8px; text-decoration-thickness: 3px">{t}</button>' for t in ('Today', 'Plan', 'Progress', 'Settings')) + '</nav>'
days = ''.join(f'<button type="button" aria-label="{n} October" style="min-height: 60px; border: 0; padding: 0; background: {NIGHT if n == 14 else "transparent"}; color: {"#FFFFFF" if n == 14 else NIGHT}; display: flex; flex-direction: column; align-items: center; justify-content: center; font-size: 19px; font-weight: 700"><span style="font-size: 13px; font-weight: 500">{d}</span><span style="{"text-decoration: line-through; text-decoration-thickness: 3px" if n == 12 else ""}">{n}</span></button>' for d, n in zip(('Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'), range(12, 19)))
page('BoldToday.dc.html', 'Today, colour block', f'''<div style="flex: 1; min-height: 0; display: flex; flex-direction: column; background: {C1}; padding-top: 38px; color: {NIGHT}">
<div style="display: grid; grid-template-columns: repeat(7, minmax(0, 1fr)); padding: 0 12px">{days}</div>
<div style="padding: 22px 20px 0"><p style="margin: 0; font-size: 17px; font-weight: 600">Day 2, next up</p><h1 style="margin: 4px 0 0; font-size: 62px; line-height: 0.92; font-weight: 800; letter-spacing: -0.045em">Legs and glutes</h1></div>
<div style="flex: 1; min-height: 0; display: flex; align-items: flex-end; justify-content: center">{still('leg-press', .3, 372, 239)}</div></div>
<div style="background: {NIGHT}; color: #FFFFFF; padding: 16px 20px 6px; display: flex; flex-direction: column; gap: 14px"><div style="display: flex; justify-content: space-between; font-size: 17px"><span>Strength building, week 2</span><span style="font-weight: 700">1 of 3 done</span></div>
<button type="button" style="min-height: 64px; border: 0; background: {C1}; color: {NIGHT}; font-size: 22px; font-weight: 700">Start</button><button type="button" style="min-height: 48px; border: 0; background: none; color: #FFFFFF; font-size: 16px; font-weight: 600">Choose another workout</button></div>''' + tabs('Today'), font=B, bg=NIGHT)
page('BoldGuided.dc.html', 'Guided exercise, colour block', f'''<div style="background: {C2}; color: {NIGHT}; padding: 34px 8px 0; display: flex; flex-direction: column"><div style="display: flex; align-items: center; justify-content: space-between"><button type="button" aria-label="Close" style="display: flex; align-items: center; justify-content: center; width: 48px; height: 48px; border: 0; background: none">{ic('close', 26, 2.5)}</button><span style="font-size: 19px; font-weight: 700; padding-right: 12px">3 / 9</span></div>
<div style="display: flex; align-items: flex-end"><span style="width: 48px"></span><div style="flex: 1">{MOVING.replace("HEIGHT", str(320))}</div><div style="display: flex; flex-direction: column; padding-bottom: 14px">{ctl('replay', 'Replay', ic('replay', 26, 2.5), 'none')}{ctl('toggle', '{{ playLabel }}', PLAYPAUSE, 'none')}</div></div></div>
<main style="flex: 1; min-height: 0; overflow-y: auto; background: #FFFFFF; color: {NIGHT}; padding: 18px 20px; display: flex; flex-direction: column; gap: 12px"><div style="display: flex; justify-content: space-between; gap: 12px"><h1 style="margin: 0; font-size: 30px; line-height: 1; font-weight: 800; letter-spacing: -0.03em">Romanian deadlifts</h1><span style="font-size: 44px; line-height: 0.8; font-weight: 800; letter-spacing: -0.04em; white-space: nowrap">2×10</span></div>
<p style="margin: 0; font-size: 17px">Hamstrings and glutes. Two dumbbells, 8 kg per hand last time.</p>
<ol style="margin: 0; padding-left: 22px; font-size: 17px; display: flex; flex-direction: column; gap: 6px">{''.join(f'<li>{s}</li>' for s in STEPS[:3])}</ol></main>
<div style="display: flex; background: {NIGHT}; color: #FFFFFF; padding: 0 0 16px"><button type="button" style="flex: 1; min-height: 72px; border: 0; background: none; font-size: 17px; font-weight: 600">Skip</button><button type="button" style="flex: 2.6; min-height: 72px; border: 0; background: {C2}; color: {NIGHT}; font-size: 20px; font-weight: 700">Complete &amp; Next</button></div>''',
state='state = { time: 0, playing: true };', methods=LOOP, logic=loop_vals('romanian-deadlift', RDL_ALT), fig=True, font=B, bg=NIGHT)

# ---------------- Animation pilots ----------------
def pilot(file, ex, title, alt, sub, cues, box_h):
    page(file, title, f'''<div style="padding: 28px 32px 16px; display: flex; align-items: baseline; justify-content: space-between; gap: 16px"><h1 style="margin: 0; font-size: 28px; font-weight: 700; letter-spacing: -0.02em">{title}</h1><span style="color: {MUTE}">{sub}</span></div>
<div style="margin: 0 32px; background: {LAV}; border-radius: 28px; padding: 16px 20px 12px">{MOVING.replace("HEIGHT", str(box_h))}</div>
<div style="padding: 14px 32px 0; display: flex; align-items: center; gap: 12px">{ctl('toggle', '{{ playLabel }}', PLAYPAUSE, LAV)}{ctl('replay', 'Replay', ic('replay'), LAV)}<label style="flex: 1; display: flex; flex-direction: column; font-size: 14px; color: {MUTE}">Drag to check any position<input type="range" min="0" max="5" step="0.02" value="{{{{ time }}}}" onInput="{{{{ seek }}}}" onChange="{{{{ seek }}}}" style="width: 100%; height: 28px; margin: 0; accent-color: {DEEP}"></label><span aria-hidden="true" style="width: 74px; text-align: right; font-weight: 600">{{{{ phase }}}}</span></div>
<ul style="margin: 0; padding: 14px 32px 0 52px; display: flex; flex-direction: column; gap: 6px">{''.join(f'<li>{c}</li>' for c in cues)}</ul>''',
    state='state = { time: 0, playing: true };', methods=LOOP, logic=loop_vals(ex, alt, ', time: this.state.time, seek: (e) => this.setState({ time: Math.min(4.99, Number(e.target.value)), playing: false })'), fig=True, w=640, h=760)
pilot('PilotDeadlift.dc.html', 'romanian-deadlift', 'Dumbbell Romanian deadlift', RDL_ALT, 'Free weight', ['Hips travel back; knees stay softly bent, 8 to 25 degrees', 'Back stays flat with the head in line, and never drops below level', 'Dumbbells stay close to the legs and stop between knee and mid-shin', 'Finishes standing tall, without leaning back'], 410)
pilot('PilotLegPress.dc.html', 'leg-press', 'Leg press', LEG_ALT, '45-degree sled', ['Lower back and hips stay on the pad', 'Knees bend to about 85 degrees, clear of the ribs', 'Whole foot stays on the plate, heels included', 'Knees never lock at the top, and the orange stop sits below the sled'], 410)

boards, order = {}, []
def put(f, t, x, y, w=390, h=844, live=False):
    boards[f] = {'x': x, 'y': y, 'w': w, 'h': h, 'title': t, **({'is_interactive': True} if live else {})}; order.append(f)
for i, (f, t, l) in enumerate([('Main', 'Today', True), ('Checklist', 'Workout checklist', True), ('Guided', 'Guided exercise', True), ('Progress', 'Progress', True), ('Settings', 'Settings', True), ('TodayPaused', 'Today, during the pause', False)]): put(f + '.dc.html', 'A · ' + t, i * 470, 0, h=860 if f == 'Progress' else 844, live=l)
put('PilotDeadlift.dc.html', 'Pilot 1 · Dumbbell Romanian deadlift', 0, 1430, 640, 760, True); put('PilotLegPress.dc.html', 'Pilot 2 · Leg press', 720, 1430, 640, 760, True)
put('BoldToday.dc.html', 'B · Today', 1880, 1430); put('BoldGuided.dc.html', 'B · Guided exercise', 2350, 1430, live=True)
T = lambda x, y, t, w: {'x': x, 'y': y, 'text': t, 'kind': 'title1', 'maxW': w}
(OUT / 'canvas.json').write_text(json.dumps({'v': 3, 'createdOnFiles': {'v': 1, 'at': '2026-12-31T18:40:00Z'}, 'title': 'Forme design proposals', 'launch': {'view': 'canvas'}, 'pages': [], 'boards': boards, 'order': order, 'notes': {'a': T(0, -240, 'Direction A: Soft daylight', 2700), 'p': T(0, 1190, 'Animation pilots', 1360), 'b': T(1880, 1190, 'Direction B: Colour block', 860)}, 'designSystems': []}, indent=1))
