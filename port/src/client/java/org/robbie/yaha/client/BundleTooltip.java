package org.robbie.yaha.client;
public final class BundleTooltip implements net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent {
 private final java.util.List<net.minecraft.world.item.ItemStack> stacks;
 public BundleTooltip(org.robbie.yaha.features.bundles.IotaBundleTooltipData data){stacks=data.getStacks();}
 @Override public int getHeight(net.minecraft.client.gui.Font f){return Math.max(1,(stacks.size()+3)/4)*18+8;}
 @Override public int getWidth(net.minecraft.client.gui.Font f){return 80;}
 @Override public void extractImage(net.minecraft.client.gui.Font font,int x,int y,int w,int h,net.minecraft.client.gui.GuiGraphicsExtractor g){var texture=org.robbie.yaha.Yaha.id("textures/gui/container/bundles.png");for(int row=0;row<Math.max(1,(stacks.size()+3)/4);row++)for(int col=0;col<4;col++)g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,texture,x+col*18+4,y+row*18+4,0f,0f,18,18,64,64);if(!stacks.isEmpty()){int at=Math.min(stacks.size()-1,BundleInput.selected);g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,texture,x+at%4*18+1,y+at/4*18,0f,18f,24,24,64,64);g.setTooltipForNextFrame(font,stacks.get(at),x+at%4*18+21,y+at/4*18+20);}for(int i=0;i<stacks.size();i++){g.item(stacks.get(i),x+i%4*18+5,y+i/4*18+5);g.itemDecorations(font,stacks.get(i),x+i%4*18+5,y+i/4*18+5);}}
}
