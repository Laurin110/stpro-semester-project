"""Optionaler Konsolentest mit Python-Standardbibliothek, ohne Zusatzpakete.

Zuerst die Java-Dateien samt GameChecks gemaess README kompilieren.
"""
import os
from pathlib import Path
import re
import shutil
import subprocess

ROOT = Path(__file__).resolve().parents[1]
java_home = os.environ.get("JAVA_HOME", "")
java = str(Path(java_home) / "bin" / "java") if java_home else shutil.which("java")
LOCATIONS = ["Wohnung", "Prater", "Supermarkt", "Apotheke",
             "FH Technikum Wien", "Donauinsel", "Westbahnhof"]
if not java:
    raise SystemExit("Java fehlt: JAVA_HOME setzen oder java im PATH bereitstellen.")


def choose_action(block):
    """Einfache Versorgungsstrategie; liefert Menueantwort und Reiseziel."""
    health, energy, hunger, thirst = map(int, re.findall(r"\] (\d+)/100", block))
    food, water, medicine = map(int, re.search(
        r"Vorrat: Nahrung (\d+) \| Wasser (\d+) \| Medizin (\d+)", block).groups())
    assert all(0 <= value <= 100 for value in (health, energy, hunger, thirst))
    assert all(0 <= value <= 10 for value in (food, water, medicine))
    loot = int(re.search(r"Noch (\d+) von 2 Funden", block).group(1))
    location = re.search(r"ORT: (.+)", block).group(1).strip()
    last_day = "Tag 5 von 5" in block
    if thirst >= 40 and water:
        return "4", ""
    if hunger >= 45 and food:
        return "3", ""
    if (health <= 70 or "VERLETZT" in block) and medicine:
        return "5", ""
    if energy < 12:
        return "6", ""
    if last_day and location != "Westbahnhof":
        return "2", "7"
    if food < 4 or water < 5:
        if loot > 0:
            return "1", ""
        current = LOCATIONS.index(location)
        return "2", str((current + 1) % len(LOCATIONS) + 1)
    return "6", ""


def play(seed, strategy):
    process = subprocess.Popen(
        [java, "-cp", "out/check", "GameChecks", str(seed)], cwd=ROOT,
        stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.PIPE,
        text=True, encoding="ascii",
    )
    transcript = ""
    block = ""
    turns = 0
    destination = "2"
    try:
        while True:
            char = process.stdout.read(1)
            if not char:
                break
            transcript += char
            block += char
            if not block.endswith("Deine Wahl: "):
                continue
            turns += 1
            if turns > 600:
                raise AssertionError("Spiel kommt nicht zum Ende")
            if "VIENNA: BLACKOUT" in block:
                answer = "1"
            elif "REISEZIEL" in block:
                answer = destination
            elif "WAS TUST DU?" in block:
                if strategy == "lose":
                    answer = "6"
                else:
                    answer, destination = choose_action(block)
            else:
                answer = "2"  # Ereignis: zweite Antwort waehlen.
            process.stdin.write(answer + "\n")
            process.stdin.flush()
            block = ""
        process.wait(timeout=10)
        assert process.returncode == 0, process.stderr.read()
        return transcript
    finally:
        if process.poll() is None:
            process.kill()
            process.wait()
        process.stdin.close()
        process.stdout.close()
        process.stderr.close()


lost = play(0, "lose")
assert "NIEDERLAGE" in lost and "SIEG -" not in lost
print("Niederlage durch fehlende Versorgung: bestanden")
wins = 0
for seed in range(10):
    result = play(seed, "survive")
    if "SIEG -" in result:
        wins += 1
        assert "TAG 5 VON 5" in result
        assert "TAG 6 VON" not in result and "NIEDERLAGE" not in result
    else:
        assert "NIEDERLAGE" in result
assert wins > 0, "Keine Rettung in zehn reproduzierbaren Spielablaeufen"
print(f"Vollstaendige versorgte Durchlaeufe: {wins}/10 Siege")

for answers, expected in [
    ("abc\n999999999999999999999\n1\n7\n8\n0\n", "SPIEL BEENDET"),
    ("1\n2\n", "Die Eingabe wurde geschlossen."),
    ("1\n", "Die Eingabe wurde geschlossen."),
    ("", "Bis zum naechsten Blackout!"),
    ("0\n", "Bis zum naechsten Blackout!"),
]:
    result = subprocess.run([java, "-cp", "out/check", "Main"], cwd=ROOT,
                            input=answers, capture_output=True, text=True, timeout=10)
    assert result.returncode == 0 and expected in result.stdout, result.stderr
print("Ungueltige Eingaben, Inventar, Regeln, Abbruch und Eingabeende: bestanden")
