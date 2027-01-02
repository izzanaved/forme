import re, subprocess, sys, time, statistics, sqlite3, os, datetime
import xml.etree.ElementTree as ET
app = main = ""
def adb(*args, check=True):
    done = subprocess.run(["adb", *args], capture_output=True, text=True, timeout=120)
    if check and done.returncode:
        sys.exit(f"adb {' '.join(args)}: {done.stdout}{done.stderr}")
    return done.stdout


def shell(command, check=True):
    return adb("shell", command, check=check)


def nodes():
    shell("rm -f /sdcard/ui.xml; uiautomator dump /sdcard/ui.xml", check=False)
    text = shell("cat /sdcard/ui.xml", check=False)
    try:
        return list(ET.fromstring(text).iter("node"))
    except ET.ParseError:
        return []


def words(node):
    return node.get("text") or node.get("content-desc") or ""


def find(text, seconds=40):
    end = time.time() + seconds
    seen = []
    while time.time() < end:
        seen = nodes()
        for node in seen:
            if text in words(node):
                return node
        time.sleep(0.5)
    sys.exit(f"FAILED: never saw {text!r}. On screen: {[words(n) for n in seen if words(n)]}")


def tap(text, then):
    """Taps, then waits for what should appear. A freshly started emulator can lose a tap, so it tries again."""
    for _ in range(4):
        time.sleep(0.6)  # the guided screen ignores taps in its first moments
        left, top, right, bottom = map(int, re.findall(r"\d+", find(text).get("bounds")))
        shell(f"input tap {(left + right) // 2} {(top + bottom) // 2}")
        end = time.time() + 10
        while time.time() < end:
            if any(then in words(node) for node in nodes()):
                return
    find(then, 0.1)


def launch():
    shell(f"am start -W -a android.intent.action.main -c android.intent.category.LAUNCHER -n {main}")


def pid():
    return shell(f"pidof {app}", check=False).strip()


def passed(what):
    print("passed:", what, flush=True)



def pct(out, key):
    m = re.search(key + r":\s*([\d.]+)", out); return m.group(1) if m else "?"
def frames(label, run):
    shell(f"dumpsys gfxinfo {app} reset"); run()
    o = shell(f"dumpsys gfxinfo {app}")
    j = re.search(r"Janky frames: (\d+) \(([\d.]+)%\)", o)
    print(f"RESULT {variant} {label}: frames={pct(o,'Total frames rendered')} janky={j.group(2) if j else '?'}% p50={pct(o,'50th percentile')} p90={pct(o,'90th percentile')} p95={pct(o,'95th percentile')} p99={pct(o,'99th percentile')} ms", flush=True)
def centre(text):
    a,b,c,d = map(int, re.findall(r"\d+", find(text).get("bounds"))); return (a+c)//2,(b+d)//2
def start(n=12):
    times=[]
    for _ in range(n):
        shell(f"am force-stop {app}"); time.sleep(.7)
        out = shell(f"am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n {main}")
        times.append(int(re.search(r"TotalTime: (\d+)", out).group(1))); time.sleep(.5)
    times = times[2:]
    print(f"RESULT {variant} cold start: median={statistics.median(times)} min={min(times)} max={max(times)} ms", flush=True)
def seed(n):
    shell(f"am force-stop {app}"); d=f"/data/data/{app}/databases"
    for f in ("forme.db","forme.db-wal","forme.db-shm"):
        if os.path.exists(f): os.remove(f)
        adb("pull", f"{d}/{f}", f, check=False)
    c=sqlite3.connect("forme.db"); c.execute("pragma wal_checkpoint(truncate)")
    rows=c.execute("select * from session_exercise where sessionId=(select min(id) from session)").fetchall()
    cols=[r[1] for r in c.execute("pragma table_info(session_exercise)")]
    scol=[r[1] for r in c.execute("pragma table_info(session)")]; s=c.execute("select * from session limit 1").fetchone()
    for i in range(n):
        v=dict(zip(scol,s)); v["id"]=1000+i; v["date"]=(datetime.date(2024,1,1)+datetime.timedelta(days=2*i)); v["date"]=v["date"].isoformat() if isinstance(s[scol.index("date")],str) else (v["date"]-datetime.date(1970,1,1)).days
        c.execute(f"insert into session({','.join(v)}) values({','.join('?'*len(v))})", list(v.values()))
        for r in rows:
            e=dict(zip(cols,r)); e["sessionId"]=1000+i
            if "id" in e: del e["id"]
            c.execute(f"insert into session_exercise({','.join(e)}) values({','.join('?'*len(e))})", list(e.values()))
    c.commit(); c.execute("pragma journal_mode=delete"); c.close()
    shell(f"rm -f {d}/forme.db-wal {d}/forme.db-shm"); adb("push","forme.db",f"{d}/forme.db")
    shell(f"chown $(stat -c %u:%g {d}) {d}/forme.db; restorecon -R {d}; chmod 660 {d}/forme.db")
adb("root"); time.sleep(3); adb("wait-for-device")
for variant, apk in (("debug", sys.argv[1]), ("optimized", sys.argv[2])):
    app = "io.github.izzanaved.forme" + (".debug" if variant=="debug" else ""); main = app + "/io.github.izzanaved.forme.MainActivity"
    adb("uninstall", app, check=False); adb("install", apk); launch(); find("Start Day 1"); start()
    launch(); tap("Legs and glutes", "Start Day 2"); tap("Start Day 2", "Continue: ")
    shell("input keyevent KEYCODE_BACK"); x,y = centre("Continue Day 2")
    def nav():
        for _ in range(10):
            shell(f"input tap {x} {y}"); time.sleep(1.1); shell("input keyevent KEYCODE_BACK"); time.sleep(1.1)
    nav(); frames("open and back x10", nav)
    tap("Plan", "Your workouts")
    a=centre("Today"); b=centre("Settings"); p=centre("Plan")
    def tabs():
        for _ in range(5):
            for q in (a,p,b): shell(f"input tap {q[0]} {q[1]}"); time.sleep(.9)
    tabs(); frames("tabs x15", tabs); shell(f"input tap {a[0]} {a[1]}"); time.sleep(1)
    tap("Continue Day 2", "Leg press"); tap("Leg press", "2 of 9")
    time.sleep(2); frames("leg press animation 10 s", lambda: time.sleep(10))
    def types(): print(f"RESULT {variant} memory: " + re.search(r"TOTAL PSS:\s+(\d+)", shell(f"dumpsys meminfo {app}")).group(1) + " KB", flush=True)
    types()
    seed(450); launch(); find("Continue Day 2"); start()
    print(f"       (above: with 450 extra sessions, about three years)", flush=True)
    launch(); find("Continue Day 2"); nav(); frames("open and back x10, three years of history", nav)
    adb("uninstall", app)
