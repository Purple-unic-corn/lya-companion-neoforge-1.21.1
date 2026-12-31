#!/usr/bin/env python3
"""Sync portable rules/assets into isolated loader builds without overwriting diverged files."""
from __future__ import annotations
import argparse, hashlib, json, shutil, sys
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
COMMON = ROOT / 'common' / 'src' / 'main'
TARGETS = ('neoforge-1.21.1', 'forge-1.20.1', 'fabric-1.21.1')
BASELINE = ROOT / 'verification' / 'common-baseline.json'
SYNC_STATE = ROOT / 'verification' / 'common-sync-state.json'

def sha(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()

def main() -> int:
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('targets', choices=TARGETS, nargs='+')
    p.add_argument('--apply', action='store_true', help='sync missing or unchanged-baseline files; refuse all unreviewed differences')
    args = p.parse_args()
    hashes = json.loads(BASELINE.read_text(encoding='utf-8'))
    sync_state=json.loads(SYNC_STATE.read_text(encoding='utf-8')) if SYNC_STATE.exists() else {}
    problems = False
    for name in args.targets:
        target = ROOT / name / 'src' / 'main'
        if not target.is_dir():
            print(f'{name}: source tree missing'); problems=True; continue
        matches=0; changes=[]; conflicts=[]
        for source in sorted(COMMON.rglob('*')):
            if not source.is_file(): continue
            rel=source.relative_to(COMMON)
            dest=target/rel
            if dest.is_symlink() or not dest.resolve().is_relative_to(target.resolve()):
                conflicts.append(f'{rel}: unsafe destination'); continue
            if not dest.exists(): changes.append((source,dest,'missing')); continue
            if not dest.is_file(): conflicts.append(f'{rel}: not a file'); continue
            current=sha(dest); desired=sha(source)
            if current==desired: matches+=1
            elif current in hashes.get(rel.as_posix(),[]) or current==sync_state.get(name,{}).get(rel.as_posix()):
                changes.append((source,dest,'unchanged known baseline / prior sync'))
            else: conflicts.append(f'{rel}: platform difference; review manually')
        print(f'{name}: identical={matches} syncable={len(changes)} conflicts={len(conflicts)}')
        for conflict in conflicts: print('  CONFLICT '+conflict)
        for source,dest,reason in changes:
            print('  '+reason+': '+source.relative_to(COMMON).as_posix())
        if conflicts: problems=True; continue
        if changes and not args.apply: problems=True; continue
        if args.apply:
            for source,dest,_ in changes:
                dest.parent.mkdir(parents=True,exist_ok=True)
                shutil.copyfile(source,dest)
            sync_state[name]={f.relative_to(COMMON).as_posix():sha(f) for f in COMMON.rglob('*') if f.is_file()}
            print(f'  synchronized {len(changes)} files')
    if args.apply:
        temp=SYNC_STATE.with_suffix('.tmp')
        temp.write_text(json.dumps(sync_state,indent=2,sort_keys=True)+'\n',encoding='utf-8')
        temp.replace(SYNC_STATE)
    return int(problems)

if __name__=='__main__': sys.exit(main())
