#!/usr/bin/env python3
"""
Corrige le mojibake UTF-8 dans les fichiers du projet MIVAL.
Utilise ftfy pour réparer les caractères corrompus.
"""
import ftfy
import os
import sys

PROJECT_ROOT = os.path.dirname(os.path.abspath(__file__))
SRC_ROOT = os.path.join(PROJECT_ROOT, "app", "src", "main")

# Fichiers à traiter
FILES_TO_FIX = []

# Trouver tous les fichiers .kt et .xml dans src/main
for dirpath, dirnames, filenames in os.walk(SRC_ROOT):
    for filename in filenames:
        if filename.endswith(('.kt', '.xml')):
            FILES_TO_FIX.append(os.path.join(dirpath, filename))

total_fixes = 0
fixed_files = 0

for filepath in FILES_TO_FIX:
    try:
        with open(filepath, 'r', encoding='utf-8') as f:
            original = f.read()
    except (UnicodeDecodeError, FileNotFoundError):
        continue

    fixed = ftfy.fix_text(original)

    if fixed != original:
        with open(filepath, 'w', encoding='utf-8', newline='') as f:
            f.write(fixed)

        # Count changes
        orig_lines = original.splitlines()
        fixed_lines = fixed.splitlines()
        changes = 0
        for i, (o, n) in enumerate(zip(orig_lines, fixed_lines)):
            if o != n:
                changes += 1

        rel_path = os.path.relpath(filepath, PROJECT_ROOT)
        print(f"  ✅ {rel_path} — {changes} ligne(s) corrigée(s)")
        total_fixes += changes
        fixed_files += 1

print(f"\n{'='*50}")
print(f"Terminé : {fixed_files} fichier(s) modifié(s), {total_fixes} ligne(s) corrigée(s)")

