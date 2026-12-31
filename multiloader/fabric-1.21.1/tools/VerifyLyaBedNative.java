import java.nio.charset.StandardCharsets;
import java.util.zip.*;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.resources.ResourceLocation;

public class VerifyLyaBedNative {
    static BlockModel read(ZipFile jar, String name) throws Exception {
        var entry=jar.getEntry("assets/lyacompanion/models/"+name+".json");
        if(entry==null) throw new AssertionError(name);
        try(var in=jar.getInputStream(entry)) { return BlockModel.fromString(new String(in.readAllBytes(),StandardCharsets.UTF_8)); }
    }
    public static void main(String[] args) throws Exception {
        try (ZipFile jar=new ZipFile(args[0])) {
            var block = read(jar,"block/pet_bed");
            var item = read(jar,"item/pet_bed");
            var id = ResourceLocation.parse("lyacompanion:block/pet_bed");
            if(!id.equals(item.getParentLocation())) throw new AssertionError("item parent");
            item.resolveParents(key -> key.equals(id) ? block : null);
            if(block.getElements().size()!=23 || item.getElements().size()!=23) throw new AssertionError("geometry");
            if(!item.getGuiLight().lightLikeBlock()) throw new AssertionError("side light");
            if(!block.getMaterial("particle").texture().equals(ResourceLocation.parse("lyacompanion:block/bed_frame"))) throw new AssertionError("particle");
            var gui=item.getTransforms().gui;
            if(gui.rotation.x()!=30 || ((gui.rotation.y()%360+360)%360)!=225 || Math.abs(gui.scale.x()-0.72f)>0.001f) throw new AssertionError("GUI transforms");
            for(int i=0;i<4;i++) {
                var tex=item.getMaterial(Integer.toString(i)).texture();
                if(jar.getEntry("assets/"+tex.getNamespace()+"/textures/"+tex.getPath()+".png")==null) throw new AssertionError(tex);
            }
            System.out.printf("Minecraft 1.21.1 native parser: block and inherited item %d cuboids, four materials plus particle sprite, GUI rotation %s and scale %s%n",item.getElements().size(),gui.rotation,gui.scale);
        }
    }
}
