package cz.lyacompanion;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/** Fixed approved native advancement layout. Only positions of our complete, unchanged graph are edited. */
final class LyaAdvancementLayout {
    private record Node(String id,String parent,float x,float y){}
    private static final Node[] NODES={
        new Node("root",null,0f,1.5f),
        new Node("home_for_lya","root",1f,1.5f),
        new Node("first_feed","home_for_lya",2f,0f),
        new Node("first_drink","first_feed",3f,0f),
        new Node("first_rest","first_drink",4f,0f),
        new Node("returned_home","first_rest",5f,0f),
        new Node("shared_walk","home_for_lya",2f,1f),
        new Node("first_treasure","shared_walk",3f,1f),
        new Node("rare_treasure","first_treasure",4f,1f),
        new Node("first_guide","rare_treasure",5f,1f),
        new Node("first_kill","home_for_lya",2f,2f),
        new Node("team_kill","first_kill",3f,2f),
        new Node("defend_owner","team_kill",4f,2f),
        new Node("first_skill","home_for_lya",2f,3f),
        new Node("max_skill","first_skill",3f,3f),
        new Node("level_25","max_skill",4f,3f),
        new Node("full_tree","level_25",5f,3f),
        new Node("first_prestige","full_tree",6f,3f),
        new Node("all_masteries","first_prestige",7f,3f),
        new Node("grown_teen","home_for_lya",2f,4f),
        new Node("grown_adult","grown_teen",3f,4f)
    };
    private LyaAdvancementLayout(){}
    private static ResourceLocation id(String key){return ResourceLocation.fromNamespaceAndPath(LyaMod.ID,key);}
    static void apply(MinecraftServer server){
        // Respect custom data packs that replace our advancement parent relationships.
        for(Node node:NODES){
            var holder=server.getAdvancements().get(id(node.id()));
            if(holder==null||holder.value().display().isEmpty())return;
            var expected=node.parent()==null?java.util.Optional.<ResourceLocation>empty():java.util.Optional.of(id(node.parent()));
            if(!holder.value().parent().equals(expected))return;
        }
        // Vanilla's ReferenceOpenHashSet child order is not deterministic; set this tree's
        // display coordinates before players receive native advancement packets.
        for(Node node:NODES)server.getAdvancements().get(id(node.id())).value().display().orElseThrow().setLocation(node.x(),node.y());
    }
}
