#!/usr/bin/env python3
"""Build selected Lya targets locally; never publishes or uploads artifacts."""
from __future__ import annotations
import argparse, os, re, subprocess, sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
TARGETS={'neoforge-1.21.1':21,'forge-1.20.1':17,'fabric-1.21.1':21}

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('targets',nargs='+',choices=TARGETS)
    p.add_argument('--java17',type=Path,help='JDK 17 home for Forge')
    p.add_argument('--java21',type=Path,help='JDK 21 home for NeoForge/Fabric')
    p.add_argument('--offline',action='store_true',help='Use already available dependency caches only')
    p.add_argument('--sync',action='store_true',help='Sync approved common sources first; refuse platform differences')
    args=p.parse_args()
    commands=[sys.executable,str(ROOT/'tools'/'sync_common.py'),*args.targets]
    if args.sync: commands.append('--apply')
    subprocess.run(commands,check=True)
    for target in args.targets:
        major=TARGETS[target]; base=ROOT/target
        env=os.environ.copy(); override=args.java17 if major==17 else args.java21
        if override:
            jdk=override.resolve(); env['JAVA_HOME']=str(jdk); env['PATH']=str(jdk/'bin')+os.pathsep+env.get('PATH','')
        java=str(Path(env['JAVA_HOME'])/'bin'/('java.exe' if os.name=='nt' else 'java')) if env.get('JAVA_HOME') else 'java'
        version=subprocess.run([java,'-version'],capture_output=True,text=True,check=True,env=env)
        match=re.search(r'version "(\d+)',version.stderr+version.stdout)
        if not match or int(match.group(1))!=major:
            raise SystemExit(f'{target}: requires JDK {major}; use --java{major} <JDK home>.')
        wrapper=str(base/('gradlew.bat' if os.name=='nt' else 'gradlew'))
        command=(['cmd.exe','/d','/c',wrapper] if os.name=='nt' else ['bash',wrapper])+['--no-daemon','build']
        if args.offline: command.append('--offline')
        print(f'Building {target}, JDK {major}. No publish.',flush=True)
        subprocess.run(command,env=env,cwd=base,check=True)
        jars=[j for j in (base/'build'/'libs').glob('*.jar') if not any(j.stem.endswith('-'+suffix) for suffix in ('sources','javadoc','dev','test','shadow','all'))]
        if len(jars)!=1: raise SystemExit(f'{target}: expected exactly one playable JAR in build/libs; found {len(jars)}. Review individually.')
        subprocess.run([sys.executable,str(ROOT/'tools'/'verify_artifact.py'),target,str(jars[0])],check=True)
    return 0
if __name__=='__main__': sys.exit(main())
