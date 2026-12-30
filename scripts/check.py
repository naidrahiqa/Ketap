"""Offline specification check only. Port these vectors to Rust tests."""
import json
import re
from pathlib import Path
root = Path(__file__).resolve().parents[1]

def reference(case):
    lo, hi = case["range"]
    if hi <= lo:
        return "InvalidRange"
    sums, ends = {}, {}
    for app, start, end, dur, grain in sorted(set(map(tuple, case["rows"]))):
        if grain != case["grain"] or app not in case["allowed"]:
            continue
        if start >= end:
            return "InvalidRange"
        if end <= lo or start >= hi:
            continue
        if start < lo or end > hi:
            return "InvalidRange"
        if dur < 0:
            return "InvalidDuration"
        if start < ends.get(app, lo):
            return "Conflict"
        ends[app] = end
        sums[app] = sums.get(app, 0) + dur
    if sum(sums.values()) > 2**63 - 1:
        return "Overflow"
    return sorted([[a,d] for a,d in sums.items() if d],key=lambda x:(-x[1],x[0])) or "Empty"

cases = json.loads((root/"fixtures/cases.json").read_text())
for case in cases:
    actual = reference(case)
    if actual != case["expected"]:
        raise ValueError((case["name"], actual))
for link in re.findall(r'\]\(([^)]+)\)',(root/"README.md").read_text()):
    if not link.startswith("http") and not (root/link).is_file():
        raise FileNotFoundError(link)
for n in range(1,11):
    key = f"R{n:02d}"
    for doc in ("PRD.md","docs/ACCEPTANCE.md","docs/BACKLOG.md"):
        if key not in (root/doc).read_text():
            raise ValueError((doc,key))
print(len(cases),"vectors OK, README links OK, R01-R10 mapped")
