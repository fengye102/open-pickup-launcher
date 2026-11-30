
import yaml
for f in [".github/workflows/build.yml", ".github/workflows/smoke.yml"]:
    with open(f, encoding="utf-8") as fh:
        doc = yaml.safe_load(fh)
    print(f)
    print("  jobs:", list(doc["jobs"]))
    trig = doc.get(True) or doc.get("on")
    print("  triggers:", list(trig) if isinstance(trig, dict) else trig)
    for name, job in doc["jobs"].items():
        print("  steps:", len(job["steps"]))
