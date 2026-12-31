package cz.lyacompanion;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** One catalog used by the client and the authoritative server. Broad choices never bypass rare ranks. */
public enum LyaTrackTarget {
    ALL(null,0,Items.COMPASS), ORES(null,0,Items.IRON_PICKAXE), TREASURE(null,0,Items.CHEST),
    BLOCKS(null,0,Items.OBSIDIAN), ANIMALS(null,0,Items.WHEAT), DROPS(null,0,Items.ITEM_FRAME),
    // exact common types: rank I to select, available in the broad category at rank zero
    COAL(ORES,1,Items.COAL), IRON(ORES,1,Items.RAW_IRON), COPPER(ORES,1,Items.RAW_COPPER), QUARTZ(ORES,1,Items.QUARTZ),
    GOLD(ORES,2,Items.RAW_GOLD), LAPIS(ORES,2,Items.LAPIS_LAZULI), REDSTONE(ORES,2,Items.REDSTONE),
    DIAMOND(ORES,3,Items.DIAMOND), EMERALD(ORES,3,Items.EMERALD), DEBRIS(ORES,3,Items.ANCIENT_DEBRIS),
    CHEST(TREASURE,1,Items.CHEST), BARREL(TREASURE,1,Items.BARREL),
    OBSIDIAN(BLOCKS,1,Items.OBSIDIAN), BEE_NEST(BLOCKS,1,Items.BEE_NEST),
    GLOWSTONE(BLOCKS,1,Items.GLOWSTONE), AMETHYST(BLOCKS,2,Items.AMETHYST_SHARD), SPAWNER(BLOCKS,3,Items.SPAWNER),
    COW(ANIMALS,1,Items.COW_SPAWN_EGG), SHEEP(ANIMALS,1,Items.SHEEP_SPAWN_EGG), PIG(ANIMALS,1,Items.PIG_SPAWN_EGG),
    CHICKEN(ANIMALS,1,Items.CHICKEN_SPAWN_EGG), RABBIT(ANIMALS,1,Items.RABBIT_SPAWN_EGG),
    HORSE(ANIMALS,1,Items.HORSE_SPAWN_EGG), WOLF(ANIMALS,1,Items.WOLF_SPAWN_EGG), CAT(ANIMALS,1,Items.CAT_SPAWN_EGG),
    FOX(ANIMALS,1,Items.FOX_SPAWN_EGG), BEE(ANIMALS,1,Items.BEE_SPAWN_EGG),
    SAMPLE(DROPS,1,Items.ITEM_FRAME),
    // Existing automatic and Shift+R guide: old block-only targets, subject to rare rank locks.
    LEGACY(null,0,Items.COMPASS);

    public final LyaTrackTarget group;
    public final int rank;
    public final Item icon;
    LyaTrackTarget(LyaTrackTarget group,int rank,Item icon){this.group=group;this.rank=rank;this.icon=icon;}
    public String key(){return name().toLowerCase(java.util.Locale.ROOT);}
    public boolean unlocked(int level){return level>=rank;}
    public static LyaTrackTarget fromId(int id){return id>=0&&id<values().length?values()[id]:null;}
    public static LyaTrackTarget[] categories(){return new LyaTrackTarget[]{ALL,ORES,TREASURE,BLOCKS,ANIMALS,DROPS};}
    public java.util.List<LyaTrackTarget> children(){return java.util.Arrays.stream(values()).filter(t->t.group==this).toList();}
    public boolean searchesBlocks(){return this==LEGACY||this==ALL||this==ORES||this==TREASURE||this==BLOCKS||group==ORES||group==TREASURE||group==BLOCKS;}
    public boolean searchesEntities(){return this==ALL||this==ANIMALS||this==DROPS||group==ANIMALS||group==DROPS;}
    private boolean broadMatch(LyaTrackTarget exact,int rank){
        // Common types are discoverable by category at rank zero; rank II/III are not.
        return exact.rank<=Math.max(1,rank);
    }
    public boolean matchesBlock(BlockState s,int level){
        if(!unlocked(level)||!searchesBlocks())return false;
        if(group!=null)return exactBlock(s);
        if(this==LEGACY){
            for(var t:new LyaTrackTarget[]{CHEST,BARREL,OBSIDIAN,AMETHYST,SPAWNER,DIAMOND,EMERALD})
                if(broadMatch(t,level)&&t.exactBlock(s))return true;
            return false;
        }
        for(var t:BLOCK_TARGETS)
            if((this==ALL||t.group==this)&&broadMatch(t,level)&&t.exactBlock(s))return true;
        return false;
    }
    private static final LyaTrackTarget[] BLOCK_TARGETS={COAL,IRON,COPPER,QUARTZ,GOLD,LAPIS,REDSTONE,DIAMOND,EMERALD,DEBRIS,CHEST,BARREL,OBSIDIAN,BEE_NEST,GLOWSTONE,AMETHYST,SPAWNER};
    private boolean exactBlock(BlockState s){
        return switch(this){
            case COAL -> s.is(BlockTags.COAL_ORES);
            case IRON -> s.is(BlockTags.IRON_ORES);
            case COPPER -> s.is(BlockTags.COPPER_ORES);
            case QUARTZ -> s.is(Blocks.NETHER_QUARTZ_ORE);
            case GOLD -> s.is(BlockTags.GOLD_ORES);
            case LAPIS -> s.is(BlockTags.LAPIS_ORES);
            case REDSTONE -> s.is(BlockTags.REDSTONE_ORES);
            case DIAMOND -> s.is(BlockTags.DIAMOND_ORES);
            case EMERALD -> s.is(BlockTags.EMERALD_ORES);
            case DEBRIS -> s.is(Blocks.ANCIENT_DEBRIS);
            case CHEST -> s.is(Blocks.CHEST)||s.is(Blocks.TRAPPED_CHEST);
            case BARREL -> s.is(Blocks.BARREL);
            case OBSIDIAN -> s.is(Blocks.OBSIDIAN)||s.is(Blocks.CRYING_OBSIDIAN);
            case BEE_NEST -> s.is(Blocks.BEE_NEST)||s.is(Blocks.BEEHIVE);
            case GLOWSTONE -> s.is(Blocks.GLOWSTONE);
            case AMETHYST -> s.is(Blocks.AMETHYST_CLUSTER)||s.is(Blocks.BUDDING_AMETHYST);
            case SPAWNER -> s.is(Blocks.SPAWNER)||s.is(Blocks.TRIAL_SPAWNER);
            default -> false;
        };
    }
    public boolean matchesEntity(Entity e,java.util.UUID owner,int level,Item sample){
        if(!unlocked(level)||!searchesEntities()||!e.isAlive()||e instanceof LyaEntity)return false;
        if(e instanceof ItemEntity item){
            return !item.getItem().isEmpty()&&(((cz.lyacompanion.mixin.ItemEntityTargetAccessor)item).lya$getTarget()==null||((cz.lyacompanion.mixin.ItemEntityTargetAccessor)item).lya$getTarget().equals(owner))&&
                (this==ALL||this==DROPS||this==SAMPLE&&sample!=null&&item.getItem().is(sample));
        }
        if(!(e instanceof Animal))return false;
        return this==ALL||this==ANIMALS||switch(this){
            case COW -> e.getType()==EntityType.COW||e.getType()==EntityType.MOOSHROOM;
            case SHEEP -> e.getType()==EntityType.SHEEP;
            case PIG -> e.getType()==EntityType.PIG;
            case CHICKEN -> e.getType()==EntityType.CHICKEN;
            case RABBIT -> e.getType()==EntityType.RABBIT;
            case HORSE -> e.getType()==EntityType.HORSE||e.getType()==EntityType.DONKEY||e.getType()==EntityType.MULE;
            case WOLF -> e.getType()==EntityType.WOLF;
            case CAT -> e.getType()==EntityType.CAT;
            case FOX -> e.getType()==EntityType.FOX;
            case BEE -> e.getType()==EntityType.BEE;
            default -> false;
        };
    }
}
