"""Convert the supplied Nightmare Altar .bbmodel into a vanilla Java block model.

The .bbmodel is a Blockbench "free" format project. Its group rotations (Y 90/180/270)
are baked into element coordinates/face directions, and UVs are converted from pixels
to the 0..16 Java model space. Vanilla 1.20.1 only accepts single-axis element angles
in {0, ±22.5, ±45}. The multi-axis talon pieces are therefore approximated with the
nearest legal single-axis rotation (hooked_fang -> upright, claw_tip -> 22.5° Z).
"""
import json
import math
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "design" / "source" / "nightmare_altar.bbmodel"
OUT = ROOT / "src" / "main" / "resources" / "assets" / "nightmare_core" / "models" / "block" / "nightmare_forge.json"


def mm(A, B):
    return [[sum(A[i][k] * B[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def mv(M, v):
    return [sum(M[i][k] * v[k] for k in range(3)) for i in range(3)]


def add(a, b):
    return [a[i] + b[i] for i in range(3)]


def sub(a, b):
    return [a[i] - b[i] for i in range(3)]


def rx(a):
    c, s = math.cos(a), math.sin(a)
    return [[1, 0, 0], [0, c, -s], [0, s, c]]


def ry(a):
    c, s = math.cos(a), math.sin(a)
    return [[c, 0, s], [0, 1, 0], [-s, 0, c]]


def rz(a):
    c, s = math.cos(a), math.sin(a)
    return [[c, -s, 0], [s, c, 0], [0, 0, 1]]


I = [[1, 0, 0], [0, 1, 0], [0, 0, 1]]
LEGAL_ANGLES = (-45.0, -22.5, 0.0, 22.5, 45.0)


def legal_angle(angle):
    """Snap to the only rotation angles vanilla 1.20.1 will deserialize."""
    return min(LEGAL_ANGLES, key=lambda v: abs(v - angle))
DIR = {"north": [0, 0, -1], "south": [0, 0, 1], "west": [-1, 0, 0],
       "east": [1, 0, 0], "up": [0, 1, 0], "down": [0, -1, 0]}
DIRV = {tuple(v): k for k, v in DIR.items()}


def is_identity(M):
    return all(abs(M[i][j] - I[i][j]) < 1e-9 for i in range(3) for j in range(3))


data = json.loads(SRC.read_text(encoding="utf-8"))
resolution = data["resolution"]
uvscale = 16.0 / resolution["width"]
groups = {g["uuid"]: g for g in data["groups"]}
elements = {e["uuid"]: e for e in data["elements"]}

assignments = {}


def visit(nodes, Rg, group_origin):
    for node in nodes:
        if isinstance(node, str):
            assignments[node] = (Rg, group_origin)
            continue
        g = groups[node["uuid"]]
        rot = g.get("rotation", [0, 0, 0])
        origin = g.get("origin", [0, 0, 0])
        if any(abs(v) > 1e-9 for v in rot):
            assert is_identity(Rg), "nested rotations unsupported"
            assert abs(rot[0]) < 1e-9 and abs(rot[2]) < 1e-9
            visit(node.get("children", []), ry(math.radians(rot[1])), origin)
        else:
            visit(node.get("children", []), Rg, group_origin)


visit(data["outliner"], I, None)
assert len(assignments) == len(elements)

out = []
rotation_count = 0
approximations = []
for e in data["elements"]:
    Rg, group_origin = assignments[e["uuid"]]
    rotated_group = group_origin is not None and not is_identity(Rg)
    corners = [[x, y, z]
               for x in (e["from"][0], e["to"][0])
               for y in (e["from"][1], e["to"][1])
               for z in (e["from"][2], e["to"][2])]
    if rotated_group:
        wc = [add(mv(Rg, sub(c, group_origin)), group_origin) for c in corners]
        mn = [min(c[i] for c in wc) for i in range(3)]
        mx = [max(c[i] for c in wc) for i in range(3)]
        origin0 = e.get("origin", [0, 0, 0])
        pivot = add(mv(Rg, sub(origin0, group_origin)), group_origin)
        faces = {}
        for fn, f in e["faces"].items():
            nd = tuple(round(x) for x in mv(Rg, DIR[fn]))
            faces[DIRV[nd]] = {"uv": [round(v * uvscale, 6) for v in f["uv"]], "texture": "#0"}
    else:
        mn, mx = list(e["from"]), list(e["to"])
        pivot = e.get("origin", [0, 0, 0])
        faces = {fn: {"uv": [round(v * uvscale, 6) for v in f["uv"]], "texture": "#0"}
                 for fn, f in e["faces"].items()}

    own = e.get("rotation") or [0, 0, 0]
    rot = None
    z_angle = legal_angle(own[2])
    if abs(z_angle) > 1e-9:
        if rotated_group:
            v = mv(Rg, [0, 0, 1])
            idx = max(range(3), key=lambda i: abs(v[i]))
            axis = "xyz"[idx]
            angle = z_angle * (1 if v[idx] > 0 else -1)
        else:
            axis, angle = "z", z_angle
        rot = {"angle": angle, "axis": axis,
               "origin": [round(pivot[0] + 8, 4), round(pivot[1], 4), round(pivot[2] + 8, 4)]}
        rotation_count += 1
    if abs(own[0]) > 1e-9 or abs(own[2] - z_angle) > 1e-9:
        approximations.append((e["name"], own, rot))

    el = {"name": e["name"],
          "from": [round(mn[0] + 8, 4), round(mn[1], 4), round(mn[2] + 8, 4)],
          "to": [round(mx[0] + 8, 4), round(mx[1], 4), round(mx[2] + 8, 4)]}
    if rot:
        el["rotation"] = rot
    el["faces"] = faces
    out.append(el)

# Check actual extents including rotations.
lo = [1e9] * 3
hi = [-1e9] * 3
for e in out:
    cs = [[x, y, z]
          for x in (e["from"][0], e["to"][0])
          for y in (e["from"][1], e["to"][1])
          for z in (e["from"][2], e["to"][2])]
    if "rotation" in e:
        r = e["rotation"]
        M = {"x": rx, "y": ry, "z": rz}[r["axis"]](math.radians(r["angle"]))
        p = r["origin"]
        cs = [add(mv(M, sub(c, p)), p) for c in cs]
    for c in cs:
        for i in range(3):
            lo[i] = min(lo[i], c[i])
            hi[i] = max(hi[i], c[i])

display = {
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
    "thirdperson_lefthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "gui": {"rotation": [30, 225, 0], "translation": [0, 0.33, 0], "scale": [0.6222, 0.6222, 0.6222]},
    "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [0.75, 0.75, 0.75]},
}
model = {
    "credit": "AutoMods 建模导出 / converted from nightmare_altar.bbmodel",
    "textures": {"0": "nightmare_core:block/nightmare_forge",
                 "particle": "nightmare_core:block/nightmare_forge"},
    "elements": out,
    "display": display,
}
OUT.write_text(json.dumps(model, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print("elements", len(out), "rotations", rotation_count)
for e in out:
    if "rotation" in e:
        print(" ", e["name"], e["rotation"])
print("geometry extents", [round(x, 3) for x in lo], [round(x, 3) for x in hi])
print("approximations", approximations)
