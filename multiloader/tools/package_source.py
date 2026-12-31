#!/usr/bin/env python3
"""Package only source/build instructions and design assets; exclude caches, worlds, tokens and playable JARs."""
from __future__ import annotations
import hashlib, os, sys, zipfile
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
LOADERS=('neoforge-1.21.1','forge-1.20.1','fabric-1.21.1')
ROOT_FILES={'README-CZ.md','RESULTS-CZ.md'}
PORT_FILES={'build.gradle','build.gradle.kts','settings.gradle','settings.gradle.kts','gradle.properties','gradlew','gradlew.bat','LICENSE','NOTICE.txt','TEMPLATE_LICENSE.txt','.gitignore','.gitattributes','pack.mcmeta','README.md','README-CS.md','README-CURSEFORGE.md','INSTALLATION.md','CHANGELOG.md','NÁVOD.md','PROJECT_INFO.md','RELEASE_NOTES.md','TESTY.md','Lya-model-nahled.png','PORT-STATUS.md','PORTING.md'}
ALLOWED_EXT={'.java','.json','.png','.jpg','.jpeg','.bbmodel','.nbt','.mcmeta','.toml','.xml','.yaml','.yml','.properties','.gradle','.kts','.md','.txt','.py','.sh','.cmd','.bat','.svg','.license','.ogg'}

def allowed(p:Path):
    rel=p.relative_to(ROOT); parts=rel.parts
    if p.is_symlink() or not p.is_file():return False
    if any(v.startswith('.') and v not in ('.gitignore','.gitattributes') for v in parts):return False
    if any(v.lower() in {'__pycache__','cache','build','run','runs','logs','saves','node_modules','repo','dist','out','secrets','credentials'} for v in parts):return False
    if any(v.lower().endswith(('.dpapi','.sqlite3','.key','.pfx','.pem','.jks','.token','.pyc','.log')) for v in parts):return False
    if len(parts)==1:return parts[0] in ROOT_FILES
    if parts[0]=='common':return p.suffix.lower() in ALLOWED_EXT
    if parts[0]=='tools':return p.suffix.lower()=='.py'
    if parts[0]=='verification':return p.name in {'CommonRulesTest.java','common-baseline.json','common-sync-state.json','common-test.txt','resource-audit.json','curseforge-targets.json','neoforge-jar.json','forge-jar.json','fabric-jar.json','Lya-Fabric-1.21.1-GameTests.xml','Lya-Fabric-1.21.1-persistence-50-tests.xml','FabricLyaGameTests-supplement.java','Lya-Forge-1.20.1-GameTests.xml','forge-gametest-summary.txt','RESULTS-CZ.md'}
    if parts[0] not in LOADERS:return False
    if len(parts)==2:return parts[1] in PORT_FILES or p.suffix.lower()=='.md'
    if parts[1:3]==('gradle','wrapper'):return p.name in ('gradle-wrapper.jar','gradle-wrapper.properties')
    if parts[1] in ('src','design','tools','provenance'):return p.suffix.lower() in ALLOWED_EXT
    return False

def main():
    path=Path(sys.argv[1]).resolve(); selected=[]
    for directory,subdirs,files in os.walk(ROOT):
        subdirs[:]=[d for d in subdirs if not d.startswith('.') and d.lower() not in {'__pycache__','cache','build','run','runs','logs','saves','node_modules','repo','dist','out','secrets','credentials','fabric-verified-delivery','forge-verified-delivery'}]
        selected.extend(p for n in files if allowed(p:=Path(directory)/n))
    selected.sort()
    if not selected or len(selected)>5000:raise RuntimeError('Unexpected source count')
    with zipfile.ZipFile(path,'x',zipfile.ZIP_DEFLATED,compresslevel=7) as z:
        for p in selected:
            z.write(p,'Lya-Multiloader/'+p.relative_to(ROOT).as_posix())
    with zipfile.ZipFile(path) as z:
        assert z.testzip() is None
        assert len(z.namelist())==len(selected)
        assert all(not n.endswith('.jar') or n.endswith('/gradle/wrapper/gradle-wrapper.jar') for n in z.namelist())
    print(f'{path.name}: {len(selected)} source files, {path.stat().st_size} bytes, SHA-256 {hashlib.sha256(path.read_bytes()).hexdigest()}')
if __name__=='__main__':main()
