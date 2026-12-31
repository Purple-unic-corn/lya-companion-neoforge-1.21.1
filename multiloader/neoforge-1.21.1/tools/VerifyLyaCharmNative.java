import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;

public class VerifyLyaCharmNative {
    static BlockModel read(ZipFile jar, String name) throws Exception {
        var entry=jar.getEntry("assets/lyacompanion/models/"+name+".json");
        if(entry==null) throw new AssertionError(name);
        try(var in=jar.getInputStream(entry)) { return BlockModel.fromString(new String(in.readAllBytes(),StandardCharsets.UTF_8)); }
    }
    public static void main(String[] args) throws Exception {
        try (ZipFile jar=new ZipFile(args[0])) {
            var root=read(jar,"item/lya_charm");
            var base=read(jar,"item/lya_charm_3d");
            Map<ResourceLocation,UnbakedModel> registry=new HashMap<>();
            registry.put(ResourceLocation.parse("lyacompanion:item/lya_charm_3d"),base);
            var generated=BlockModel.fromString("{}");
            registry.put(ResourceLocation.parse("minecraft:item/generated"),generated);
            if(root.getOverrides().size()!=14) throw new AssertionError("overrides");
            for(var override : root.getOverrides()) {
                var id=override.getModel(); var art=read(jar,id.getPath());
                if(!ResourceLocation.parse("minecraft:item/generated").equals(art.getParentLocation())) throw new AssertionError(id);
                registry.put(id,art);
            }
            root.resolveParents(registry::get);
            if(root.getElements().size()!=113) throw new AssertionError("parent geometry");
            if(!root.getGuiLight().lightLikeBlock()) throw new AssertionError("side lighting");
            var gui=root.getTransforms().gui;
            if(gui.rotation.x()!=30 || ((gui.rotation.y()%360+360)%360)!=225 || Math.abs(gui.scale.x()-0.85f)>0.001f) throw new AssertionError("GUI transforms");
            if(!root.getMaterial("0").texture().equals(ResourceLocation.parse("lyacompanion:item/lya_charm_3d"))) throw new AssertionError("material");
            System.out.printf("Minecraft 1.21.1 native model parser: %d inherited elements, %d independent generated overrides, side light and GUI rotation %s, scale %s%n",root.getElements().size(),root.getOverrides().size(),gui.rotation,gui.scale);
        }
    }
}
