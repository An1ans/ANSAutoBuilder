"""Remaps SRG identifiers (func_*, field_*) in src/main/java/ to MCP names
using the fields.csv and methods.csv already cached by Gradle/RetroFuturaGradle.
Usage:
    python remap_srg_to_mcp.py
"""
from pathlib import Path
import csv, os, re, sys

PROJECT_ROOT = Path(__file__).resolve().parent
SRC_DIR = PROJECT_ROOT / "src" / "main" / "java"
GRADLE_CACHE = Path(os.environ.get("GRADLE_USER_HOME", str(Path.home() / ".gradle"))) / "caches"

def find_csv_pair():
    # Prefer mcp_stable / 1.7.10 mappings inside Gradle cache
    candidates = []
    for p in GRADLE_CACHE.rglob("fields.csv"):
        m = p.with_name("methods.csv")
        if m.is_file():
            score = 0
            s = str(p).lower()
            if "stable" in s: score += 4
            if "12" in s: score += 2
            if "1.7.10" in s: score += 2
            if "retro_futura_gradle" in s or "mcp" in s: score += 1
            candidates.append((score, p, m))
    if not candidates:
        # Also check inside extracted mapping zips in cache
        import zipfile
        for zpath in GRADLE_CACHE.rglob("*mcp*.zip"):
            if "stable" in zpath.name.lower() or "12" in zpath.name.lower() or "1.7.10" in zpath.name.lower():
                try:
                    with zipfile.ZipFile(zpath) as zf:
                        names = set(zf.namelist())
                        if "fields.csv" in names and "methods.csv" in names:
                            out = PROJECT_ROOT / ".mcp_cache"
                            out.mkdir(exist_ok=True)
                            zf.extract("fields.csv", out)
                            zf.extract("methods.csv", out)
                            return out / "fields.csv", out / "methods.csv"
                except Exception:
                    pass
        return None, None
    candidates.sort(key=lambda x: -x[0])
    return candidates[0][1], candidates[0][2]

def load_map(csv_path, mapping):
    with open(csv_path, "r", encoding="utf-8", errors="ignore", newline="") as f:
        reader = csv.reader(f)
        header = next(reader, None)
        for row in reader:
            if len(row) >= 2 and row[0].startswith(("func_", "field_")):
                mapping[row[0].strip()] = row[1].strip()

def main():
    if not SRC_DIR.is_dir():
        print(f"ERROR: {SRC_DIR} not found")
        sys.exit(1)

    fields_csv, methods_csv = find_csv_pair()
    if not fields_csv:
        print(f"ERROR: Could not find fields.csv/methods.csv in {GRADLE_CACHE}")
        print("Run '.\\gradlew.bat setupDecompWorkspace' or '.\\gradlew.bat compilePatchedMcJava' first.")
        sys.exit(1)

    print(f"Using mappings:\n  {fields_csv}\n  {methods_csv}")
    mapping = {}
    load_map(fields_csv, mapping)
    load_map(methods_csv, mapping)
    print(f"Loaded {len(mapping)} SRG -> MCP entries.")

    pat = re.compile(r"\b((?:func|field)_\d+_[a-zA-Z0-9_]+)\b")
    files_changed = 0
    total_replaced = 0
    missing = set()

    for jf in sorted(SRC_DIR.rglob("*.java")):
        text = jf.read_text(encoding="utf-8")
        replaced_here = 0

        def repl(m):
            nonlocal replaced_here
            sym = m.group(1)
            if sym in mapping:
                replaced_here += 1
                return mapping[sym]
            missing.add(sym)
            return sym

        new_text = pat.sub(repl, text)
        if replaced_here > 0 and new_text != text:
            jf.write_text(new_text, encoding="utf-8")
            files_changed += 1
            total_replaced += replaced_here

    print(f"DONE: remapped {total_replaced} occurrences across {files_changed} files.")
    if missing:
        print(f"Unmapped ({len(missing)}): {sorted(missing)[:20]}")

if __name__ == "__main__":
    main()
