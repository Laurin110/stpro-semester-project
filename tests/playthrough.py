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
if not java:
    raise SystemExit("Java fehlt: JAVA_HOME setzen oder java im PATH bereitstellen.")


def play(seed, strategy):
    process = subprocess.Popen(
        [java, "-cp", "out/check", "GameChecks", str(seed)], cwd=ROOT,
        stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.PIPE,
        text=True, encoding="ascii",
    )
    transcript = ""
    block = ""
    turns = 0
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
            if turns > 400:
                raise AssertionError("Spiel kommt nicht zum Ende")
            if "VIENNA: BLACKOUT" in block:
                answer = "1"
            elif "WAS TUST DU?" in block:
                if strategy == "lose":
                    answer = "6"
                else:
                    health, energy, hunger, thirst = map(int, re.findall(r"\] (\d+)/100", block))
                    food, water, medicine = map(int, re.search(
                        r"Vorrat: Nahrung (\d+) \| Wasser (\d+) \| Medizin (\d+)", block).groups())
                    assert all(0 <= value <= 100 for value in (health, energy, hunger, thirst))
                    assert all(0 <= value <= 10 for value in (food, water, medicine))
                    if thirst >= 40 and water:
                        answer = "4"
                    elif hunger >= 45 and food:
                        answer = "3"
                    elif health <= 70 and medicine:
                        answer = "5"
                    elif energy < 12:
                        answer = "6"
                    elif food < 4 or water < 5:
                        answer = "1"
                    else:
                        answer = "6"
            else:
                answer = "2"  # Ereignisangebot ablehnen.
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
        assert "TAGESWECHSEL: TAG 5" in result
        assert "TAG 6" not in result and "NIEDERLAGE" not in result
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
