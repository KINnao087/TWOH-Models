"""Prepare verified player weights, or exercise the Java decoder without Minecraft."""
import argparse
import hashlib
from pathlib import Path
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parent
WORK = ROOT / "work"
PACKAGE = ROOT / "models" / "TWOH-models-beta1.0.zip"
ENTRY = "com.inza.twoh.command.agent.local."


def extract():
    hashes = {}
    for line in (PACKAGE.parent / "SHA256SUMS").read_text("utf8").splitlines():
        value, name = line.split()
        hashes[name] = value
    if hashlib.sha256(PACKAGE.read_bytes()).hexdigest() != hashes.pop(PACKAGE.name):
        raise ValueError("Model ZIP checksum mismatch")
    output = WORK / "models"
    output.mkdir(exist_ok=True, parents=True)
    with zipfile.ZipFile(PACKAGE) as z:
        if sorted(z.namelist()) != sorted(hashes):
            raise ValueError("Unexpected ZIP contents")
        for name, expected in hashes.items():
            data = z.read(name)
            if hashlib.sha256(data).hexdigest() != expected:
                raise ValueError("Checksum mismatch: " + name)
            p = output / name
            if p.exists() and p.read_bytes() != data:
                raise FileExistsError(f"Not overwriting custom weights: {p}")
            if not p.exists():
                p.write_bytes(data)
    print(f"Verified {len(hashes)} inference files: {output}", flush=True)
    return output


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=["extract", "try", "test"])
    parser.add_argument("--models", type=Path, help="Use an existing directory of candidate .bin files")
    args = parser.parse_args()
    if args.action == "extract" and args.models:
        parser.error("extract writes only to work/models")
    models = args.models.resolve() if args.models else extract()
    if args.action == "extract":
        return
    classes = WORK / "classes"
    classes.mkdir(exist_ok=True, parents=True)
    sources = sorted(p.relative_to(ROOT).as_posix() for p in (ROOT / "decoder/src").rglob("*.java"))
    (WORK / "sources.txt").write_text("\n".join(sources) + "\n", encoding="ascii")
    subprocess.run(["javac", "-encoding", "UTF-8", "-d", str(classes), "@work/sources.txt"],
                   cwd=ROOT, check=True)
    java = ["java", "-cp", str(classes)]
    if args.action == "try":
        subprocess.run(java + [ENTRY + "TrySentence", str(models)], cwd=ROOT, check=True)
    else:
        output = WORK / "predictions.tsv"
        subprocess.run(java + [ENTRY + "EvaluateExpansion", str(models), "decoder/cases.tsv",
                               str(output)], cwd=ROOT, check=True)
        rows = [line.split("\t") for line in output.read_text("utf8").splitlines()]
        if not rows or any(gold != got for _, gold, got in rows):
            raise SystemExit(f"Plan mismatch: see {output}")
        print(f"PASS: {len(rows)} offline plans; no game commands executed.")


if __name__ == "__main__":
    main()
