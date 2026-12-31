"""Regenerate the Java geometry source from the versioned age/gear mapping.
The matching PNG atlases are versioned resources. Run from any directory."""
from pathlib import Path
import json
MOD=Path(__file__).resolve().parents[1]
data=json.loads(Path(__file__).with_name("life_stage_model_mapping.json").read_text())
parts=data["body"]
pairs=[(p["stage"],p["capacity"]) for p in data["pairs"]]
mappings={(p["stage"],p["capacity"]):p["gear"] for p in data["pairs"]}
# Render body definitions using the exact Java-local cuboid mapping; new bag parts are under a single animated body child.
def f(n):
 if float(n).is_integer():return str(int(n))+'f'
 return str(round(float(n),5))+'f'
def v(vals):return ','.join(map(f,vals))
def cube(rec,uadd=0):
 u,vv=rec['uv'];return f'CubeListBuilder.create().texOffs({u+uadd},{vv}).addBox({v(rec["lo"]+rec["size"])})'
def pose(rec):
 if any(rec['rotation']):return f'PartPose.offsetAndRotation({v(rec["offset"]+rec["rotation"])})'
 return 'PartPose.ZERO' if not any(rec['offset']) else f'PartPose.offset({v(rec["offset"])})'
lines=['''package cz.lyacompanion.client;

import cz.lyacompanion.LyaAge;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Age-specific geometry from the approved editable Blockbench assets. */
final class LyaModelGeometry {
    static LayerDefinition layer(LyaAge age,int capacity){
        MeshDefinition mesh=new MeshDefinition();
        PartDefinition root=mesh.getRoot();
        PartDefinition body=switch(age){case PUPPY->puppy(root);case TEEN->teen(root);case ADULT->adult(root);};
        PartDefinition bag=body.addOrReplaceChild("saddlebag",CubeListBuilder.create(),PartPose.ZERO);
        switch(age){
            case PUPPY -> gear_puppy_4(bag);
            case TEEN -> {if(capacity==4)gear_teen_4(bag);else gear_teen_8(bag);}
            case ADULT -> {if(capacity==4)gear_adult_4(bag);else if(capacity==8)gear_adult_8(bag);else gear_adult_12(bag);}
        }
        return LayerDefinition.create(mesh,256,128);
    }
''']
for stage in ('puppy','teen','adult'):
 lines.append(f'    private static PartDefinition {stage}(PartDefinition root){{')
 vars={'':'root'}
 for idx,r in enumerate(parts[stage]):
  path=r['path']
  if '/bag_' in path:continue
  parent=path.rpartition('/')[0]
  name=path.rpartition('/')[2]
  var='body' if path=='body' else f'p{idx}'
  lines.append(f'        PartDefinition {var}={vars[parent]}.addOrReplaceChild("{name}",{cube(r)},{pose(r)});')
  vars[path]=var
 lines.append('        return body;\n    }')
for stage,cap in pairs:
 lines.append(f'    private static void gear_{stage}_{cap}(PartDefinition bag){{')
 for group in ('bag_left','bag_right','bag_straps'):
  lines.append(f'        PartDefinition {group}=bag.addOrReplaceChild("{group}",CubeListBuilder.create(),PartPose.ZERO);')
 for r in mappings[(stage,cap)]:
  lines.append(f'        {r["group"]}.addOrReplaceChild("{r["name"]}",{cube(r,128)},PartPose.ZERO);')
 lines.append('    }')
lines.append('}')
(MOD/'src/main/java/cz/lyacompanion/client/LyaModelGeometry.java').write_text('\n'.join(lines)+'\n')
print('generated',len(pairs),'age/bag geometry combinations')
