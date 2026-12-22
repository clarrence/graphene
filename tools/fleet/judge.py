# Each screenshot goes to a Qwen vision model on the Shard; a Qwen text model then sums up each scenario. Local models only.
import sys, os, json, base64, subprocess, urllib.request, glob, tempfile
OUT = sys.argv[1]; ONLY = sys.argv[2:] ; URL = "http://192.168.0.86:11434/api/generate"
Q = ("This is one frame from a TV launcher shown at 1920x1080, seen from a sofa. Answer ONLY with JSON, keys: "
     "\"sees\" (one plain sentence: what is on screen, including any words you can read), "
     "\"text_on_text\" (true if any words overlap other words), \"cut_off\" (true if words or a main shape are cut by the screen edge), "
     "\"blank\" (true if the screen is all black or empty), \"system_dialog\" (true if an Android system box such as 'isn't responding' is showing), "
     "\"odd\" (short note of anything that looks broken, or \"\").")
def ask(model, prompt, img=None, fmt="json"):
    body = {"model": model, "prompt": prompt, "stream": False, "think": False, "options": {"temperature": 0, "num_predict": 2500}}
    if fmt: body["format"] = fmt
    if img: body["images"] = [img]
    r = urllib.request.urlopen(urllib.request.Request(URL, json.dumps(body).encode(), {"Content-Type": "application/json"}), timeout=300)
    return json.load(r)["response"]
for d in sorted(glob.glob(os.path.join(OUT, "*/"))):
    name = os.path.basename(d.rstrip("/"))
    if ONLY and name not in ONLY: continue
    if not os.path.exists(d + "result.json"): continue
    res = json.load(open(d + "result.json")); verdicts = []
    for s in res["shots"]:
        tmp = tempfile.mktemp(suffix=".jpg"); subprocess.run(["sips", "-Z", "1280", "-s", "format", "jpeg", d + s["shot"], "--out", tmp], capture_output=True)
        b64 = base64.b64encode(open(tmp, "rb").read()).decode(); v = {"error": "no answer in 4 tries"}
        for attempt in range(4):
            try:
                a = ask("qwen3-vl:8b", Q, b64, fmt="json" if attempt % 2 == 0 else None); a = a[a.find("{"): a.rfind("}") + 1]
                v = json.loads(a); break
            except Exception as e: pass
        v["shot"] = s["shot"]; v["focus"] = s["focus"]; verdicts.append(v); os.remove(tmp)
    res["verdicts"] = verdicts
    try: res["summary"] = ask("qwen3.5:9b", "A tester pressed keys on a TV launcher called gra-phene and a vision model described each screenshot. Scenario: " + name + ". Facts: crashes=" + str(res["crashes"]) + ", frame times=" + json.dumps(res["frames"]) + ". Screens in order: " + json.dumps([x for x in verdicts if "error" not in x]) + " Run valid: " + str(res.get("valid")) + "\nIn at most 3 short plain sentences say what happened and list only real faults a person would notice. If a system dialog or a blank screen appears, say the run is not valid. Do not invent.", fmt=None).strip()
    except Exception as e: res["summary"] = "summary failed: " + str(e)[:80]
    json.dump(res, open(d + "judged.json", "w"), indent=1)
    flags = [v["shot"] for v in verdicts if v.get("text_on_text") or v.get("cut_off") or v.get("blank") or v.get("system_dialog") or v.get("odd")]
    print(name, "| flagged:", len(flags), "of", len(verdicts), "|", res["summary"][:300].replace("\n", " "), flush=True)
