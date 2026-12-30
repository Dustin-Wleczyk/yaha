package org.hexcasting.addons.acceptance;
import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.*;
import at.petrak.hexcasting.api.casting.arithmetic.Arithmetic;
import at.petrak.hexcasting.api.casting.eval.*;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.*;
import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.api.casting.math.*;
import at.petrak.hexcasting.api.utils.TreeList;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.msgs.MsgNewSpellPatternS2C;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.api.misc.MediaConstants;



import io.netty.buffer.Unpooled;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.nio.file.*;
import java.util.*;

@Mod("yaha_acceptance")
public final class YahaAcceptance {
 public YahaAcceptance(){NeoForge.EVENT_BUS.addListener((ServerStartedEvent e)->{e.getServer().overworld().setChunkForced(0,0,true);e.getServer().overworld().getChunk(0,0);});NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e)->{if(e.getServer().getTickCount()==10)started(new ServerStartedEvent(e.getServer()));});}
 static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 @SuppressWarnings("unchecked") static Registry<ActionRegistryEntry> actions(){return (Registry<ActionRegistryEntry>)BuiltInRegistries.REGISTRY.getValue(HexRegistries.ACTION.identifier());}
 static HexPattern pattern(String id){var e=actions().getValue(Identifier.fromNamespaceAndPath("yaha",id));check(e!=null,"registered "+id);return e.prototype();}
 static CastingImage image(List<Iota> stack){return new CastingImage(TreeList.from(stack),0,TreeList.empty(),false,false,0,Map.of());}
 static CastingVM run(ServerPlayer p,CastingImage image,List<Iota> program,boolean success){var vm=new CastingVM(image,new StaffCastEnv(p,InteractionHand.MAIN_HAND));var result=vm.queueExecuteAndWrapIotas(program,p.level());check(result.getResolutionType().getSuccess()==success,"VM resolution "+result.getResolutionType()+" program="+program);return vm;}
 static CastingVM cast(ServerPlayer p,List<Iota> stack,HexPattern pattern,boolean success){return run(p,image(stack),List.of(new PatternIota(pattern)),success);}
 static Iota top(CastingVM vm){return vm.getImage().getStack().getLast();}
 static ListIota list(double... values){return new ListIota(Arrays.stream(values).mapToObj(v->(Iota)new DoubleIota(v)).toList());}
 static void numbers(Iota actual,double... expected){check(actual instanceof ListIota,"list result");var a=((ListIota)actual).getList();check(a.size()==expected.length,"list size "+a);for(int i=0;i<expected.length;i++)check(a.get(i).equals(new DoubleIota(expected[i])),"ordered list element "+i);}

 static ItemStack item(String id){return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("yaha",id)));}
 static Vec3Iota pos(int x,int y,int z){return new Vec3Iota(new Vec3(x,y,z));}
 static PatternIota action(net.minecraft.core.Holder<ActionRegistryEntry> h){return new PatternIota(h.value().prototype());}
 static void fund(ServerPlayer p){p.getInventory().clearContent();p.getInventory().setItem(9,new ItemStack(HexItems.CHARGED_AMETHYST.get(),64));}
 static void bullet(ItemStack stack,List<Iota> code){check(HexAPI.instance().findIotaHolder(stack).writeIota(new ListIota(code),false),"native bullet write through base API");}
 static HexPattern great(ServerLevel l,String id){var key=ResourceKey.create(HexRegistries.ACTION,Identifier.fromNamespaceAndPath("yaha",id));var pair=at.petrak.hexcasting.server.ScrungledPatternsSave.open(l).lookupReverse(key);check(pair!=null,"original per-world expose-mind tag");return new HexPattern(pair.getSecond().canonicalStartDir(),pair.getFirst());}
 static void saveItem(Path dir,String name,ItemStack stack,ServerLevel l)throws Exception {NbtIo.writeCompressed((CompoundTag)ItemStack.CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE,l.registryAccess()),stack).getOrThrow(),dir.resolve(name));}
 static ItemStack loadItem(Path dir,String name,ServerLevel l)throws Exception {return ItemStack.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE,l.registryAccess()),NbtIo.readCompressed(dir.resolve(name),NbtAccounter.unlimitedHeap())).getOrThrow();}

 void utilities(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
 fund(p);var source=new BlockPos(8,83,8);l.setBlockAndUpdate(source,Blocks.SAND.defaultBlockState());var loot=new net.minecraft.world.entity.item.ItemEntity(l,7,83,8,new ItemStack(Items.DIAMOND));l.addFreshEntity(loot);cast(p,List.of(new Vec3Iota(Vec3.atCenterOf(source)),new EntityIota(loot)),pattern("sussify_block"),true);check(loot.isRemoved()&&l.getBlockState(source).is(Blocks.SUSPICIOUS_SAND)&&((net.minecraft.world.level.block.entity.BrushableBlockEntity)l.getBlockEntity(source)).getItem().is(Items.DIAMOND),"actual brushable transformation retains supplied item");
 var egg=EntityTypes.EGG.create(l,EntitySpawnReason.COMMAND);egg.setPos(8,84,6);l.addFreshEntity(egg);cast(p,List.of(new EntityIota(egg)),pattern("potion_to_item"),true);check(egg.isRemoved()&&l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(7,83,5,9,85,7)).stream().anyMatch(e->e.getItem().is(Items.EGG)),"actual thrown item conversion");
 var pouch=item("pouch");var holder=(org.robbie.yaha.features.bundles.IotaHolderBundle)pouch.getItem();for(int i=0;i<16;i++)check(holder.addOneToBundle(pouch,new ItemStack(HexItems.FOCUS.get())),"bundle capacity fill "+i);check(!holder.addOneToBundle(pouch,new ItemStack(HexItems.FOCUS.get())),"bundle capacity 16 enforced");p.setData(org.robbie.yaha.Yaha.SELECTED,1);check(holder.removeSelected(pouch,p)!=null&&org.robbie.yaha.features.bundles.IotaHolderBundle.getBundleOccupancy(pouch)==15,"actual attachment-selected removal");
 var out=net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING,l.registryAccess());p.saveWithoutId(out);NbtIo.writeCompressed(out.buildResult(),dir.resolve("selection-player.dat"));
 }
 void utilityRestore(ServerPlayer p,ServerLevel l,Path dir)throws Exception {var tag=NbtIo.readCompressed(dir.resolve("selection-player.dat"),NbtAccounter.unlimitedHeap());p.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING,l.registryAccess(),tag));check(p.getData(org.robbie.yaha.Yaha.SELECTED)==1,"owned serialized selection attachment survives genuine JVM restart");}
 void integration(ServerPlayer p,ServerLevel l)throws Exception {var wire=new RegistryFriendlyByteBuf(Unpooled.buffer(),l.registryAccess());try{org.robbie.yaha.BundleSelection.CODEC.encode(wire,new org.robbie.yaha.BundleSelection(15));check(org.robbie.yaha.BundleSelection.CODEC.decode(wire).selected()==15&&wire.readableBytes()==0,"native selection packet codec");}finally{wire.release();}fund(p);var focus=new ItemStack(HexItems.FOCUS.get());p.setItemInHand(InteractionHand.MAIN_HAND,focus);var entry=actions().getValue(Identifier.parse("hexkinetics:get_vec_from/const"));check(entry!=null,"real external kinetics registry present");var program=new ListIota(List.of(action(HexActions.ESCAPE),new ListIota(List.of(pos(0,0,0),pos(2,0,0))),new PatternIota(entry.prototype()),action(HexActions.WRITE)));var result=top(cast(p,List.of(pos(8,84,8),program,new DoubleIota(50),new DoubleIota(2)),pattern("time_bomb"),true));var b=((EntityIota)result).getEntity(l);for(int i=0;i<4&&!b.isRemoved();i++)l.tickNonPassenger(b);var stored=HexAPI.instance().findIotaHolder(focus).readIota();check(stored instanceof ListIota&&((ListIota)stored).getList().size()==2,"actual YAHA delayed VM executes registered HexKinetics and writes player focus");}
 void first(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
 fund(p);var bundle=item("pouch");var holder=(org.robbie.yaha.features.bundles.IotaHolderBundle)bundle.getItem();var focus=new ItemStack(HexItems.FOCUS.get());check(HexAPI.instance().findIotaHolder(focus).writeIota(new DoubleIota(42),false),"native focus fixture");check(holder.addOneToBundle(bundle,focus)&&!holder.addOneToBundle(bundle,new ItemStack(Items.STONE)),"actual bundle filter");check(holder.readIota(bundle).equals(new DoubleIota(42))&&!holder.writeable(bundle),"actual random holder bundle reads nested production iota");saveItem(dir,"bundle.dat",bundle,l);
 var stand=EntityTypes.ARMOR_STAND.create(l,EntitySpawnReason.COMMAND);stand.setPos(7,81,5);l.addFreshEntity(stand);cast(p,List.of(new EntityIota(stand)),pattern("stand_toggle_arms"),true);cast(p,List.of(new EntityIota(stand)),pattern("stand_toggle_tiny"),true);check(stand.showArms()&&stand.isSmall(),"actual armor stand toggle + accessor mixin");cast(p,List.of(new EntityIota(stand),new Vec3Iota(new Vec3(Math.PI/2,0,0))),pattern("stand_rotate_head"),true);check(Math.abs(stand.getHeadPose().x()-90)<0.01,"actual radians to degrees pose");
 var pig=EntityTypes.PIG.create(l,EntitySpawnReason.COMMAND);pig.setNoAi(true);pig.setPos(10,83,5);l.addFreshEntity(pig);
 var plane=top(cast(p,List.of(pos(8,83,5),new EntityIota(pig)),pattern("paper_plane"),true));check(plane instanceof EntityIota&&((EntityIota)plane).getEntity(l) instanceof org.robbie.yaha.features.paper_plane.PaperPlaneEntity,"actual registered plane creation");var entity=(org.robbie.yaha.features.paper_plane.PaperPlaneEntity)((EntityIota)plane).getEntity(l);check(entity.getOwner()==p&&entity.getTarget()==pig,"plane native owner and homing target");entity.hurtServer(l,l.damageSources().mobAttack(pig),1);check(entity.getOwner()==pig&&entity.getTarget()==null,"actual projectile deflection changes owner and clears target");
 check(top(cast(p,List.of(pos(8,84,8)),pattern("anvil"),true)) instanceof EntityIota,"actual anvil spell pushes entity");check(top(cast(p,List.of(pos(8,84,9)),pattern("trident"),true)) instanceof EntityIota,"actual trident spell pushes entity");
 var breakPos=new BlockPos(11,84,11);l.setBlockAndUpdate(breakPos,Blocks.STONE.defaultBlockState());var code=new ListIota(List.of(action(HexActions.ESCAPE),new Vec3Iota(Vec3.atCenterOf(breakPos)),action(HexActions.BREAK_BLOCK)));fund(p);var bomb=top(cast(p,List.of(pos(10,84,10),code,new DoubleIota(100),new DoubleIota(2)),pattern("time_bomb"),true));var b=(org.robbie.yaha.features.time_bomb.TimeBombEntity)((EntityIota)bomb).getEntity(l);check(b.getMedia()>0,"stored time bomb media");for(int i=0;i<4&&!b.isRemoved();i++)l.tickNonPassenger(b);check(b.isRemoved()&&l.getBlockState(breakPos).isAir(),"actual delayed time bomb removed="+b.isRemoved()+" age="+b.tickCount+" block="+l.getBlockState(breakPos));
 fund(p);var saved=top(cast(p,List.of(pos(12,86,12),new ListIota(List.of()),new DoubleIota(100),new DoubleIota(1000)),pattern("time_bomb"),true));Files.writeString(dir.resolve("bomb-uuid.txt"),((EntityIota)saved).getEntityId().toString());Files.writeString(dir.resolve("stand-uuid.txt"),stand.getUUID().toString());
 }
 void restart(ServerPlayer p,ServerLevel l,Path dir)throws Exception {var bundle=loadItem(dir,"bundle.dat",l);var holder=(org.robbie.yaha.features.bundles.IotaHolderBundle)bundle.getItem();check(holder.readIota(bundle).equals(new DoubleIota(42)),"nested bundle/iota survives JVM");var b=(org.robbie.yaha.features.time_bomb.TimeBombEntity)l.getEntity(UUID.fromString(Files.readString(dir.resolve("bomb-uuid.txt"))));check(b!=null&&b.getOwner()==p&&b.getMedia()==100*MediaConstants.DUST_UNIT,"native registered time bomb owner/media JVM restore");var stand=(net.minecraft.world.entity.decoration.ArmorStand)l.getEntity(UUID.fromString(Files.readString(dir.resolve("stand-uuid.txt"))));check(stand!=null&&stand.isSmall()&&stand.showArms(),"actual armor stand changed state persists");}
 void started(ServerStartedEvent event){var dir=FMLPaths.GAMEDIR.get();try{var l=event.getServer().overworld();var p=new ServerPlayer(event.getServer(),l,new com.mojang.authlib.GameProfile(UUID.fromString("24417652-65aa-4846-b0d4-40ea9697cabb"),"YahaFixture"),ClientInformation.createDefault());p.connection=FakePlayerFactory.getMinecraft(l).connection;p.connection.markClientLoaded();p.setPos(5,81,5);l.addNewPlayer(p);if(dir.getFileName().toString().contains("integration"))integration(p,l);else if(dir.getFileName().toString().contains("utilities")){if(Files.exists(dir.resolve("selection-player.dat")))utilityRestore(p,l,dir);else utilities(p,l,dir);}else if(Files.exists(dir.resolve("bomb-uuid.txt")))restart(p,l,dir);else first(p,l,dir);Files.writeString(dir.resolve("acceptance-result.txt"),"PASS "+Files.readString(dir.resolve("expected-token.txt")));org.slf4j.LoggerFactory.getLogger("YahaAcceptance").info("YAHA ACCEPTANCE PASS");}catch(Throwable t){org.slf4j.LoggerFactory.getLogger("YahaAcceptance").error("YAHA ACCEPTANCE FAIL",t);try{Files.writeString(dir.resolve("acceptance-result.txt"),"FAIL "+t);}catch(Exception ignored){}}finally{event.getServer().halt(false);}}
}
