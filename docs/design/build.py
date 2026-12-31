"""Builds the design proposal pages in docs/design/screens. Run: python3 docs/design/build.py
The pages open in the Claude design canvas, not on their own. The figures come from media-review/pilots/figure.js."""
import json, pathlib, re
ROOT = pathlib.Path(__file__).resolve().parents[2]
OUT = ROOT / 'docs/design/screens'; OUT.mkdir(exist_ok=True)
EXTRA = ROOT / 'build/design-check'; EXTRA.mkdir(parents=True, exist_ok=True)  # small-phone and large-text versions, only for check.js
FIG = (ROOT / 'media-review/pilots/figure.js').read_text().split('if (typeof module')[0]
A = "Figtree, 'Segoe UI', Roboto, sans-serif"
INK, MUTE, DEEP, BG, LAV, PEACH, MINT, LINE = '#2B2440', '#5F5675', '#40355F', '#FCFAF8', '#EAE4F5', '#FBE2D5', '#D9EFE5', '#E6E0EC'

def svg(paths, size=24, w=2):
    return f'<svg width="{size}" height="{size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">{paths}</svg>'
I = {'today': '<rect x="4" y="5" width="16" height="15" rx="3"></rect><path d="M4 10h16M9 3v4M15 3v4"></path>', 'plan': '<path d="M9 6h11M9 12h11M9 18h11M4 6h.01M4 12h.01M4 18h.01"></path>',
     'progress': '<path d="M4 19h16M7 15v-3M12 15V7M17 15v-5"></path>', 'settings': '<path d="M4 7h9M17 7h3M4 17h3M11 17h9"></path><circle cx="15" cy="7" r="2"></circle><circle cx="9" cy="17" r="2"></circle>',
     'back': '<path d="M15 5l-7 7 7 7"></path>', 'next': '<path d="M9 5l7 7-7 7"></path>', 'close': '<path d="M6 6l12 12M18 6L6 18"></path>', 'check': '<path d="M5 12.5l4.5 4.5L19 7.5"></path>',
     'pause': '<path d="M9 6v12M15 6v12"></path>', 'play': '<path d="M8 5.5v13l10.5-6.5z"></path>', 'replay': '<path d="M5 12a7 7 0 1 0 2.2-5.1M5 4v4h4"></path>'}
def ic(n, size=24, w=2): return svg(I[n], size, w)

# Android 14 and newer enlarge small text more than large text. These are its sizes for 200%.
SP = [(8, 16), (10, 20), (12, 24), (14, 26), (18, 30), (20, 34), (24, 36), (30, 38), (100, 100)]
def big(px):
    for (a, x), (b, y) in zip(SP, SP[1:]):
        if a <= px <= b: return round(x + (y - x) * (px - a) / (b - a), 1)
    return px * 2
def enlarge(html):
    html = html.replace('font-size: 13.0px', 'font-size: 17.0px')  # bottom bar labels stop at 130%
    html = html.replace('font-size: 16.0px', 'font-size: 24.0px').replace('width: 38.0px; height: 38.0px', 'width: 46.0px; height: 46.0px')  # seven dates must fit one row, so their numbers stop at 150%
    html = re.sub(r'font-size: (\d+)px', lambda m: f'font-size: {big(int(m[1]))}px', html)
    return re.sub(r'font: (\d+) (\d+)px', lambda m: f'font: {m[1]} {big(int(m[2]))}px', html)

def page(file, title, body, logic='return {};', state='', methods='', w=390, h=844, bg=BG, fig=False, scale=1, extra=False):
    body = re.sub(r'(<[^>]*?")  +', r'\1 ', body)  # the canvas saves single spaces between attributes
    if scale == 2: body = enlarge(body)
    base = 28 if scale == 2 else 16
    p = {'$preview': {'width': w, 'height': h}}
    ((EXTRA if extra else OUT) / file).write_text(f'''<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>{title}</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Figtree:wght@400;500;600;700;800&amp;display=swap">
<style>body{{margin:0}}button{{font-family:inherit;color:inherit}}main{{scrollbar-width:none}}a{{color:{INK}}}a:hover{{color:{DEEP}}}</style>
</helmet>
<div style="width: {w}px; height: {h}px; box-sizing: border-box; overflow: hidden; display: flex; flex-direction: column; background: {bg}; color: {INK}; font-family: {A}; font-size: {base}px; line-height: 1.4">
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
    for key, name, href in [('today', 'Today', 'Main.dc.html'), ('plan', 'Plan', 'Plan.dc.html'), ('progress', 'Progress', 'Progress.dc.html'), ('settings', 'Settings', 'Settings.dc.html')]:
        on = key == active; tag = 'a' if href else 'button'
        out += f'<{tag} {"href=" + chr(34) + href + chr(34) if href else "type=" + chr(34) + "button" + chr(34)} {"aria-current=" + chr(34) + "page" + chr(34) if on else ""} style="flex: 1; min-height: 60px; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 2px; background: none; border: 0; padding: 0; text-decoration: none; color: {INK if on else MUTE}; font-size: 13.0px; font-weight: {700 if on else 500}"><span style="display: flex; align-items: center; justify-content: center; width: 56px; height: 30px; border-radius: 15px; background: {pill if on else "transparent"}">{ic(key, 22)}</span>{name}</{tag}>'
    return f'<nav aria-label="Main" style="display: flex; border-top: 1px solid {line}; padding: 6px 12px 14px">{out}</nav>'
def primary(label, href=None, on='', bg=DEEP, radius=18):
    st = f'display: flex; align-items: center; justify-content: center; min-height: 56px; padding: 4px 12px; text-align: center; width: 100%; box-sizing: border-box; border: 0; border-radius: {radius}px; background: {bg}; color: #FFFFFF; font-size: 18px; font-weight: 600; text-decoration: none'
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
RDL_ALT = 'Side view. A person stands holding dumbbells, pushes the hips back and lowers them close to the legs with a flat back, then stands up again.'
LEG_ALT = 'Side view. A person lies back on a leg press, bends the knees as the sled comes down, then presses it away without locking the knees.'

# ---------------- Soft daylight ----------------
def header(title, sub):
    return f'<header style="flex: none; padding: 36px 20px 0"><h1 style="margin: 0; font-size: 32px; line-height: 1.15; font-weight: 700; letter-spacing: -0.02em">{title}</h1><p style="margin: 4px 0 0; color: {MUTE}">{sub}</p></header>'
H2 = 'margin: 0; font-size: 18px; font-weight: 700'

# Small state marks for lists. Dates use cell() instead.
def mark(kind, light=False, size=18):
    fg, on = ('#FFFFFF', DEEP) if light else (DEEP, '#FFFFFF')
    if kind == 'Completed': return f'<span style="display: flex; align-items: center; justify-content: center; width: {size}px; height: {size}px; border-radius: 50%; background: {fg}; color: {on}">{ic("check", size - 6, 3.5)}</span>'
    if kind == 'Partial': return f'<svg width="{size}" height="{size}" viewBox="0 0 18 18" aria-hidden="true"><circle cx="9" cy="9" r="7.5" fill="none" stroke="{fg}" stroke-width="2"></circle><path d="M9 1.5a7.5 7.5 0 0 0 0 15z" fill="{fg}"></path></svg>'
    if kind == 'Paused': return f'<span style="display: flex; color: {"#FFFFFF" if light else MUTE}">{ic("pause", size, 2.5)}</span>'
    return f'<span style="height: {size}px"></span>'
DAYS = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday']
HATCH = 'repeating-linear-gradient(135deg, #CFC7DB 0 2px, #F6F3F9 2px 6px)'
CELL = {'Completed': f'background: {DEEP}; color: #FFFFFF; border: 2px solid {DEEP}', 'Partial': f'background: {LAV}; border: 2px solid {DEEP}',
        'Paused': f'background: {HATCH}; border: 1px solid #857A9A', '': 'border: 2px solid transparent'}
# One date cell for the week strip and the month: a large filled circle for what happened, with an icon on its edge.
# Dashed ring = today, dark tile = selected. Inside a dark tile, a completed circle turns white.
def cell(n, kind='', today=False, selected=False):
    css = f'background: #FFFFFF; color: {DEEP}; border: 2px solid #FFFFFF' if selected and kind == 'Completed' else CELL[kind]
    if today: css += f'; outline: 2px dashed {"#FFFFFF" if selected else DEEP}; outline-offset: {"1px" if kind else "-2px"}'
    ink = '#FFFFFF' if selected and not kind else 'inherit' if kind == 'Completed' else INK
    pad = '; background: #F6F3F9; border-radius: 6px; padding: 0 2px' if kind == 'Paused' else ''
    badge = {'Completed': ic('check', 11, 4), 'Partial': '<svg width="11" height="11" viewBox="0 0 18 18" aria-hidden="true"><circle cx="9" cy="9" r="7.5" fill="none" stroke="currentColor" stroke-width="3"></circle><path d="M9 1.5a7.5 7.5 0 0 0 0 15z" fill="currentColor"></path></svg>', 'Paused': ic('pause', 11, 3.5)}.get(kind, '')
    if badge: badge = f'<span style="position: absolute; right: -7px; bottom: -4px; box-sizing: border-box; width: 18px; height: 18px; border-radius: 9px; border: 1.5px solid {DEEP}; background: #FFFFFF; color: {DEEP}; display: flex; align-items: center; justify-content: center">{badge}</span>'
    return f'<span style="position: relative; box-sizing: border-box; width: 38.0px; height: 38.0px; border-radius: 50%; display: flex; align-items: center; justify-content: center; {css}"><span style="font-size: 16.0px; line-height: 1.2; font-weight: {700 if kind or today or selected else 500}; color: {ink}{pad}">{n}</span>{badge}</span>'
def day(n, name, kind='', today=False, selected=False, letter=True):
    label = f'{name} {n} October' + (', today' if today else '') + (f', {kind.lower()}' if kind else '')
    top = f'<span style="font-size: 13px; line-height: 1.2; color: {"#E4DDF2" if selected else MUTE}">{name[0]}</span>' if letter else ''
    return f'<button type="button" aria-label="{label}" aria-pressed="{"true" if selected else "false"}" style="min-width: 48px; min-height: 48px; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 4px; padding: {"7px 0 8px" if letter else "0"}; border: 0; border-radius: 16px; background: {DEEP if selected else "none"}">{top}{cell(n, kind, today, selected)}</button>'
def week(selected=14, kinds={12: 'Completed'}):
    return f'<div style="flex: none; display: grid; grid-template-columns: repeat(7, minmax(0, 1fr)); padding: 14px 10px 0">' + ''.join(day(n, DAYS[i], kinds.get(n, ''), n == 14, n == selected) for i, n in enumerate(range(12, 19))) + '</div>'
def row(name, sub, right=''):
    return f'<button type="button" style="flex: none; display: flex; align-items: center; justify-content: space-between; gap: 12px; min-height: 60px; padding: 8px 4px; border: 0; border-top: 1px solid {LINE}; background: none; text-align: left; font-size: 16px"><span style="display: flex; flex-direction: column"><span style="font-weight: 600">{name}</span><span style="font-size: 14px; color: {MUTE}">{sub}</span></span><span style="display: flex; color: {MUTE}">{right or ic("next", 20)}</span></button>'
DONE = f'<span style="display: flex; align-items: center; gap: 6px; font-size: 14px; font-weight: 600; color: {INK}">{mark("Completed")}Done</span>'
def textbutton(label, more=''): return f'<button type="button" style="align-self: flex-start; min-height: 48px; padding: 0; border: 0; background: none; font-size: 16px; font-weight: 600; text-decoration: underline; text-underline-offset: 3px; text-align: left; {more}">{label}</button>'
MAIN = 'flex: 1; min-height: 0; overflow-y: auto; display: flex; flex-direction: column'
def action(html, line=True): return f'<div style="flex: none; padding: 10px 20px 12px; {"border-top: 1px solid " + LINE if line else ""}">{html}</div>'

def today(file='Main.dc.html', **k):
    large = k.get('scale') == 2
    picture = '' if large else still('leg-press', .55, 216, 139)
    page(file, 'Today', header('Today', 'Strength building, week 2 of 4') + week() + f"""
<main style="{MAIN}; padding: 14px 20px 0">
<section style="flex: none; background: {LAV}; border-radius: 28px; padding: 16px 0 6px 20px; display: flex; flex-direction: column; overflow: hidden">
<div style="padding-right: 20px"><p style="margin: 0; font-size: 14px; font-weight: 600; color: {MUTE}">Next workout</p>
<h2 style="margin: 2px 0 0; font-size: 28px; line-height: 1.15; font-weight: 800; letter-spacing: -0.02em">Legs and glutes</h2></div>
<div style="display: flex; align-items: flex-end; justify-content: space-between; margin-top: 4px">
<div style="display: flex; flex-direction: column; gap: 2px; padding-bottom: 6px"><span>Day 2</span><span style="color: {MUTE}">7 exercises</span><span style="color: {MUTE}">45–60 min</span>{textbutton('Mark as done', 'white-space: nowrap')}</div>
{picture}</div>
</section>
<div style="flex: none; display: flex; flex-wrap: wrap; align-items: baseline; justify-content: space-between; padding: 16px 4px 8px"><h2 style="{H2}">This week</h2><span style="color: {MUTE}">1 of 3 workouts</span></div>
{row('Chest, biceps and triceps', 'Day 1, Monday', DONE)}
{row('Back and shoulders', 'Day 3')}
</main>
""" + action(primary('Start Day 2', 'Checklist.dc.html'), False) + nav('today'), **k)

def past(file='TodayPast.dc.html', **k):
    lines = ''.join(f'<li style="display: flex; justify-content: space-between; gap: 12px; padding: 7px 0"><span>{a}</span><span style="color: {MUTE}; text-align: right">{b}</span></li>' for a, b in [('Machine chest press', '3 × 10–12'), ('Pec deck fly', '2 × 12'), ('Dumbbell bicep curls', '2 × 12'), ('Hammer curls', '2 × 12'), ('Cable tricep pushdowns', '2 × 12'), ('Dead bugs', '2 × 10 per side'), ('Incline treadmill walking', '15–20 min')])
    page(file, 'Today, with another date selected', header('Monday 12 October', 'Strength building, week 2 of 4') + week(12) + f"""
<main style="{MAIN}; padding: 14px 20px 0">
<section style="flex: none; background: {MINT}; border-radius: 28px; padding: 16px 20px 8px; margin-bottom: 10px"><div style="display: flex; align-items: center; gap: 8px; font-size: 14px; font-weight: 600">{mark('Completed')}Completed, marked by you</div>
<h2 style="margin: 4px 0 2px; font-size: 24px; line-height: 1.2; font-weight: 800; letter-spacing: -0.02em">Chest, biceps and triceps</h2>
<p style="margin: 0; font-size: 14px; color: #40524C">Planned for that day. You didn’t tick exercises one by one.</p>
<ul style="margin: 6px 0 0; padding: 0; list-style: none">{lines}</ul>{textbutton('Edit this workout')}</section>
{row('Add another workout', 'For Monday 12 October')}
</main>
""" + action(primary('Back to today', 'Main.dc.html'), False) + nav('today'), **k)

def paused(file='TodayPaused.dc.html', **k):
    page(file, 'Today during the pause', header('Today', 'Programme paused') + week(14, {n: 'Paused' for n in range(12, 19)}) + f"""
<main style="{MAIN}; padding: 14px 20px 0">
<section style="flex: none; background: {MINT}; border-radius: 28px; padding: 18px 20px 4px; display: flex; flex-direction: column; gap: 6px">
<h2 style="margin: 0; font-size: 26px; line-height: 1.2; font-weight: 800; letter-spacing: -0.02em">You’re on a planned pause</h2>
<p style="margin: 0">It stays on until you resume. Your first seven days back are lighter.</p>
<p style="margin: 0; color: #40524C">Planned until Sunday 18 October.</p>{textbutton('Change pause dates')}</section>
<h2 style="{H2}; padding: 16px 4px 0">Feel like moving?</h2>
<p style="margin: 0; padding: 0 4px 6px; color: {MUTE}">Workouts still count, and the pause stays on.</p>
{row('Chest, biceps and triceps', 'Day 1, two sets each')}
{row('Legs and glutes', 'Day 2, two sets each')}
{row('Back and shoulders', 'Day 3, two sets each')}
</main>
""" + action(primary('Resume programme'), False) + nav('today'), **k)

def checklist(file='Checklist.dc.html', **k):
    page(file, 'Workout checklist', f"""<header style="flex: none; padding: 32px 20px 12px 8px; display: flex; align-items: flex-start; gap: 4px"><a href="Main.dc.html" aria-label="Back to Today" style="flex: none; display: flex; align-items: center; justify-content: center; width: 48px; height: 48px">{ic('back')}</a>
<div style="flex: 1; padding-top: 6px"><h1 style="margin: 0; font-size: 28px; line-height: 1.15; font-weight: 800; letter-spacing: -0.02em">Legs and glutes</h1><p style="margin: 2px 0 0; color: {MUTE}">Day 2, {{{{ count }}}} of 9 done</p></div></header>
<main style="{MAIN}; padding: 0 20px 16px; gap: 12px">
<sc-for list="{{{{ groups }}}}" as="g" hint-placeholder-count="5"><section style="display: flex; flex-direction: column; flex: none; border-radius: 22px; padding: 10px 14px 4px 16px; background: {{{{ g.bg }}}}">
<h2 style="margin: 0; font-size: 14px; font-weight: 600; color: {MUTE}">{{{{ g.name }}}}</h2>
<sc-for list="{{{{ g.items }}}}" as="x" hint-placeholder-count="2"><div style="display: flex; align-items: center; gap: 8px; min-height: 54px">
<a href="Guided.dc.html" style="flex: 1; min-height: 48px; box-sizing: border-box; display: flex; flex-direction: column; justify-content: center; text-decoration: none; padding: 5px 0"><span style="font-weight: 600; line-height: 1.25">{{{{ x.name }}}}</span><span style="font-size: 14px; color: {MUTE}">{{{{ x.detail }}}}</span></a>
<button type="button" aria-label="{{{{ x.label }}}}" aria-pressed="{{{{ x.done }}}}" onClick="{{{{ x.toggle }}}}" style="display: flex; align-items: center; justify-content: center; flex: none; width: 48px; height: 48px; border: 0; background: none"><sc-if value="{{{{ x.done }}}}" hint-placeholder-val="{{{{ false }}}}"><span style="display: flex; align-items: center; justify-content: center; width: 28px; height: 28px; border-radius: 10px; background: {DEEP}; color: #FFFFFF">{ic('check', 18, 3)}</span></sc-if><sc-if value="{{{{ x.open }}}}" hint-placeholder-val="{{{{ true }}}}"><span style="width: 24px; height: 24px; border-radius: 10px; border: 2px solid #7A7091; background: #FFFFFF"></span></sc-if></button>
</div></sc-for></section></sc-for>
</main>
""" + f'<div style="flex: none; padding: 10px 20px 16px; border-top: 1px solid {LINE}; display: flex; flex-direction: column; gap: 2px">{primary("Continue: Romanian deadlifts", "Guided.dc.html")}<button type="button" style="min-height: 48px; border: 0; background: none; font-size: 16px; font-weight: 600">Finish workout</button></div>',
    state="state = { done: [0, 1] };", logic=f"""const plan = [
  ['Warm-up', '{PEACH}', [['Easy cardio', '5 min']]],
  ['Strength', '{LAV}', [['Leg press', 'Quads, glutes · 3 sets of 12'], ['Dumbbell Romanian deadlifts', 'Hamstrings, glutes · 2 sets of 10'], ['Seated leg curls', 'Hamstrings · 2 sets of 12'], ['Hip thrust machine', 'Glutes · 2 sets of 12'], ['Standing calf raises', 'Calves · 2 sets of 15']]],
  ['Core', '{MINT}', [['Plank', '2 sets of 30 sec']]],
  ['Cardio', '{PEACH}', [['Stationary cycling', '10–15 min']]],
  ['Cool-down', '{MINT}', [['Easy stretching', 'A few minutes']]]];
let n = 0; const done = this.state.done;
return {{ count: done.length, groups: plan.map(([name, bg, items]) => ({{ name, bg, items: items.map(([name, detail]) => {{ const id = n++, on = done.includes(id); return {{ name, detail, done: on, open: !on, label: name + ', done', toggle: () => this.setState({{ done: on ? done.filter((d) => d !== id) : [...done, id] }}) }}; }}) }})) }};""", **k)

STEPS = ['Stand tall with a dumbbell in each hand, knees soft.', 'Push your hips back. Keep your back flat, your head in line with it, and the weights close to your legs.', 'Go only as low as you can with a flat back. The right depth is different for everyone.', 'Push through your whole foot and squeeze your glutes to stand.']
def ctl(on, name, icon, bg='#FFFFFF'): return f'<button type="button" onClick="{{{{ {on} }}}}" aria-label="{name}" style="flex: none; display: flex; align-items: center; justify-content: center; width: 48px; height: 48px; border: 0; border-radius: 24px; background: {bg}">{icon}</button>'
PLAYPAUSE = f'<sc-if value="{{{{ playing }}}}" hint-placeholder-val="{{{{ true }}}}">{ic("pause")}</sc-if><sc-if value="{{{{ paused }}}}" hint-placeholder-val="{{{{ false }}}}">{ic("play")}</sc-if>'

def guided(file='Guided.dc.html', weight=True, h=844, **k):
    large = k.get('scale') == 2
    bars = ''.join(f'<span style="flex: 1; height: 6px; border-radius: 3px; background: {DEEP if i < 2 else ("#9C8CC4" if i == 2 else "#D3C9E6")}"></span>' for i in range(9))
    demo = int(h * (.385 if h > 700 else .29))
    top = f"""<section style="flex: none; background: {LAV}; border-radius: 0 0 32px 32px; padding: 32px 8px 8px; display: flex; flex-direction: column">
<div style="display: flex; align-items: center; gap: 10px; padding-right: 12px"><a href="Checklist.dc.html" aria-label="Close and return to the checklist" style="flex: none; display: flex; align-items: center; justify-content: center; width: 48px; height: 48px">{ic('close')}</a><div aria-hidden="true" style="flex: 1; display: flex; gap: 4px">{bars}</div><span style="font-weight: 700; white-space: nowrap">3 of 9</span></div>
<div style="position: relative">{MOVING.replace("HEIGHT", str(demo))}<div style="position: absolute; right: 6px; bottom: 6px; display: flex; flex-direction: column; gap: 8px">{ctl('replay', 'Replay', ic('replay'))}{ctl('toggle', '{{ playLabel }}', PLAYPAUSE)}</div></div>
</section>"""
    side = f"""<label style="flex: 1; min-width: {240 if large else 150}px; min-height: 48px; box-sizing: border-box; background: #FFFFFF; border: 2px solid #7A7091; border-radius: 18px; padding: 7px 14px; display: block"><span style="display: block; font-size: 14px; font-weight: 600">Weight today, optional</span><span style="display: flex; align-items: baseline; gap: 6px"><input inputmode="decimal" aria-label="Weight today in kilograms per hand, optional" style="flex: 1; width: 40px; min-width: 40px; border: 0; border-bottom: 2px solid {LINE}; padding: 0; background: none; font: 700 20px {A}; color: {INK}"><span style="white-space: nowrap">kg per hand</span></span><span style="display: block; font-size: 14px; color: {MUTE}">Last time: 8 kg</span></label>""" if weight else ''
    detail = f"""<div style="flex: none"><h1 style="margin: 0; font-size: 32px; line-height: 1.02; font-weight: 800; letter-spacing: -0.03em">Dumbbell Romanian deadlifts</h1><p style="margin: 5px 0 0; color: {MUTE}">Hamstrings and glutes</p></div>
<div style="flex: none; display: flex; flex-wrap: wrap; align-items: center; gap: 10px 18px"><p style="margin: 0"><span style="display: block; font-size: 46px; line-height: 1; font-weight: 800; letter-spacing: -0.04em; white-space: nowrap">2 × 10</span><span style="font-size: 14px; color: {MUTE}">sets × reps</span></p>{side}</div>
<p style="flex: none; margin: 0; font-weight: 600">Rest 60–90 sec between sets, up to 2 min</p>
<ol style="flex: none; margin: 0; padding: 0 0 0 24px; font-size: 17px; display: flex; flex-direction: column; gap: 8px">{''.join(f'<li style="padding-left: 4px">{s}</li>' for s in STEPS)}</ol>
<p style="flex: none; margin: 0; font-size: 17px"><strong>Keep safe.</strong> Finish with 2–3 reps still in you. Stop if you feel sharp pain or dizziness.</p>"""
    prev = f'<button type="button" aria-label="Previous exercise" style="flex: none; display: flex; align-items: center; justify-content: center; width: 48px; min-height: 56px; border: 0; background: none">{ic("back")}</button>'
    skip = '<button type="button" style="flex: none; min-width: 64px; min-height: 56px; padding: 0 10px; border: 0; background: none; font-size: 16px; font-weight: 600">Skip</button>'
    if large:
        bottom = f'<div style="flex: none; padding: 8px 16px 10px; border-top: 1px solid {LINE}">{primary("Complete &amp; Next")}<div style="display: flex; justify-content: space-between">{prev}{skip}</div></div>'
        body = f'<main style="{MAIN}">{top}<div style="flex: none; padding: 16px 20px; display: flex; flex-direction: column; gap: 14px">{detail}</div></main>{bottom}'
    else:
        bottom = f'<div style="flex: none; padding: 10px 20px 18px 8px; border-top: 1px solid {LINE}; display: flex; align-items: center; gap: 4px">{prev}{skip}<div style="flex: 1; padding-left: 8px">{primary("Complete &amp; Next")}</div></div>'
        body = f'{top}<main style="{MAIN}; padding: 16px 20px 12px; gap: 14px">{detail}</main>{bottom}'
    page(file, 'Guided exercise', body, state='state = { time: 0, playing: true };', methods=LOOP, logic=loop_vals('romanian-deadlift', RDL_ALT), fig=True, h=h, **k)

def plan(file='Plan.dc.html', **k):
    phases = [('Foundation', '3–30 August', 'Two sets each, comfortable weights', 'Finished'), ('Pause', '31 August – 4 October', 'Never counted as missed', 'Finished'), ('Strength building', '5 October – 1 November', 'First seven days lighter, then full sets', 'Week 2 of 4'), ('Progressive overload', '2–29 November', 'Same exercises, more weight when it feels easy', '')]
    def item(name, dates, what, state):
        now = state.startswith('Week'); past = state == 'Finished'
        dot = mark('Paused') if name == 'Pause' else mark('Completed') if past else f'<span style="display: block; box-sizing: border-box; width: 18px; height: 18px; border-radius: 9px; border: {"6px" if now else "2px"} solid {DEEP}; background: #FFFFFF"></span>'
        return f'<li {"aria-current=" + chr(34) + "step" + chr(34) if now else ""} style="display: flex; gap: 12px; padding: {"12px 14px" if now else "7px 14px"}; border-radius: 20px; background: {LAV if now else "none"}"><span aria-hidden="true" style="flex: none; padding-top: 3px">{dot}</span><span style="flex: 1; min-width: 0"><span style="display: flex; flex-wrap: wrap; justify-content: space-between; gap: 0 10px"><strong style="font-weight: 700">{name}</strong><span style="font-size: 14px; font-weight: {700 if now else 500}; color: {INK if now else MUTE}">{state}</span></span><span style="display: block; font-size: 14px; color: {MUTE}">{dates}</span>' + (f'<span style="display: block; font-size: 14px">{what}</span>' if not past else '') + '</span></li>'
    def card(bg, n, name, sub): return f'<button type="button" style="flex: none; display: flex; align-items: center; gap: 14px; min-height: 76px; padding: 10px 16px; border: 0; border-radius: 22px; background: {bg}; text-align: left; font-size: 16px"><span aria-hidden="true" style="flex: none; min-width: 26px; font-size: 34px; line-height: 1; font-weight: 800; letter-spacing: -0.04em">{n}</span><span style="flex: 1; min-width: 0"><strong style="display: block; font-weight: 700">{name}</strong><span style="font-size: 14px">{sub}</span></span><span style="display: flex">{ic("next", 20)}</span></button>'
    page(file, 'Plan', header('Plan', 'Three workouts a week, on any days') + f"""
<main style="{MAIN}; padding: 16px 20px 14px; gap: 10px">
<h2 style="{H2}">Your workouts</h2>
{card(PEACH, 1, 'Chest, biceps and triceps', '5 strength, 1 core, incline walking')}
{card(MINT, 2, 'Legs and glutes', '5 strength, 1 core, cycling')}
{card(LAV, 3, 'Back and shoulders', '5 strength, 1 core, elliptical')}
<h2 style="{H2}; padding-top: 10px">Your programme</h2>
<ol style="flex: none; margin: 0 -8px; padding: 0; list-style: none; display: flex; flex-direction: column; gap: 2px">{''.join(item(*x) for x in phases)}</ol>
</main>""" + nav('plan'), **k)

pts = [(9, 35, '12 Aug'), (16, 40, '19 Aug'), (23, 45, '26 Aug'), (65, 40, '7 Oct')]
X = lambda d: 34 + (d - 9) / 56 * 268
Y = lambda k: 92 - (k - 30) / 20 * 74
def chart():
    tx = lambda x, y, t, a='middle', c=MUTE, wt=500: f'<text x="{x:.0f}" y="{y:.0f}" text-anchor="{a}" font-size="12" font-weight="{wt}" fill="{c}">{t}</text>'
    return f'<svg viewBox="0 0 330 118" width="100%" role="img" aria-label="Leg press weight. 12 August 35 kg, 19 August 40 kg, 26 August 45 kg, 7 October 40 kg." style="flex: none; display: block"><rect x="{X(28):.0f}" y="10" width="{X(63)-X(28):.0f}" height="82" rx="8" fill="#F1EDF5"></rect>' + ''.join(f'<line x1="30" x2="322" y1="{Y(k):.0f}" y2="{Y(k):.0f}" stroke="{LINE}"></line>' + tx(22, Y(k) + 4, k, 'end') for k in (30, 40, 50)) + tx((X(28) + X(63)) / 2, 78, 'Paused') + f'<polyline points="{" ".join(f"{X(d):.0f},{Y(k):.0f}" for d, k, _ in pts[:3])}" fill="none" stroke="{DEEP}" stroke-width="2"></polyline>' + ''.join(f'<circle cx="{X(d):.0f}" cy="{Y(k):.0f}" r="5" fill="{DEEP}" stroke="#FFFFFF" stroke-width="2"><title>{t}: {k} kg</title></circle>' for d, k, t in pts) + tx(X(23), Y(45) - 10, '45 kg', c=INK, wt=700) + tx(X(65), Y(40) - 10, '40 kg', c=INK, wt=700) + tx(X(9), 112, '12 Aug') + tx(X(23), 112, '26 Aug') + tx(X(65), 112, '7 Oct') + '</svg>'
arrow = lambda i, n: f'<button type="button" aria-label="{n}" style="display: flex; align-items: center; justify-content: center; width: 48px; height: 48px; border: 0; background: none">{ic(i, 20)}</button>'
def progress(file='Progress.dc.html', **k):
    kinds = {**{n: 'Paused' for n in range(1, 5)}, 5: 'Completed', 7: 'Completed', 9: 'Partial', 12: 'Completed'}
    cells = ''.join(f'<span aria-hidden="true" style="text-align: center; font-size: 13.0px; color: {MUTE}">{d[0]}</span>' for d in DAYS) + '<span></span>' * 3 + ''.join(day(n, DAYS[(n + 2) % 7], kinds.get(n, ''), n == 14, False, False) for n in range(1, 32))
    sample = lambda css, icon: f'<span aria-hidden="true" style="box-sizing: border-box; width: 22px; height: 22px; border-radius: 11px; display: flex; align-items: center; justify-content: center; {css}">{icon}</span>'
    half = f'<svg width="12" height="12" viewBox="0 0 18 18"><circle cx="9" cy="9" r="7.5" fill="none" stroke="{DEEP}" stroke-width="3"></circle><path d="M9 1.5a7.5 7.5 0 0 0 0 15z" fill="{DEEP}"></path></svg>'
    bars = f'<span style="display: flex; background: #F6F3F9; border-radius: 4px">{ic("pause", 12, 3.5)}</span>'
    key = ''.join(f'<span style="display: flex; align-items: center; gap: 5px">{sample(css, icon)}{t}</span>' for t, css, icon in [('Completed', CELL['Completed'], ic('check', 14, 3.5)), ('Partial', CELL['Partial'], half), ('Paused', CELL['Paused'], bars), ('Today', f'border: 2px dashed {DEEP}', '')])
    stat = lambda bg, big_, small: f'<div style="flex: 1; min-width: 130px; background: {bg}; border-radius: 22px; padding: 10px 16px"><span style="display: block; font-size: 32px; line-height: 1.1; font-weight: 800; letter-spacing: -0.03em">{big_}</span>{small}</div>'
    page(file, 'Progress', header('Progress', 'Strength building, week 2 of 4') + f"""
<main style="{MAIN}; padding: 14px 20px 12px">
<div style="flex: none; display: flex; flex-wrap: wrap; gap: 10px">{stat(PEACH, '14', 'workout days')}{stat(MINT, '1 of 3', 'this week')}</div>
<div style="flex: none; display: flex; align-items: center; justify-content: space-between; margin: 6px -12px 0 0"><h2 style="{H2}">October</h2><div style="display: flex">{arrow('back', 'Previous month')}{arrow('next', 'Next month')}</div></div>
<div style="flex: none; display: grid; grid-template-columns: repeat(7, minmax(0, 1fr)); margin: 0 -13px; row-gap: 1px">{cells}</div>
<div style="flex: none; display: flex; flex-wrap: wrap; gap: 8px 10px; padding: 10px 0 0; font-size: 14px; color: {MUTE}">{key}</div>
<div style="flex: none; display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; border-top: 1px solid {LINE}; margin-top: 12px; padding-top: 4px"><h2 style="{H2}">Weights</h2><button type="button" style="display: flex; align-items: center; gap: 4px; min-height: 48px; border: 0; background: none; padding: 0; font-size: 16px; font-weight: 600">Leg press{ic('next', 18)}</button></div>
<p style="flex: none; margin: 0 0 4px; font-size: 14px; color: {MUTE}">Load shown on the machine, in kg</p>{chart()}
</main>""" + nav('progress'), **k)

def radio(on, t, s): return f'<button type="button" role="radio" aria-checked="{"true" if on else "false"}" style="display: flex; align-items: center; gap: 14px; min-height: 64px; padding: 8px 14px; border: 2px solid {DEEP if on else "transparent"}; border-radius: 18px; background: {"#FFFFFF" if on else "transparent"}; text-align: left; font-size: 16px"><span aria-hidden="true" style="box-sizing: border-box; width: 22px; height: 22px; border-radius: 11px; border: {"7px" if on else "2px"} solid {DEEP}; background: #FFFFFF; flex: none"></span><span><strong style="font-weight: 600">{t}</strong><span style="display: block; font-size: 14px; color: {MUTE}">{s}</span></span></button>'
def setrow(t, v): return f'<button type="button" style="display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; min-height: 50px; padding: 4px 0; border: 0; border-top: 1px solid {LINE}; background: none; font-size: 16px; text-align: left"><span>{t}</span><span style="display: flex; align-items: center; gap: 6px; font-weight: 600">{v}{ic("next", 18)}</span></button>'
def settings(file='Settings.dc.html', **k):
    half = lambda t: f'<button type="button" style="flex: 1; min-height: 48px; padding: 4px 16px; border: 2px solid {DEEP}; border-radius: 16px; background: #FFFFFF; font-size: 16px; font-weight: 600">{t}</button>'
    page(file, 'Settings', header('Settings', 'Changes save straight away') + f"""
<main style="{MAIN}; padding: 16px 20px 14px; gap: 18px">
<section role="radiogroup" aria-label="What to record" style="flex: none; background: {LAV}; border-radius: 26px; padding: 14px 10px 10px; display: flex; flex-direction: column; gap: 4px"><h2 style="{H2}; padding: 0 8px 4px">What to record</h2>{radio(False, 'Completion only', 'One tap per exercise')}{radio(True, 'Completion and weight', 'Adding a weight is always optional')}</section>
<section style="flex: none; display: flex; flex-direction: column"><h2 style="{H2}; padding-bottom: 6px">Your programme</h2>{setrow('Started', 'Mon 3 Aug')}{setrow('Pause', '31 Aug – 4 Oct')}{setrow('Resumed', 'Mon 5 Oct')}{setrow('Strength building from', 'Mon 5 Oct')}
<p style="margin: 0; padding: 10px 0 0; border-top: 1px solid {LINE}; font-size: 15px; color: {MUTE}">Changing a date moves the weeks ahead. Workouts you’ve logged keep the sets and reps you had.</p>{textbutton('Start a new programme')}</section>
<section style="flex: none; background: {PEACH}; border-radius: 26px; padding: 14px 18px 16px"><h2 style="{H2}; padding-bottom: 4px">Your data stays on this phone</h2><p style="margin: 0 0 12px">Removing Forme or changing phones erases it, so export a file now and then. Anyone who has the file can read it.</p><div style="display: flex; flex-wrap: wrap; gap: 10px">{half('Export')}{half('Import')}</div></section>
</main>""" + nav('settings'), **k)

# ---------------- Animation pilots ----------------
def pilot(file, ex, title, alt, sub, cues, box_h):
    page(file, title, f"""<div style="padding: 28px 32px 16px; display: flex; align-items: baseline; justify-content: space-between; gap: 16px"><h1 style="margin: 0; font-size: 28px; font-weight: 800; letter-spacing: -0.02em">{title}</h1><span style="color: {MUTE}">{sub}</span></div>
<div style="margin: 0 32px; background: {LAV}; border-radius: 28px; padding: 12px 16px">{MOVING.replace("HEIGHT", str(box_h))}</div>
<div style="padding: 14px 32px 0; display: flex; align-items: center; gap: 12px">{ctl('toggle', '{{ playLabel }}', PLAYPAUSE, LAV)}{ctl('replay', 'Replay', ic('replay'), LAV)}<label style="flex: 1; display: flex; flex-direction: column; font-size: 14px; color: {MUTE}">Drag to check any position<input type="range" min="0" max="5" step="0.02" value="{{{{ time }}}}" onInput="{{{{ seek }}}}" onChange="{{{{ seek }}}}" style="width: 100%; height: 28px; margin: 0; accent-color: {DEEP}"></label><span aria-hidden="true" style="width: 74px; text-align: right; font-weight: 600">{{{{ phase }}}}</span></div>
<ul style="margin: 0; padding: 14px 32px 0 52px; display: flex; flex-direction: column; gap: 6px">{''.join(f'<li>{c}</li>' for c in cues)}</ul>""",
    state='state = { time: 0, playing: true };', methods=LOOP, logic=loop_vals(ex, alt, ', time: this.state.time, seek: (e) => this.setState({ time: Math.min(4.99, Number(e.target.value)), playing: false })'), fig=True, w=640, h=790)

screens = {'Today': today, 'TodayPast': past, 'TodayPaused': paused, 'Checklist': checklist, 'Guided': guided, 'Plan': plan, 'Progress': progress, 'Settings': settings}
for old in OUT.glob('*.dc.html'): old.unlink()
today(); past(); paused(); checklist(); guided(); guided('GuidedNoWeight.dc.html', weight=False); plan(); progress(h=930); settings(h=930)
guided('GuidedSmall.dc.html', w=360, h=640); guided('GuidedLargeText.dc.html', w=360, h=800, scale=2); today('TodaySmall.dc.html', w=360, h=640); today('TodayLargeText.dc.html', w=360, h=800, scale=2)
pilot('PilotDeadlift.dc.html', 'romanian-deadlift', 'Dumbbell Romanian deadlift', RDL_ALT, 'Free weight', ['Hips travel back while the knees stay softly bent', 'Back flat, head in line with it', 'Straight wrists, firm grip, and weights close to the legs', 'Whole foot on the floor (green line)', 'The depth shown is an example. Go only as low as your back stays flat'], 420)
pilot('PilotLegPress.dc.html', 'leg-press', 'Leg press', LEG_ALT, '45-degree sled', ['Heel to toe stays on the plate (green line)', 'Back and hips stay on the pad (green line)', 'Knees stay slightly bent at the top, never locked', 'The orange safety stop sits just below the lowest position', 'The depth shown is an example. Stop before your hips lift'], 420)
for name, make in screens.items():
    make(f'{name}-small.dc.html', w=360, h=640, extra=True); make(f'{name}-large.dc.html', w=360, h=640, scale=2, extra=True)

boards, order = {}, []
def put(f, t, x, y, w=390, h=844, live=False):
    boards[f + '.dc.html'] = {'x': x, 'y': y, 'w': w, 'h': h, 'title': t, **({'is_interactive': True} if live else {})}; order.append(f + '.dc.html')
for i, (f, t, h) in enumerate([('Main', 'Today', 844), ('Checklist', 'Workout checklist', 844), ('Guided', 'Guided exercise, weight tracking on', 844), ('Plan', 'Plan', 844), ('Progress', 'Progress', 930), ('Settings', 'Settings', 930)]): put(f, t, i * 470, 0, h=h, live=True)
R2, R3 = 1350, 2610
put('PilotDeadlift', 'Pilot 1 · Dumbbell Romanian deadlift', 0, R2, 640, 790, True); put('PilotLegPress', 'Pilot 2 · 45-degree leg press', 720, R2, 640, 790, True)
for i, (f, t, live) in enumerate([('GuidedNoWeight', 'Guided, weight tracking off', True), ('TodayPast', 'Another date selected', True), ('TodayPaused', 'During the pause', True)]): put(f, t, 1440 + i * 470, R2, live=live)
for i, (f, t, h) in enumerate([('TodaySmall', 'Small phone · Today', 640), ('GuidedSmall', 'Small phone · Guided', 640), ('TodayLargeText', '200% text · Today', 800), ('GuidedLargeText', '200% text · Guided', 800)]): put(f, t, i * 440, R3, 360, h, True)
T = lambda x, y, t, w: {'x': x, 'y': y, 'text': t, 'kind': 'title1', 'maxW': w, 'w': 240}
(OUT / 'canvas.json').write_text(json.dumps({'v': 3, 'attachments': {}, 'noteOrder': ['a', 'p', 'b', 's'], 'createdOnFiles': {'v': 1, 'at': '2026-12-31T18:40:00Z'}, 'title': 'Forme design proposals', 'launch': {'view': 'canvas'}, 'pages': [], 'boards': boards, 'order': order, 'notes': {'a': T(0, -240, 'Soft daylight', 2700), 'p': T(0, R2 - 240, 'Animation pilots', 1360), 'b': T(1440, R2 - 240, 'Other states', 1330), 's': T(0, R3 - 240, 'Small phones and large text', 1680)}, 'designSystems': []}, indent=2, sort_keys=True, ensure_ascii=False) + '\n')
