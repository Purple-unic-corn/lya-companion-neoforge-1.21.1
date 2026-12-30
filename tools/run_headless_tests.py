"""Run dedicated GameTest server without downloading client-only audio/visual assets."""
from pathlib import Path
import os,subprocess
root=Path(__file__).resolve().parents[1]
assets=root/'build/headless-assets'
(assets/'indexes').mkdir(parents=True,exist_ok=True)
(assets/'objects').mkdir(exist_ok=True)
(assets/'indexes/headless.json').write_text('{"objects":{}}\n',encoding='utf-8')
props=root/'build/moddev/minecraft_assets.properties'
props.parent.mkdir(parents=True,exist_ok=True)
props.write_text(f'asset_index=headless\nassets_root={assets.as_posix()}\n',encoding='utf-8')
cmd=['gradlew.bat'] if os.name=='nt' else ['./gradlew']
raise SystemExit(subprocess.call(cmd+['runGameTestServer','-x','downloadAssets'],cwd=root))
