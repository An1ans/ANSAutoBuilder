package com.ans.aistudio.gui;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.ai.AiProvider;
import com.ans.aistudio.ai.AiResult;
import com.ans.aistudio.ai.AiService;
import com.ans.aistudio.ai.GtnhComplexBuilder;
import com.ans.aistudio.ai.IndustrialSites;
import com.ans.aistudio.ai.MultiblockLibrary;
import com.ans.aistudio.ai.OfflinePresetLibrary;
import com.ans.aistudio.core.AutoBuilderBridge;
import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.MultiFormatIO;
import com.ans.aistudio.core.Recovery;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioPersistence;
import com.ans.aistudio.core.StudioStats;
import com.ans.aistudio.diagnostics.FrameProfiler;
import com.ans.aistudio.editor.AdvancedGenerators;
import com.ans.aistudio.editor.AreaPlanner;
import com.ans.aistudio.editor.AutoDetailer;
import com.ans.aistudio.editor.Modules;
import com.ans.aistudio.editor.PixelArtConverter;
import com.ans.aistudio.editor.PrimitiveGenerator;
import com.ans.aistudio.editor.SchematicDiff;
import com.ans.aistudio.editor.SkinStatueGenerator;
import com.ans.aistudio.editor.ToolType;
import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.aistudio.editor.Walk;
import com.ans.aistudio.proxy.ClientProxy;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.autobuilder.client.gui.Winter;
import com.ans.autobuilder.client.gui.GuiAppearance;
import com.github.lunatrius.schematica.Schematica;
import cpw.mods.fml.common.registry.GameData;
import java.awt.Desktop;
import java.io.File;
import java.net.URI;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiAnsStudio extends GuiScreen {
   public static final int TAB_3D = 0;
   public static final int TAB_AI = 1;
   public static final int TAB_PRESETS = 2;
   public static final int TAB_SETTINGS = 3;
   public static final int TAB_GEN = 4;
   public static final int TAB_GTNH = 5;
   private static final int MODE3D_CAMERA = 0;
   private static final int MODE3D_BUILD = 1;
   private static final int MODE3D_STRETCH = 2;
   private static final int MODE3D_PICK_REPLACE = 3;
   private static final List<GuiAnsStudio.ChatEntry> CHAT_LOG = new ArrayList<>();
   private static final List<String> PROMPT_HISTORY = new ArrayList<>();
   private final Modules modules = new Modules();
   private Walk walker;
   
      private boolean inBag, toolChosen;
   private String walkNote="";
   private long noteUntil;
   private void noticeWalk(String msg){walkNote=msg;noteUntil=System.currentTimeMillis()+3000;}
   private void cycleFlight(){walker.speed=walker.speed>=8?1:walker.speed*2;}
   private boolean wand(ItemStack s){
      if(s==null)return false;
      String name=s.getItem().getClass().getName().toLowerCase(java.util.Locale.ROOT);
      return name.startsWith("portablejim.bbw.")&&name.contains("wand")||name.contains("itembuilderswand");
   }
   private boolean material(ItemStack s){
      validHand=false;
      if(wand(s)){brush=15;return true;}
      if(s==null)return false;
      Block b=Block.getBlockFromItem(s.getItem());
      int meta=s.getItem().getMetadata(s.getItemDamage());
      if(b==null||b==Blocks.air||meta<0||meta>15)return false;
      validHand=true;activeBlock=hotbarBlocks[activeHotbarSlot]=new BlockEntry(b,meta);
      return true;
   }
   private final ItemStack[] kit=new ItemStack[36],grid=new ItemStack[9],repair=new ItemStack[2];
   private final java.util.Map<String,ItemStack[]> storage=new java.util.HashMap<>();
   private ItemStack cursor;
   private boolean kitReady,validHand;
   private static ItemStack cloneItem(ItemStack a){return a==null?null:a.copy();}
   private void kitSlot(int i){
      activeHotbarSlot=Math.floorMod(i,9);
      if(brush==15)brush=1;
      if(!material(kit[activeHotbarSlot]))noticeWalk("Вибери блок або посох");
   }
   private void openKit(int mode,String key){
      followTool();Mouse.setGrabbed(false);toolChosen=false;inBag=true;inventoryHint="E · назад";
      mc.displayGuiScreen(new StudioBag(mode,key));
   }
   private void interact(){
      int[] p=aim(false);if(p==null)return;
      BlockEntry entry=doc.getBlock(p[0],p[1],p[2]);
      String id=entry.registryName;
      if(id.equals("minecraft:anvil"))openKit(1,id);
      else if(id.equals("minecraft:crafting_table"))openKit(0,id);
      else if(id.equals("minecraft:chest")||id.equals("minecraft:trapped_chest"))openKit(2,id+java.util.Arrays.toString(p));
      else noticeWalk(entry.getDisplayName()+" · "+java.util.Arrays.toString(p));
   }

   private final class StudioBag extends net.minecraft.client.gui.inventory.GuiContainer {
      final int mode;
      final ItemStack[] top;
      ItemStack output;
      net.minecraft.client.gui.GuiTextField rename;
      net.minecraft.client.gui.GuiTextField bagSearch;
      int bagPage;
      final int[] sx=new int[64],sy=new int[64];
      int count;
      StudioBag(int type,String key){
         super(new net.minecraft.inventory.Container(){
            public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer p){return true;}
         });
         mode=type;
         if(type==2&&!storage.containsKey(key))storage.put(key,new ItemStack[27]);
         top=type==2?storage.get(key):type==1?repair:grid;
         xSize=176;ySize=166;

         for(int i=0;i<36;i++){sx[i]=8+i%9*18;sy[i]=i<9?142:84+(i/9-1)*18;}
         for(int i=0;i<top.length;i++){
            sx[36+i]=mode==2?8+i%9*18:mode==1?19+i*42:62+i%3*18;
            sy[36+i]=mode==2?18+i/9*18:mode==1?42:18+i/3*18;
         }
         count=36+top.length;
         if(mode!=2){sx[count]=143;sy[count]=mode==1?42:36;count++;}
      }
      public void initGui(){
         net.minecraft.entity.player.EntityPlayer player=mc.thePlayer;
         net.minecraft.inventory.Container old=player.openContainer;
         try{super.initGui();}finally{player.openContainer=old;}
         if(mode==1){
            rename=new net.minecraft.client.gui.GuiTextField(fontRendererObj,guiLeft+10,guiTop+18,156,15);
            rename.setMaxStringLength(35);
         }
         ensureAllBlocksCache();
         int[] rp=rightRect();
         String prevQ=bagSearch!=null?bagSearch.getText():"";
         bagSearch=new net.minecraft.client.gui.GuiTextField(fontRendererObj,rp[0]+4,rp[1]+16,Math.max(40,rp[2]-8),14);
         bagSearch.setMaxStringLength(48);
         bagSearch.setText(prevQ);
         Keyboard.enableRepeatEvents(true);recalc();
      }
      public void onGuiClosed(){Keyboard.enableRepeatEvents(false);}
      public void updateScreen(){
         super.updateScreen();
         if(inDanger()){inBag=false;mc.displayGuiScreen(null);GuiAnsStudio.this.onGuiClosed();}
      }
      public boolean doesGuiPauseGame(){return false;}
      void recalc(){
         output=null;if(mode==2)return;
         try{
            if(mode==1){
               if(repair[0]==null)return;
               net.minecraft.entity.player.EntityPlayer player=mc.thePlayer;
               net.minecraft.inventory.ContainerRepair a=new net.minecraft.inventory.ContainerRepair(new net.minecraft.entity.player.InventoryPlayer(player),mc.theWorld,0,0,0,player);
               a.getSlot(0).putStack(cloneItem(repair[0]));
               a.getSlot(1).putStack(cloneItem(repair[1]));
               String text=rename.getText();
               a.updateItemName(text.isEmpty()?repair[0].getDisplayName():text);
               a.updateRepairOutput();output=cloneItem(a.getSlot(2).getStack());
            }else{
               net.minecraft.inventory.InventoryCrafting mat=new net.minecraft.inventory.InventoryCrafting(inventorySlots,3,3);
               for(int i=0;i<9;i++)mat.setInventorySlotContents(i,cloneItem(grid[i]));
               output=cloneItem(net.minecraft.item.crafting.CraftingManager.getInstance().findMatchingRecipe(mat,mc.theWorld));
            }
         }catch(RuntimeException|LinkageError ex){inventoryHint="Помилка рецепта";}
      }
      boolean result(int i){return mode!=2&&i==count-1;}
      ItemStack get(int i){return i<36?kit[i]:result(i)?output:top[i-36];}
      void set(int i,ItemStack it){
         if(i<36)kit[i]=it;
         else if(!result(i)){top[i-36]=it;recalc();}
      }
      int slot(int x,int y){
         x-=guiLeft;y-=guiTop;
         for(int i=0;i<count;i++)if(x>=sx[i]&&x<sx[i]+16&&y>=sy[i]&&y<sy[i]+16)return i;
         return -1;
      }
      void click(int i,int b){
         ItemStack item=get(i);
         if(result(i)){
            if(cursor!=null||output==null)return;
            cursor=cloneItem(output);
            for(int j=0;j<top.length;j++)if(top[j]!=null&&--top[j].stackSize<=0)top[j]=null;
            recalc();return;
         }
         if(b==2){cursor=cloneItem(item);return;}
         if(b==1&&cursor!=null&&(item==null||item.isItemEqual(cursor)&&ItemStack.areItemStackTagsEqual(item,cursor)&&item.stackSize<item.getMaxStackSize())){
            ItemStack one=cloneItem(cursor);one.stackSize=item==null?1:item.stackSize+1;
            if(--cursor.stackSize<=0)cursor=null;set(i,one);
         }else if(b==1&&cursor==null&&item!=null){
            cursor=item.splitStack((item.stackSize+1)/2);set(i,item.stackSize==0?null:item);
         }else{set(i,cursor);cursor=item;}
         if(i<9)activeHotbarSlot=i;
      }
      void back(){
         if(cursor!=null){
            int free=-1;for(int i=0;i<36;i++)if(kit[i]==null){free=i;break;}
            if(free<0){inventoryHint="Звільни слот";return;}
            kit[free]=cursor;cursor=null;
         }
         ItemStack hand=kit[activeHotbarSlot];
         if(!toolChosen||!wand(hand))material(hand);else validHand=false;
         inBag=false;mc.displayGuiScreen(GuiAnsStudio.this);if(walker!=null)startWalk();
      }
      int[] rightRect(){
         int rx=guiLeft+176+8;
         int rw=width-rx-4;
         if(rw<76){rw=Math.min(120,Math.max(60,width-rx-2));}
         return new int[]{rx,6,rw,Math.max(80,height-12)};
      }
      int rightCols(int rw){return Math.max(1,(rw-8)/20);}
      int rightRows(int rh){return Math.max(1,(rh-54)/20);}
      int rightCap(int[] rp){return rightCols(rp[2])*rightRows(rp[3]);}
      int rightPages(int[] rp){int cap=rightCap(rp);return Math.max(1,(filteredBlocks.size()+cap-1)/cap);}
      ItemStack rightHit(int mx,int my){
         int[] rp=rightRect();
         if(rp[2]<36||mx<rp[0]+4||mx>=rp[0]+rp[2]-4||my<rp[1]+34||my>=rp[1]+rp[3]-20)return null;
         int cols=rightCols(rp[2]),rows=rightRows(rp[3]),cap=cols*rows;
         int col=(mx-(rp[0]+4))/20,row=(my-(rp[1]+34))/20;
         if(col<0||col>=cols||row<0||row>=rows)return null;
         int idx=bagPage*cap+row*cols+col;
         if(idx<0||idx>=filteredBlocks.size())return null;
         return filteredBlocks.get(idx).toItemStack();
      }
      protected void keyTyped(char c,int k){
         if(rename!=null&&rename.isFocused()&&k!=1&&k!=15){if(rename.textboxKeyTyped(c,k))recalc();return;}
         if(bagSearch!=null&&bagSearch.isFocused()&&k!=1&&k!=15){
            if(bagSearch.textboxKeyTyped(c,k)){updateFilteredBlocks(bagSearch.getText());bagPage=0;}
            return;
         }
         if(k==1||k==15||k==18){back();return;}
         if(k>=2&&k<=10)activeHotbarSlot=k-2;
         if(k==211)cursor=null;
      }
      protected void handleMouseClick(net.minecraft.inventory.Slot slot,int a,int b,int c){}
      public void handleMouseInput(){
         int x=Mouse.getEventX()*width/mc.displayWidth;
         int y=height-1-Mouse.getEventY()*height/mc.displayHeight;
         int[] rp=rightRect();
         int dw=Mouse.getEventDWheel();
         if(dw!=0&&x>=rp[0]&&x<rp[0]+rp[2]&&y>=rp[1]&&y<rp[1]+rp[3]){
            int pages=rightPages(rp);
            bagPage=Math.max(0,Math.min(pages-1,bagPage+(dw<0?1:-1)));
            return;
         }
         if(inventoryInput(guiLeft))return;
         int b=Mouse.getEventButton();
         if(b>=0&&Mouse.getEventButtonState()){
            if(rename!=null)rename.mouseClicked(x,y,b);
            if(bagSearch!=null)bagSearch.mouseClicked(x,y,b);
            if(x>=guiLeft&&x<guiLeft+176&&y>=guiTop&&y<guiTop+166){
               int i=slot(x,y);if(i>=0)click(i,b);return;
            }
            if(x>=rp[0]&&x<rp[0]+rp[2]&&y>=rp[1]&&y<rp[1]+rp[3]){
               int by=rp[1]+rp[3]-18;
               if(y>=by&&y<by+14){
                  int pages=rightPages(rp);
                  if(x<rp[0]+22)bagPage=Math.max(0,bagPage-1);
                  else if(x>=rp[0]+rp[2]-22)bagPage=Math.min(pages-1,bagPage+1);
                  return;
               }
               ItemStack it=rightHit(x,y);
               if(it!=null){
                  ItemStack chosen=cloneItem(it);chosen.stackSize=b==1?1:Math.max(1,chosen.getMaxStackSize());
                  if(b==2){kit[activeHotbarSlot]=chosen;back();}else cursor=chosen;
               }
               return;
            }
         }
         super.handleMouseInput();
      }
      protected void drawGuiContainerBackgroundLayer(float f,int mx,int my){
         int x=guiLeft,y=guiTop;
         DarkPurpleStyle.backdrop(this.width, this.height);
         walker.frozen=true;
         try{renderScene(doc);}finally{walker.frozen=false;}
         GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
         drawRect(0,0,width,height,0x70000000);
         drawRect(x,y,x+176,y+166,0xff101014);
         drawRect(x+1,y+1,x+174,y+164,0xffffffff);
         drawRect(x+3,y+3,x+173,y+163,0xffc6c6c6);
         if(mode==0){
            drawRect(x+7,y+7,x+54,y+73,0xff121216);
            net.minecraft.client.gui.inventory.GuiInventory.func_147046_a(x+30,y+70,29,x+30-mx,y+28-my,mc.thePlayer);
         }
         fontRendererObj.drawString(mode==1?"Ковадло":mode==2?"Скриня":"Крафт 3×3",x+(mode==0?62:8),y+6,0xff414141);
         if(mode!=2)fontRendererObj.drawString("->",x+122,y+(mode==1?46:40),0xff505050);
         if(rename!=null)DarkPurpleStyle.field(rename);
         for(int i=0;i<count;i++){
            int u=x+sx[i],v=y+sy[i];
            drawRect(u-1,v-1,u+17,v+17,i==activeHotbarSlot?UiTheme.ACCENT_CYAN:0xff414141);
            drawRect(u,v,u+17,v+17,0xffffffff);
            drawRect(u,v,u+16,v+16,slot(mx,my)==i?0xffb2adc1:0xff868686);
            ItemStack it=get(i);
            if(it!=null){
               drawItemIcon(it,u,v);
               if(it.stackSize>1)fontRendererObj.drawStringWithShadow(""+it.stackSize,u+16-fontRendererObj.getStringWidth(""+it.stackSize),v+8,-1);
            }
         }
         GL11.glColor4f(1,1,1,1);
      }
      void drawRightCatalog(int mx,int my){
         int[] rp=rightRect();
         if(rp[2]<36)return;
         int rx=rp[0],ry=rp[1],rw=rp[2],rh=rp[3];
         GL11.glPushAttrib(1048575);GL11.glDisable(2929);GL11.glDisable(2896);
         drawRect(rx,ry,rx+rw,ry+rh,DarkPurpleStyle.PANEL_BG);
         drawRect(rx,ry,rx+1,ry+rh,UiTheme.BORDER_PIP);
         label("Блоки (@mod)",rx+5,ry+4,rw-8,UiTheme.TEXT_PRIMARY);
         if(bagSearch!=null)DarkPurpleStyle.field(bagSearch);
         int cols=rightCols(rw),rows=rightRows(rh),cap=cols*rows;
         int pages=Math.max(1,(filteredBlocks.size()+cap-1)/cap);
         if(bagPage>=pages)bagPage=pages-1;
         int start=bagPage*cap;
         for(int idx=0;idx<cap&&start+idx<filteredBlocks.size();idx++){
            int col=idx%cols,row=idx/cols;
            int u=rx+4+col*20,v=ry+34+row*20;
            boolean hov=mx>=u&&mx<u+18&&my>=v&&my<v+18;
            drawRect(u,v,u+18,v+18,hov?UiTheme.ACCENT_CYAN:UiTheme.BORDER_SUBTLE);
            drawRect(u+1,v+1,u+17,v+17,hov?UiTheme.BORDER_PIP:UiTheme.BG_INPUT);
            ItemStack st=filteredBlocks.get(start+idx).toItemStack();
            if(st!=null)drawItemIcon(st,u+1,v+1);
         }
         int by=ry+rh-18;
         sideKey(rx+4,by,18,14,"<",false);
         sideKey(rx+rw-22,by,18,14,">",false);
         String pt=(bagPage+1)+"/"+pages;
         fontRendererObj.drawString(pt,rx+(rw-fontRendererObj.getStringWidth(pt))/2,by+3,UiTheme.TEXT_MUTED);
         GL11.glPopAttrib();
      }
      public void drawScreen(int mx,int my,float f){
         super.drawScreen(mx,my,f);inventoryPanel(guiLeft,mx,my);drawRightCatalog(mx,my);
         int i=slot(mx,my);
         ItemStack rh=rightHit(mx,my);
         if(cursor!=null)drawItemIcon(cursor,mx-8,my-8);
         else if(i>=0&&get(i)!=null)renderToolTip(get(i),mx,my);
         else if(rh!=null)renderToolTip(rh,mx,my);
      }
   }
   private String inventoryHint="E · назад";
   private int group,light=1,weather; private long thunderAt;
   private final int[][] groups={{13,0,1,5,11,14,15,10},{12,22,2,4,3,6,7,20},{8,9,16,17,18,19,21}};
   private final String[] tabs={"Дії","Форми","Деталі"};
   private final String[] sky={"Ранок","День","Ніч","Ясно","Дощ","Грім"};
   private final String[] help={
      "Тримай ПКМ і веди прицілом, щоб малювати блоками. ЛКМ стирає.",
      "Затисни ПКМ і тягни лінію. Ctrl дозволяє змінювати висоту. Відпусти для побудови.",
      "Протягни від кута до кута, щоб звести вертикальну стіну завтовшки в один блок.",
      "З’єднує ребра обраного об’єму. Усередині блоки не змінюються.",
      "Заповнює прямокутний об’єм між початком і кінцем протягування.",
      "Затисни кнопку миші й веди по блоках, які треба стерти.",
      "Малює суцільний прямокутник на одній площині.",
      "Залишає лише периметр прямокутника.",
      "Вписує заповнене коло або овал у рамку.",
      "Будує контур кола або овалу без середини.",
      "ПКМ заповнює зв’язану ділянку одного матеріалу на шарі. ЛКМ очищає її.",
      "Клацни по блоку, щоб скопіювати його в активний слот редактора.",
      "Протягни між двома кутами, щоб виділити ділянку без зміни блоків.",
      "Вільний політ без будівництва. ПКМ відкриває скриню, ковадло або верстак.",
      "Вибери матеріал у слоті. Клік по зразку замінить усі такі блоки в схемі.",
      "ПКМ добудовує шар на вільній грані. До 256 суміжних блоків за один раз.",
      "Створює сходинки вздовж довшої сторони рамки.",
      "Будує арку на одну грань між нижніми кутами.",
      "Заповнює вертикальний циліндр у межах рамки.",
      "Створює оболонку верхньої половини еліпсоїда.",
      "Чергує ряди блоків та отвори з кроком у два блоки.",
      "Продовжує арку в глибину рамки, утворюючи тунель.",
      "Перетягни кут виділення. Протилежний кут залишається на місці."
   };
   private void followTool(){
      for(int g=0;g<groups.length;g++)for(int id:groups[g])if(id==brush){group=g;return;}
   }
   private int sideWidth(int left){return Math.max(40,Math.min(120,left-5));}
   private int rowH(){return Math.max(11,Math.min(26,(height-130)/8));}
   private int third(int x,int w){return Math.min(2,Math.max(0,x-3)/Math.max(1,(w-6)/3));}
   private void sideKey(int x,int y,int w,int h,String title,boolean on){
      DarkPurpleStyle.label(title,x,y,w,h,DarkPurpleStyle.plate(x,y,w,h,on?DarkPurpleStyle.CHOSEN:DarkPurpleStyle.NORMAL,true,false));
   }
   private void inventoryPanel(int left,int mx,int my){
      int w=sideWidth(left),c=(w-6)/3,h=rowH(),bottom=height-26;
      GL11.glPushAttrib(1048575);GL11.glDisable(2929);GL11.glDisable(2896);
      drawRect(0,0,w,bottom,DarkPurpleStyle.PANEL_BG);
      drawRect(w-1,0,w,bottom,UiTheme.BORDER_PIP);
      label("ANS AI Studio",5,5,w-7,UiTheme.TEXT_PRIMARY);
      sideKey(3,17,w/4-2,16,"<-",false);sideKey(w/4+2,17,w/4-2,16,"->",false);
      sideKey(w/2+1,17,w-w/2-4,16,(w<92?"×":"Політ ×")+walker.speed,false);
      String title=null,detail=null;
      for(int j=0;j<6;j++){
         String text=w<99?new String[]{"Ран","Ден","Ніч","Ясн","Дощ","Грім"}[j]:sky[j];
         sideKey(3+j%3*c,37+j/3*15,c-1,14,text,j==light||j==weather+3);
      }
      for(int j=0;j<3;j++)sideKey(3+j*c,71,c-1,16,w<105?new String[]{"Дії","Фор","Дет"}[j]:tabs[j],group==j);
      for(int i=0;i<groups[group].length;i++){
         int id=groups[group][i],y=90+i*h;
         sideKey(3,y,w-6,h-1,brushes[id],brush==id);
         if(mx>=2&&mx<w&&my>=y&&my<y+h){title=brushes[id];detail=help[id];}
      }
      if(mx>=0&&mx<w){
         if(my>=17&&my<33)title=mx<w/4?"Скасувати · Ctrl+Z":mx<w/2?"Повторити · Ctrl+Y":"Швидкість польоту · F";
         if(my>=37&&my<67){title=sky[(my-37)/15*3+third(mx,w)];detail="Лише у вікні схеми. Ігровий світ не змінюється.";}
         if(my>=71&&my<87)title=tabs[third(mx,w)];
      }
      label(inventoryHint,4,bottom-11,w-6,UiTheme.TEXT_MUTED);
      if(title!=null){
         int tw=Math.min(170,width-w-16);
         java.util.List lines=detail==null?java.util.Collections.emptyList():fontRendererObj.listFormattedStringToWidth(detail,tw-12);
         int th=19+lines.size()*11,tx=w+4,ty=Math.max(3,Math.min(my-6,height-th-4));
         drawRect(tx,ty,tx+tw,ty+th,DarkPurpleStyle.PANEL_BG);
         drawRect(tx,ty,tx+2,ty+th,UiTheme.ACCENT_CYAN);
         label(title,tx+6,ty+5,tw-10,UiTheme.ACCENT_CYAN);
         int yy=ty+17;for(Object line:lines){label(line.toString(),tx+6,yy,tw-10,UiTheme.TEXT_PRIMARY);yy+=11;}
      }
      GL11.glPopAttrib();
   }
   private void pickControl(int x,int y,int w){
      if(y>=17&&y<33){
         if(x<w/4)doc.undo();else if(x<w/2)doc.redo();else cycleFlight();
         cachedStats=StudioStats.compute(doc);
      }else if(y>=37&&y<67){
         if(y<52)light=third(x,w);else weather=third(x,w);
      }else if(y>=71&&y<87)group=third(x,w);
      else if(y>=90){
         int i=(y-90)/rowH();
         if(i<groups[group].length){toolChosen=true;brush=groups[group][i];inventoryHint=brushes[brush];}
      }
   }
   private boolean inventoryInput(int left){
      int x=Mouse.getEventX()*width/mc.displayWidth;
      int y=height-1-Mouse.getEventY()*height/mc.displayHeight;
      int w=sideWidth(left);
      if(x>=w||y>=height-26)return false;
      if(Mouse.getEventButtonState()&&Mouse.getEventButton()==0)pickControl(x,y,w);
      return true;
   }
   private static class Draft extends StudioDocument {
      final StudioDocument base;
      final java.util.BitSet cells=new java.util.BitSet();
      BlockEntry value;
      long stamp;
      Draft(StudioDocument src){super("Draft",1,1,1);base=src;}
      public int getWidth(){return base.getWidth();}
      public int getHeight(){return base.getHeight();}
      public int getLength(){return base.getLength();}
      public boolean inBounds(int x,int y,int z){return base.inBounds(x,y,z);}
      public int visibilityMask(){return base.visibilityMask();}
      public long revision(){return stamp;}
      int indexOf(int x,int y,int z){return (y*getLength()+z)*getWidth()+x;}
      public BlockEntry getBlock(int x,int y,int z){
         return inBounds(x,y,z)&&cells.get(indexOf(x,y,z))?value:base.getBlock(x,y,z);
      }
   }
   private Draft draft;
   private boolean drafting;
   private int[] draftEnd;
   private long draftRev;
   private StudioDocument scene(){
      if(stroke<0||brush==0||brush==5||brush==12||brush==22)return doc;
      if(draft==null||draft.base!=doc){draft=new Draft(doc);draftEnd=null;}
      if(draftEnd!=lastCell||draftRev!=doc.revision()){
         draft.cells.clear();draft.stamp++;
         draft.value=stroke==0?BlockEntry.AIR:activeBlock;
         drafting=true;
         try{drawStroke();}finally{drafting=false;}
         draftEnd=lastCell;draftRev=doc.revision();
      }
      return draft;
   }
   private void renderScene(StudioDocument view){
      int w=width,h=height;
      int top=light==0?0xff7d719b:light==1?0xff547fa6:0xff10142a;
      int bottom=light==0?0xffedac88:light==1?0xffb6d5e1:0xff2e3754;
      drawGradientRect(0,0,w,h,top,bottom);
      if(light==2&&weather==0)for(int i=0;i<80;i++){
         int x=Math.floorMod(i*197+(int)(-walker.yaw*w/80),w),y=Math.floorMod(i*i*71,h);
         drawRect(x,y,x+1,y+1,0x99e7ebff);
      }
      GL11.glPushAttrib(GL11.GL_DEPTH_BUFFER_BIT);
      GL11.glDepthMask(false);
      try{viewport3D.walk(view,walker);}finally{GL11.glPopAttrib();}
      GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);GL11.glDisable(GL11.GL_DEPTH_TEST);
      if(light!=1)drawRect(0,0,w,h,light==0?0x26ff9848:0x84081538);
      if(weather!=0){
         drawRect(0,0,w,h,weather==1?0x35304157:0x68303950);
         GL11.glEnable(GL11.GL_DEPTH_TEST);GL11.glDepthMask(false);
         GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glDisable(GL11.GL_LIGHTING);
         GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(770,771);
         GL11.glMatrixMode(GL11.GL_PROJECTION);GL11.glPushMatrix();GL11.glLoadIdentity();
         double span=.034*mc.displayWidth/mc.displayHeight;
         GL11.glFrustum(-span,span,-.034,.034,.05,1024);
         GL11.glMatrixMode(GL11.GL_MODELVIEW);GL11.glPushMatrix();GL11.glLoadIdentity();
         GL11.glRotatef(walker.pitch,1,0,0);GL11.glRotatef(walker.yaw,0,1,0);
         GL11.glTranslated(-walker.x,-walker.y-1.62,-walker.z);
         GL11.glLineWidth(1);GL11.glColor4f(.71f,.83f,1,.49f);
         double t=(System.currentTimeMillis()%60000)/1000.0;
         GL11.glBegin(GL11.GL_LINES);
         for(int dx=-9;dx<=9;dx++)for(int dz=-9;dz<=9;dz++){
            int x=(int)Math.floor(walker.x)+dx,z=(int)Math.floor(walker.z)+dz;
            int hash=(x*73856093)^(z*19349663);
            double floor=walker.y-9;
            if(x>=0&&z>=0&&x<view.getWidth()&&z<view.getLength()){
               for(int j=view.getHeight()-1;j>=0&&j>=floor;j--)if(!view.getBlock(x,j,z).isAir()){floor=j+1;break;}
            }
            for(int k=0;k<weather*2;k++){
               double f=t*(weather==1?.9:1.3)+(hash&1023)/1024.0+k*.227;
               double y=walker.y+11-(f-Math.floor(f))*20;
               if(y<=floor)continue;
               double u=x+.12+((hash>>10)&511)/700.,v=z+.12+((hash>>19)&511)/700.;
               GL11.glVertex3d(u,y,v);GL11.glVertex3d(u+.04,Math.max(floor,y-.36),v);
            }
         }
         GL11.glEnd();GL11.glPopMatrix();GL11.glMatrixMode(GL11.GL_PROJECTION);GL11.glPopMatrix();
         if(weather==2 && System.currentTimeMillis()>=thunderAt){
            thunderAt=System.currentTimeMillis()+12000;
            mc.getSoundHandler().playSound(net.minecraft.client.audio.PositionedSoundRecord.func_147674_a(new net.minecraft.util.ResourceLocation("ambient.weather.thunder"),1f));
         }
      }
      GL11.glPopAttrib();GL11.glDepthMask(true);GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
   }
   private void wandLayer(){
      int[] hit=aim(false),dest=aim(true);
      if(hit==null||dest==null){noticeWalk("Наведи на вільну грань");return;}
      int axis=-1;
      for(int j=0;j<3;j++)if(hit[j]!=dest[j]){if(axis!=-1)return;axis=j;}
      if(axis<0)return;
      int offset=dest[axis]-hit[axis];
      BlockEntry src=doc.getBlock(hit[0],hit[1],hit[2]);
      java.util.ArrayDeque<int[]> q=new java.util.ArrayDeque<>();
      java.util.HashSet<Integer> visited=new java.util.HashSet<>();
      q.add(hit);int count=0;
      doc.beginAction("Посох");
      while(!q.isEmpty()&&count<256){
         int[] p=q.remove();
         if(!doc.inBounds(p[0],p[1],p[2])||!visited.add((p[0]*doc.getHeight()+p[1])*doc.getLength()+p[2]))continue;
         if(!src.equals(doc.getBlock(p[0],p[1],p[2])))continue;
         int[] t=p.clone();t[axis]+=offset;
         if(!doc.inBounds(t[0],t[1],t[2])||!doc.getBlock(t[0],t[1],t[2]).isAir())continue;
         doc.setBlockWithHistory(t[0],t[1],t[2],src);count++;
         for(int j=0;j<3;j++)if(j!=axis)for(int sign=-1;sign<=1;sign+=2){
            int[] n=p.clone();n[j]+=sign;q.add(n);
         }
      }
      doc.commitAction();cachedStats=StudioStats.compute(doc);noticeWalk("Посох · "+count);
   }
   private void outline(int[] a,int[] b){
      GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
      GL11.glMatrixMode(GL11.GL_PROJECTION);GL11.glPushMatrix();GL11.glLoadIdentity();
      double w=.034*mc.displayWidth/mc.displayHeight;
      GL11.glFrustum(-w,w,-.034,.034,.05,1024);
      GL11.glMatrixMode(GL11.GL_MODELVIEW);GL11.glPushMatrix();GL11.glLoadIdentity();
      GL11.glRotatef(walker.pitch,1,0,0);GL11.glRotatef(walker.yaw,0,1,0);
      GL11.glTranslated(-walker.x,-walker.y-1.62,-walker.z);
      GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glDisable(GL11.GL_LIGHTING);
      GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(770,771);
      int[] lo=new int[3],hi=new int[3];
      for(int i=0;i<3;i++){lo[i]=Math.min(a[i],b[i]);hi[i]=Math.max(a[i],b[i])+1;}
      for(int pass=0;pass<2;pass++){
         GL11.glLineWidth(pass==0?5:2);
         if(pass==0)GL11.glColor4f(.05f,.03f,.1f,.85f);
         else if(stroke==0||brush==5)GL11.glColor4f(1,.38f,.28f,1);
         else GL11.glColor4f(.35f,1,.91f,1);
         GL11.glBegin(GL11.GL_LINES);
         for(int mask=0;mask<8;mask++)for(int bit=1;bit<=4;bit*=2)if((mask&bit)==0){
            int end=mask|bit;
            GL11.glVertex3d((mask&1)==0?lo[0]:hi[0],(mask&2)==0?lo[1]:hi[1],(mask&4)==0?lo[2]:hi[2]);
            GL11.glVertex3d((end&1)==0?lo[0]:hi[0],(end&2)==0?lo[1]:hi[1],(end&4)==0?lo[2]:hi[2]);
         }
         GL11.glEnd();
      }
      GL11.glPopMatrix();GL11.glMatrixMode(GL11.GL_PROJECTION);GL11.glPopMatrix();GL11.glPopAttrib();
   }
   private boolean shapeCell(int x,int y,int z,int[] lo,int[] hi){
      int width=hi[0]-lo[0]+1,height=hi[1]-lo[1]+1,depth=hi[2]-lo[2]+1;
      double dx=(2.0*x-hi[0]-lo[0])/width, dz=(2.0*z-hi[2]-lo[2])/depth;
      double dy=(y-lo[1]+.5)/height;
      double d=width>=depth?dx:dz;
      switch(brush){
         case 16: return y-lo[1]==(int)((d+1)*.5*height);
         case 17: case 21:
            double rr=d*d+dy*dy;
            return rr<=1 && rr>=1-2.5/Math.max(1,Math.min(Math.max(width,depth)*.5,height)) && (brush==21||(width>=depth?z==lo[2]:x==lo[0]));
         case 18:return dx*dx+dz*dz<=1;
         case 19:double r=dx*dx+dz*dz+dy*dy;return r<=1&&r>=1-3.0/Math.max(1,Math.min(Math.min(width,depth)*.5,height));
         case 20:return ((x-lo[0])%2==0&&width>1)||((y-lo[1])%2==0&&height>1)||((z-lo[2])%2==0&&depth>1);
         default:return true;
      }
   }
   private int brush=1, stroke=-1;
   private int[] anchor,lastCell;
   private int plane;
   private int[] projectDrag(){
      double yaw=Math.toRadians(walker.yaw),pitch=Math.toRadians(walker.pitch);
      double[] dir={Math.sin(yaw)*Math.cos(pitch),-Math.sin(pitch),-Math.cos(yaw)*Math.cos(pitch)};
      double[] eye={walker.x,walker.y+1.62,walker.z};
      double d=(anchor[plane]+0.5-eye[plane])/dir[plane];
      if(!Double.isFinite(d)||d<0||d>128)return null;
      int[] point=new int[3];
      for(int i=0;i<3;i++)point[i]=(int)Math.floor(eye[i]+dir[i]*d);
      return doc.inBounds(point[0],point[1],point[2])?point:null;
   }
   private final String[] brushes={"Пензель","Лінія","Стіна","Каркас","Куб","Гумка","Прямок.","Рамка","Коло","Кільце","Заливка","Піпетка","Виділення","Камера","Заміна","Посох","Сходи","Арка","Циліндр","Купол","Решітка","Тунель","Розмір"};
   private void rejectPreview(){
      pending=null;
      sourceDoc=null;
      manualPreview=false;
      activeTab=1;
      statusText="Відхилено · схему залишено без змін";
      rebuildControls();
      if(promptField!=null && lastPromptSent!=null) promptField.setText(lastPromptSent);
   }
   private boolean walkKey(int key){
      if(key==29||key==157||key==17||key==30||key==31||key==32||key==57||key==42||key==54||key>=200&&key<=208)return true;
      if(key==1 || key==65) {finishStroke();return false;}
      if(Keyboard.isRepeatEvent()) return true;
      finishStroke();
      if(key==56||key==184||key==18||key==15){
         openKit(0,"");
      } else if(key==19) brush=(brush+1)%brushes.length;
      else if(key==33) walker.speed=walker.speed==8?1:walker.speed*2;
      else if(key>=2 && key<=10) kitSlot(key-2);
      else if(key==44 && isCtrlKeyDown()) doc.undo();
      else if(key==21 && isCtrlKeyDown()) doc.redo();
      return true;
   }
   private int[] aim(boolean place){
      double yaw=Math.toRadians(walker.yaw), pitch=Math.toRadians(walker.pitch);
      double dx=Math.sin(yaw)*Math.cos(pitch), dy=-Math.sin(pitch), dz=-Math.cos(yaw)*Math.cos(pitch);
      int[] prior=null;
      for(int step=1;step<=320;step++){
         double d=step/20.0;
         int x=(int)Math.floor(walker.x+d*dx), y=(int)Math.floor(walker.y+1.62+d*dy), z=(int)Math.floor(walker.z+d*dz);
         if(!doc.inBounds(x,y,z)) continue;
         if(!doc.getBlock(x,y,z).isAir()) return place?prior:new int[]{x,y,z};
         if(y==0 && dy<0 && place && brush!=15) return new int[]{x,y,z};
         prior=new int[]{x,y,z};
      }
      return null;
   }
   private void sampleBlock(){
      finishStroke();
      int[] p=aim(false);
      if(p!=null){validHand=true;hotbarBlocks[activeHotbarSlot]=activeBlock=doc.getBlock(p[0],p[1],p[2]);kit[activeHotbarSlot]=activeBlock.toItemStack();}
   }
   private void beginStroke(int button){
      finishStroke();
      if(brush==13){if(button==1)interact();return;}
      if(!validHand && (button==1||brush==14) && brush!=15 && brush!=11 && brush!=22 && brush!=5 && brush!=12){
         noticeWalk("Вибери блок у швидкому слоті");return;
      }
      if(brush==14){
         int[] h=aim(false);
         if(h!=null&&!activeBlock.isAir()){
            BlockEntry src=doc.getBlock(h[0],h[1],h[2]);
            if(!src.equals(activeBlock)){int n=doc.replaceBlock(src,activeBlock);noticeWalk("Замінено · "+n);cachedStats=StudioStats.compute(doc);}
         }return;
      }
      if(brush==15){if(button==1)wandLayer();return;}
      if(brush==11){sampleBlock();return;}
      anchor=aim(button==1 && brush!=22 && brush!=5 && brush!=10 && brush!=12);
      if(anchor==null) return;
      if(brush==10){doc.floodFill3DLayer(anchor[0],anchor[1],anchor[2],button==0?BlockEntry.AIR:activeBlock);cachedStats=StudioStats.compute(doc);return;}
      int[] targetCell=anchor.clone();
      if(brush==22&&doc.hasSelection){
         int[] low={doc.selMinX,doc.selMinY,doc.selMinZ},high={doc.selMaxX,doc.selMaxY,doc.selMaxZ};
         for(int i=0;i<3;i++)anchor[i]=Math.abs(anchor[i]-low[i])<=Math.abs(anchor[i]-high[i])?high[i]:low[i];
      }
      stroke=button;
      plane=Math.abs(Math.sin(Math.toRadians(walker.yaw)))>0.707?0:2;
      if(Math.abs(walker.pitch)>45 && brush!=2)plane=1;
      lastCell=targetCell;
      doc.beginAction(brushes[brush]);
      if(brush==0||brush==5) put(anchor[0],anchor[1],anchor[2]);
   }
   private void put(int x,int y,int z){
      if(!doc.inBounds(x,y,z))return;
      if(drafting)draft.cells.set(draft.indexOf(x,y,z));
      else doc.setBlockWithHistory(x,y,z,stroke==0||brush==5?BlockEntry.AIR:activeBlock);
   }
   private void line(int[] a,int[] b){
      int steps=Math.max(1,Math.max(Math.abs(a[0]-b[0]),Math.max(Math.abs(a[1]-b[1]),Math.abs(a[2]-b[2]))));
      for(int i=0;i<=steps;i++){
         float t=(float)i/steps;
         put(Math.round(a[0]+t*(b[0]-a[0])),Math.round(a[1]+t*(b[1]-a[1])),Math.round(a[2]+t*(b[2]-a[2])));
      }
   }
   private void finishStroke(){
      if(stroke<0)return;
      drawStroke();
      stroke=-1;draftEnd=null;
      doc.commitAction();
      cachedStats=StudioStats.compute(doc);
   }
   private void drawStroke(){
      if(brush==1)line(anchor,lastCell);
      if(brush==12||brush==22)doc.setSelection(anchor[0],anchor[1],anchor[2],lastCell[0],lastCell[1],lastCell[2]);
      if(brush>=2&&brush<=4 || brush>=6&&brush<=9 || brush>=16&&brush<=21){
         int[] lo=new int[3],hi=new int[3];
         for(int i=0;i<3;i++){lo[i]=Math.min(anchor[i],lastCell[i]);hi[i]=Math.max(anchor[i],lastCell[i]);}
         if(brush==2){
            int axis=hi[0]-lo[0]>=hi[2]-lo[2]?2:0;
            lo[axis]=hi[axis]=anchor[axis];
         }
         for(int x=lo[0];x<=hi[0];x++)for(int y=lo[1];y<=hi[1];y++)for(int z=lo[2];z<=hi[2];z++){
            if(brush>=16&&!shapeCell(x,y,z,lo,hi))continue;
            int edges=(x==lo[0]||x==hi[0]?1:0)+(y==lo[1]||y==hi[1]?1:0)+(z==lo[2]||z==hi[2]?1:0);
            if(brush==8||brush==9){
               int[] pos={x,y,z};double dist=0, radius=Double.MAX_VALUE;
               for(int j=0;j<3;j++)if(j!=plane){
                  double rad=(hi[j]-lo[j]+1)*.5;
                  radius=Math.min(radius,rad);
                  double d=(pos[j]-(hi[j]+lo[j])*.5)/rad;dist+=d*d;
               }
               if(dist>1 || (brush==9 && Math.sqrt(dist)<1-1.25/radius))continue;
            }
            if((brush!=3&&brush!=7) || edges>=2)put(x,y,z);
         }
      }
   }
   private void updateDrag(){
      if(stroke>=0){
         if(!Mouse.isButtonDown(stroke))finishStroke();
         else {
            if(brush==1)plane=isCtrlKeyDown()?(Math.abs(Math.sin(Math.toRadians(walker.yaw)))>0.707?0:2):1;
            int[] next=brush==3||brush==4||brush==12||brush>=16?aim(stroke==1&&brush!=12&&brush!=22):projectDrag();
            if(next==null&&brush>=16)next=projectDrag();
            if(brush==1&&next==null&&!isCtrlKeyDown()){
               next=aim(stroke==1);if(next!=null)next[1]=anchor[1];
            }
            if(next!=null && !java.util.Arrays.equals(next,lastCell)){
               if(brush==0||brush==5)line(lastCell,next);
               lastCell=next;
            }
         }
      }
   }
   private void paintWalk(){
      int cx=width/2,cy=height/2,y=height-45;
      drawRect(cx-4,cy,cx+5,cy+1,0xDDF2F5F7);
      drawRect(cx,cy-4,cx+1,cy+5,0xDDF2F5F7);
      if(stroke>=0)outline(anchor,lastCell);

      else if(doc.hasSelection)outline(new int[]{doc.selMinX,doc.selMinY,doc.selMinZ},new int[]{doc.selMaxX,doc.selMaxY,doc.selMaxZ});
      else {int[] hit=aim(false);if(hit!=null)outline(hit,hit);}
      for(int i=0;i<9;i++){
         int x=cx-99+i*22;
         drawRect(x,y,x+21,y+21,i==activeHotbarSlot?UiTheme.BORDER_ACCENT:0xBC20272D);
         drawItemIcon(kit[i],x+2,y+2);
      }
      if(System.currentTimeMillis()<noteUntil)drawCenteredString(fontRendererObj,walkNote,cx,26,0xff9dffde);
            
      ItemStack hand=kit[activeHotbarSlot];
      if(brush==15&&wand(hand)){
         GL11.glPushMatrix();GL11.glTranslatef(width-78,y-50,0);GL11.glScalef(3,3,1);
         drawItemIcon(hand,0,0);GL11.glPopMatrix();
      }
      String name=brushes[brush]+(brush==15?" · до 256 блоків":validHand?" · "+activeBlock.getDisplayName():"");
      if(stroke>=0)name+="  "+(1+Math.abs(lastCell[0]-anchor[0]))+" × "+(1+Math.abs(lastCell[1]-anchor[1]))+" × "+(1+Math.abs(lastCell[2]-anchor[2]));
      drawCenteredString(fontRendererObj,name,cx,y-12,UiTheme.TEXT_PRIMARY);
      label(brush==13?"ПКМ · верстак, ковадло, скриня":"ПКМ тягнути · Ctrl висота · ЛКМ стерти · СКМ зразок",6,6,width-12,UiTheme.TEXT_MUTED);
   }

   private int overlay;
   private int restoreIndex;
   private File[] copies;
   private long nextBackup = System.currentTimeMillis() + 30000L;
   private long lastBackup = -1L;
   private StudioDocument backed;
   private StudioDocument doc;
   private int activeTab = 0;
   private int presetCategoryPage = 0;
   private int mode3D = 1;
   private ToolType activeTool = ToolType.BRUSH;
   private BlockEntry activeBlock;
   private final BlockEntry[] hotbarBlocks = new BlockEntry[10];
   private final boolean[] hotbarPinned = new boolean[10];
   private int activeHotbarSlot = 0;
   private final Viewport3DRenderer viewport3D = new Viewport3DRenderer();
   private boolean rotating3D = false;
   private boolean panning3D = false;
   private boolean stretching3D = false;
   private StudioDocument.Snapshot stretchSnapshot = null;
   private int stretchStartX = 0;
   private int stretchStartY = 0;
   private float stretchDirX = 1.0F;
   private float stretchDirY = 0.0F;
   private int lastMouseX = 0;
   private int lastMouseY = 0;
   private boolean building3D = false;
   private int buildStartX;
   private int buildStartY;
   private int buildStartZ;
   private int buildCurX;
   private int buildCurY;
   private int buildCurZ;
   private int buildDragStartMouseY = 0;
   private boolean replacePickerOpen = false;
   private boolean pickerForGenerator = false;
   private GuiTextField genTextField;
   private BlockEntry replaceTargetBlock = null;
   private GuiTextField pickerSearchField;
   private final List<BlockEntry> allBlocksCache = new ArrayList<>();
   private final List<String> modList = new ArrayList<>();
   private String selectedModFilter = "ALL";
   private int modScroll = 0;
   private int pickerPage = 0;
   private final List<BlockEntry> filteredBlocks = new ArrayList<>();
   private GuiTextField promptField;
   private GuiTextField aiNameField;
   private int promptHistoryCursor = -1;
   private int chatScroll = 0;
   private final LayerCanvas canvas = new LayerCanvas();
   private boolean flat;
   private final Viewport3DRenderer preview = new Viewport3DRenderer();
   private AiResult pending;
   private StudioDocument sourceDoc;
   private long sourceRevision;
   private boolean aiBusy = false;
   private boolean aiEditMode = false;
   private String lastPromptSent = "";
   private int activePaletteIdx = 0;
   private PrimitiveGenerator.PrimitiveType activePrimitive = PrimitiveGenerator.PrimitiveType.ARCH;
   private int primRadius = 6;
   private int primHeight = 10;
   private int primThickness = 1;
   private MultiblockLibrary.ModuleType activeModule = MultiblockLibrary.ModuleType.EBF;
   private boolean multiPassAi = true;
   private int presetCatIndex = 0;
   private int presetPage = 0;
   private GuiTextField presetSearchField;
   private List<OfflinePresetLibrary.PresetInfo> filteredPresets = new ArrayList<>();
   private GuiTextField saveNameField;
   private GuiTextField ollamaUrlField;
   private GuiTextField ollamaModelField;
   private GuiTextField geminiKeyField;
   private GuiTextField groqKeyField;
   private GuiTextField openRouterKeyField;
   private String statusText = "F6 Модулі   F7 Прогулянка   F8 Кеш   F9 Копії   /   Tab 2D–3D";
   private StudioStats cachedStats = null;
   private final AdvancedGenerators.Params genParams = new AdvancedGenerators.Params();
   private StudioDocument genPreviewDoc = null;
   private final Viewport3DRenderer genViewport = new Viewport3DRenderer();
   private GtnhComplexBuilder.ComplexType gtnhType = GtnhComplexBuilder.ComplexType.HANGAR;
   private int gtnhTierIdx = 2;
   private int gtnhScale = 2;
   private boolean gtnhMega = false;
   private GtnhComplexBuilder.ComplexResult gtnhResult = null;
   private final Viewport3DRenderer gtnhViewport = new Viewport3DRenderer();
   private String hoveredPresetId = null;
   private StudioDocument hoveredPresetDoc = null;
   private final Viewport3DRenderer presetPreviewViewport = new Viewport3DRenderer();
   private int genBlockIdx = 0;
   private boolean showApiKeys = false;
   private int genReplaceIdx = 0;
   private int presetScaleIdx = 0;
   private static final String[] PRESET_SCALES = new String[]{"×1", "×1.5", "×2"};
   private static final String[] RANDOM_NAMES = new String[]{
      "Nordic_Keep", "Helios_Base", "Cyber_Vault", "Titan_Hangar", "Nova_Dome", "Emerald_Lab", "Solar_Foundry", "Atlas_Depot", "Astra_Tower", "Frost_Citadel"
   };
   private static final String[] GEN_BLOCKS = new String[]{
      "minecraft:planks:1",
      "minecraft:stonebrick",
      "minecraft:quartz_block",
      "minecraft:obsidian",
      "minecraft:stained_glass:3",
      "minecraft:stained_hardened_clay:11",
      "minecraft:iron_block",
      "minecraft:gold_block",
      "gregtech:gt.blockcasings1:11",
      "chisel:factoryblock",
      "minecraft:glowstone"
   };
   private StudioStats previewStats;
   private StudioLayout layout;
   private int inspector;
   private boolean focusMode;
   private long clearUntil;
   private long statsRevision = -1L;
   private StudioDocument statsSource;
   private boolean orbitPreview;
   private boolean manualPreview;
   private int factoryPage;
   private int shapePage;
   private long ansPatchClearUntil;

   private Path folder() {
      return this.mc.mcDataDir.toPath().resolve("config/ans_ai_studio/recovery");
   }

   private void backup() {
      if (!Recovery.busy && !this.stretching3D && !this.building3D && (this.doc != this.backed || this.doc.revision() != this.lastBackup)) {
         Recovery.save(this.folder(), this.doc);
         this.backed = this.doc;
         this.lastBackup = this.doc.revision();
      }
   }

   private int unit() {
      return Math.min(38, Math.min((this.width - 132) / 8, (this.height - 62) / 8));
   }

   private void modalKey(int index) {
      if (index == 1 || index == this.overlay) {
         this.overlay = 0;
         if (walker!=null) { Mouse.setGrabbed(false); finishStroke(); walker=null;draft=null;  cachedStats=StudioStats.compute(doc); rebuildControls(); }
      } else if (this.overlay != 65) {
         boolean flag = index == 28 || index == 156;
         StudioDocument studioDocument = null;
         if (this.overlay == 67) {
            if (this.copies.length == 0) {
               return;
            }

            if (index == 200) {
               this.restoreIndex = Math.floorMod(this.restoreIndex - 1, this.copies.length);
            }

            if (index == 208) {
               this.restoreIndex = (this.restoreIndex + 1) % this.copies.length;
            }

            if (flag) {
               try {
                  studioDocument = Recovery.read(this.copies[this.restoreIndex]);
               } catch (Exception exception) {
                  this.overlay = 0;
                  this.statusText = "Копія пошкоджена або бракує блоків. Обери іншу.";
                  return;
               }
            }
         } else {
            if (index == 200) {
               this.modules.z = (this.modules.z + 7) % 8;
            }

            if (index == 208) {
               this.modules.z = (this.modules.z + 1) % 8;
            }

            if (index == 203) {
               this.modules.x = (this.modules.x + 7) % 8;
            }

            if (index == 205) {
               this.modules.x = (this.modules.x + 1) % 8;
            }

            if (index >= 2 && index <= 6) {
               this.modules.cells[this.modules.x][this.modules.z] = index - 2 + 1;
            }

            if (index == 211 || index == 11) {
               this.modules.cells[this.modules.x][this.modules.z] = 0;
            }

            if (flag) {
               studioDocument = this.modules.build();
            }
         }

         if (studioDocument != null) {
            this.backup();
            this.doc.clearSelection();
            this.doc.acceptGenerated(studioDocument);
            this.doc.activeLayer = 0;
            this.overlay = 0;
            this.flat = false;
            this.viewport3D.sliceMode = false;
            this.shortcut(132);
            this.rebuildControls();
            this.statusText = "Відкрито " + this.doc.getName() + "   /   Ctrl+Z — повернути попередню сцену";
         }
      }
   }

   private void modalDraw() {
      DarkPurpleStyle.backdrop(this.width, this.height);
      if (this.walker != null) {
         if (org.lwjgl.opengl.Display.isActive() && Mouse.isGrabbed()) {
            walker.yaw += Mouse.getDX() * 0.15f;
            walker.pitch = Math.max(-88f, Math.min(88f, walker.pitch - Mouse.getDY() * 0.15f));
         }
         updateDrag();renderScene(scene());
         paintWalk();
         drawRect(0, this.height - 19, this.width, this.height, UiTheme.BG_HEADER);
         this.label("E/Tab Інвентар · R Інструмент · F ×" + walker.speed + "   ·   Esc  Назад", 6, height-14,width-10,UiTheme.TEXT_MUTED);
      } else {
         if (this.overlay == 67) {
            this.label("Відновлення   /   ↑ ↓    " + (this.copies.length == 0 ? "Копій ще немає" : ""), 12, 12, this.width - 24, UiTheme.ACCENT_CYAN);

            for (int index = 0; index < this.copies.length; index++) {
               int index2 = 34 + 19 * index;
               if (this.restoreIndex == index) {
                  drawRect(9, index2 - 4, this.width - 9, index2 + 12, DarkPurpleStyle.SELECTED);
               }

               this.label(
                  new SimpleDateFormat("dd.MM.yyyy     HH:mm:ss").format(new Date(this.copies[index].lastModified()))
                     + "     "
                     + this.copies[index].length()
                     + " B",
                  16,
                  index2,
                  this.width - 32,
                  UiTheme.TEXT_PRIMARY
               );
            }
         } else {
            int unit2 = this.unit();
            int index9 = 20 + unit2 * 8;
            this.label("Модулі   /   16 × 16   /   ЛКМ змінити   ПКМ стерти", 10, 10, this.width - 20, UiTheme.ACCENT_CYAN);

            for (int index3 = 0; index3 < 8; index3++) {
               for (int index4 = 0; index4 < 8; index4++) {
                  int index5 = 10 + index3 * unit2;
                  int index6 = 30 + index4 * unit2;
                  int index7 = this.modules.cells[index3][index4];
                  int index8 = unit2 / 2;
                  drawRect(index5, index6, index5 + unit2 - 1, index6 + unit2 - 1, index3 == this.modules.x && index4 == this.modules.z ? UiTheme.BORDER_PIP : UiTheme.BG_CARD);
                  if (Modules.port(index7, true)) {
                     drawRect(index5, index6 + index8 - 2, index5 + unit2, index6 + index8 + 2, UiTheme.ACCENT_CYAN);
                  }

                  if (Modules.port(index7, false)) {
                     drawRect(index5 + index8 - 2, index6, index5 + index8 + 2, index6 + unit2, UiTheme.ACCENT_CYAN);
                  }

                  if (index7 == 1 || index7 == 5) {
                     drawRect(index5 + 3, index6 + 3, index5 + unit2 - 3, index6 + unit2 - 3, index7 == 1 ? UiTheme.ACCENT_GREEN : UiTheme.ACCENT_AMBER);
                  }

                  if (index7 > 0) {
                     this.label("" + index7, index5 + index8 - 3, index6 + index8 - 4, unit2, -1);
                  }
               }
            }

            for (int index10 = 0; index10 < 6; index10++) {
               this.label(index10 + "  " + Modules.names[index10], index9, 35 + 18 * index10, this.width - index9, UiTheme.TEXT_PRIMARY);
            }
         }

         this.label("Enter — замінити сцену    /    Esc — назад", 10, this.height - 17, this.width - 20, UiTheme.ACCENT_AMBER);
      }
   }

   private boolean cloud() {
      return StudioConfig.aiProvider == AiProvider.CLOUDFLARE;
   }

   private boolean lm() {
      return StudioConfig.aiProvider == AiProvider.LM;
   }

   private boolean cpp() {
      return StudioConfig.aiProvider == AiProvider.CPP;
   }

   private void warnLocal(String text2) {
      if (StudioConfig.chatWarnings && this.mc.thePlayer != null) {
         this.mc.thePlayer.addChatMessage(new ChatComponentText("[ANS AI Studio] " + text2));
      }
   }

   private boolean custom() {
      return StudioConfig.aiProvider == AiProvider.CUSTOM;
   }

   private void saveSettings() {
      StudioConfig.sync(true);
   }

   private void startRequest() {
      this.aiBusy = true;
      this.sourceDoc = this.doc;
      this.sourceRevision = this.doc.revision();
   }

   public boolean aiRequestPending() {
      return this.aiBusy || this.pending != null;
   }

   public void previewResult(AiResult aiResult) {
      if (aiResult != null && aiResult.document != null && !this.aiRequestPending()) {
         this.activeTab = 1;
         this.startRequest();
         this.aiBusy = false;
         this.offer(aiResult);
         if (this.mc.currentScreen == this) {
            this.rebuildControls();
         }
      }
   }

   private void offer(AiResult aiResult) {
      this.pending = aiResult;
      this.manualPreview = false;
      this.preview.zoom = 1.0F;
      this.preview.pitch = 28.0F;
      this.statusText = "Перегляд у вкладці AI · " + aiResult.source;
      if (aiResult.message.contains(" → ")) {
         this.warnLocal(aiResult.message.split(" → ")[0]);
      }

      CHAT_LOG.add(new GuiAnsStudio.ChatEntry(false, "[" + aiResult.source + "] " + aiResult.message, UiTheme.ACCENT_GREEN));
   }

   public GuiAnsStudio(StudioDocument studioDocument) {
      this(studioDocument, 0);
   }

   public GuiAnsStudio(StudioDocument studioDocument, int index) {
      this.doc = studioDocument != null ? studioDocument : ClientProxy.getActiveDocument();
      this.activeTab = Math.max(0, Math.min(5, index));
      this.initHotbar();
      this.activeBlock = this.hotbarBlocks[0];
      this.cachedStats = StudioStats.compute(this.doc);
      if (CHAT_LOG.isEmpty()) {
         List<StudioPersistence.SavedChatLine> chat = StudioPersistence.loadChat();
         if (!chat.isEmpty()) {
            for (StudioPersistence.SavedChatLine savedChatLine : chat) {
               CHAT_LOG.add(new GuiAnsStudio.ChatEntry(savedChatLine.isUser, savedChatLine.text, savedChatLine.color));
               if (savedChatLine.isUser && savedChatLine.text.startsWith("Ти: ")) {
                  PROMPT_HISTORY.add(savedChatLine.text.substring(4));
               }
            }
         } else {
            CHAT_LOG.add(
               new GuiAnsStudio.ChatEntry(false, "Опиши будівлю та розміри X × Y × Z. Для роботи без мережі обери Offline Presets.", UiTheme.ACCENT_CYAN)
            );
         }
      }
   }

   private void initHotbar() {
      String[] string = new String[]{
         "minecraft:stonebrick",
         "minecraft:iron_block",
         "minecraft:obsidian",
         "minecraft:quartz_block",
         "minecraft:glass",
         "minecraft:glowstone",
         "minecraft:planks",
         "minecraft:log",
         "minecraft:cobblestone",
         "minecraft:brick_block"
      };

      for (int index = 0; index < 10; index++) {
         this.hotbarBlocks[index] = BlockEntry.parse(string[index]);
         this.hotbarPinned[index] = false;
      }
   }

   private void ensureAllBlocksCache() {
      if (this.allBlocksCache.isEmpty()) {
         LinkedHashSet linkedHashSet = new LinkedHashSet();
         linkedHashSet.add("ALL");

         java.util.Set<BlockEntry> unique = new java.util.LinkedHashSet<>();
         try {
            Object items=Class.forName("codechicken.nei.ItemList").getField("items").get(null);
            if(items instanceof java.util.List) for(Object o:((java.util.List<?>)items).toArray()) {
               if(!(o instanceof ItemStack))continue;
               ItemStack item=(ItemStack)o;
               if(item.hasTagCompound() || item.getItemDamage()<0 || item.getItemDamage()>15) continue;
               Block block=Block.getBlockFromItem(item.getItem());
               if(block!=null && block!=Blocks.air)unique.add(new BlockEntry(block,item.getItemDamage()));
            }
         } catch(ReflectiveOperationException | LinkageError | RuntimeException ignored) {}
         for(Object o:GameData.getBlockRegistry()){
            if(!(o instanceof Block)||o==Blocks.air)continue;
            Block block=(Block)o;
            try {
               BlockEntry basic=new BlockEntry(block,0);
               ItemStack item=basic.toItemStack();
               if(item==null)continue;
               unique.add(basic);
               java.util.List<ItemStack> variants=new java.util.ArrayList<>();
               block.getSubBlocks(item.getItem(), net.minecraft.creativetab.CreativeTabs.tabAllSearch, variants);
               for(ItemStack stack:variants)
                  if(stack!=null && !stack.hasTagCompound() && stack.getItemDamage()>0 && stack.getItemDamage()<16)
                     unique.add(new BlockEntry(block,stack.getItemDamage()));
            } catch (RuntimeException | LinkageError ignored) {}
         }
         for(BlockEntry entry:unique){allBlocksCache.add(entry);linkedHashSet.add(entry.getModId());}
         this.modList.clear();
         this.modList.addAll(linkedHashSet);
         Collections.sort(this.modList.subList(1, this.modList.size()));
         this.updateFilteredBlocks(this.pickerSearchField != null ? this.pickerSearchField.getText() : "");
      }
   }

   private void updateFilteredBlocks(String text2) {
      this.filteredBlocks.clear();
      String text3 = text2 == null ? "" : text2.trim().toLowerCase();
      String text4 = null;
      if (text3.startsWith("@")) {
         int indexOf2 = text3.indexOf(32);
         if (indexOf2 > 1) {
            text4 = text3.substring(1, indexOf2);
            text3 = text3.substring(indexOf2 + 1).trim();
         } else {
            text4 = text3.substring(1);
            text3 = "";
         }
      }

      for (BlockEntry blockEntry : this.allBlocksCache) {
         if (("ALL".equals(this.selectedModFilter) || blockEntry.getModId().equalsIgnoreCase(this.selectedModFilter))
            && (text4 == null || blockEntry.getModId().toLowerCase().contains(text4))
            && (text3.isEmpty() || blockEntry.getDisplayName().toLowerCase().contains(text3) || blockEntry.registryName.toLowerCase().contains(text3))) {
            this.filteredBlocks.add(blockEntry);
         }
      }

      this.pickerPage = 0;
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void initGui() {
      this.activeTab = GuiPresetCatalog.normalizeTab(this, this.activeTab);
      super.initGui();
      this.cachedStats = StudioStats.compute(this.doc);
      Keyboard.enableRepeatEvents(true);
      if (this.genPreviewDoc == null) {
         this.genPreviewDoc = AdvancedGenerators.generate(this.genParams);
      }

      this.rebuildControls();
      GuiPresetCatalog.resize(this);
   }

   private void notifyWalkDisabled() {
      this.statusText = "§bЗануритись у схему: §eВ розробці";
      if (this.mc != null && this.mc.thePlayer != null) {
         this.mc.thePlayer.addChatMessage(new ChatComponentText("§e[ANS Studio]§f Режим «Зануритись у схему» тимчасово закритий — §bВ розробці§f."));
      }
   }

   // Walk mode ships only in the universal JAR (the side JARs carry a marker file).
   static final boolean WALK_ENABLED = GuiAnsStudio.class.getResource("/ans-client-only") == null;

   private void startWalk() {
      if (!WALK_ENABLED) { notifyWalkDisabled(); return; }
      finishStroke();
      if (walker == null) walker = new Walk(doc);
      walker.resetTime();
      overlay = 65;
      rebuildControls();
      Mouse.setGrabbed(true);
   }

   public void onGuiClosed() {
      if(inBag)return;
      if (walker != null) { finishStroke(); Mouse.setGrabbed(false); walker = null; overlay = 0; }
      EditorSidebarTools.cancel(this.doc);
      GuiPresetCatalog.close(this);
      if (this.doc != null && this.doc.dirty) {
         this.backup();
      }

      if (this.flat) {
         this.canvas.release(this.doc);
      }

      if (this.stretching3D && this.stretchSnapshot != null) {
         this.doc.restoreSnapshot(this.stretchSnapshot);
      }

      this.doc.commitAction();
      Keyboard.enableRepeatEvents(false);
      super.onGuiClosed();
   }

   private void rebuildControls() {
      this.buttonList.clear();

      for (StudioLayout.Control control2 : StudioLayout.header(this.width)) {
         UiTheme.FlatButton flatButton = new UiTheme.FlatButton(control2, this.activeTab == control2.id - 1);
         if (control2.id == 2 && (this.pending != null || this.aiBusy)) {
            flatButton.displayString = this.aiBusy ? "AI ..." : "AI +";
         }

         this.buttonList.add(flatButton);
      }

      this.saveNameField = null;
      if (this.activeTab == 0) {
         this.layout = new StudioLayout(this.width, this.height, this.focusMode, this.flat, this.inspector);
         this.viewport3D.showHandles = this.mode3D == 2;
         int[] area = this.layout.view;
         int walkWidth = Math.min(146, area[2] - 8);
         if (walkWidth > 20) {
            this.addFlat(8891, area[0]+4, area[1]+4, walkWidth, 17, !WALK_ENABLED ? "В розробці" : "Зануритись у схему", false, WALK_ENABLED ? UiTheme.TEXT_MUTED : UiTheme.TEXT_DIM);
            if (!this.buttonList.isEmpty()) {
               ((GuiButton)this.buttonList.get(this.buttonList.size() - 1)).enabled = WALK_ENABLED;
            }
         }

         for (StudioLayout.Control control3 : this.layout.controls) {
            this.buttonList.add(new UiTheme.FlatButton(control3, this.selected(control3.id)));
         }

         if (!this.focusMode && this.inspector == 2) {
            this.saveNameField = new GuiTextField(this.fontRendererObj, this.layout.fieldX, 81, this.layout.fieldW, this.layout.step - 2);
            this.saveNameField.setMaxStringLength(64);
            this.saveNameField.setText(this.doc.getName());
         }

         if (this.replacePickerOpen && this.activeTab == 0) {
            int[] pickerRect = this.getPickerRect();
            this.buttonList.clear();
            this.pickerSearchField = new GuiTextField(this.fontRendererObj, pickerRect[0] + 12, pickerRect[1] + 28, pickerRect[2] - 122, 17);
            this.pickerSearchField.setMaxStringLength(64);
            this.pickerSearchField.setFocused(true);
            this.addFlat(600, pickerRect[0] + pickerRect[2] - 102, pickerRect[1] + pickerRect[3] - 26, 92, 18, "Скасувати", false, UiTheme.ACCENT_RED);
            this.addFlat(601, pickerRect[0] + 12, pickerRect[1] + pickerRect[3] - 26, 30, 18, "<", false, UiTheme.ACCENT_CYAN);
            this.addFlat(602, pickerRect[0] + 46, pickerRect[1] + pickerRect[3] - 26, 30, 18, ">", false, UiTheme.ACCENT_CYAN);
            this.addFlat(603, pickerRect[0] + 82, pickerRect[1] + pickerRect[3] - 26, 66, 18, "Всі моди", "ALL".equals(this.selectedModFilter), UiTheme.ACCENT_AMBER);
         }
      } else if (this.activeTab == 1) {
         this.aiControls();
      } else if (this.activeTab == 2) {
         byte value2 = 16;
         String text2 = this.presetSearchField == null ? "" : this.presetSearchField.getText();
         this.presetSearchField = new GuiTextField(this.fontRendererObj, value2, 38, 180, 17);
         this.presetSearchField.setMaxStringLength(48);
         this.presetSearchField.setText(text2);
         this.refreshFilteredPresets();
         int min2 = Math.min(6, Math.max(3, (this.width - 80) / 65));
         int index = (LocalPresets.categories().length + min2 - 1) / min2;
         this.presetCategoryPage = Math.min(index - 1, Math.max(0, this.presetCategoryPage));
         int index2 = (this.width - 80) / min2;
         this.addFlat(1301, value2, 60, 20, 17, "<", false, UiTheme.ACCENT_AMBER);
         this.addFlat(1302, this.width - value2 - 20, 60, 20, 17, ">", false, UiTheme.ACCENT_AMBER);

         for (int index3 = 0; index3 < min2; index3++) {
            int index4 = this.presetCategoryPage * min2 + index3;
            if (index4 >= LocalPresets.categories().length) {
               break;
            }

            this.addFlat(
               350 + index4, value2 + 23 + index3 * index2, 60, index2 - 2, 17, LocalPresets.categories()[index4], index4 == this.presetCatIndex, UiTheme.ACCENT_AMBER
            );
         }

         this.addFlat(1303, this.width - value2 - 80, 38, 80, 17, "Імпорт", false, UiTheme.ACCENT_CYAN);
         int index7 = (this.width - 32) / 5;
         int[] intArray = new int[]{390, 391, 397, 20, 22, 392, 393, 394, 395, 396};
         String[] string = new String[]{
            "<", ">", PRESET_SCALES[this.presetScaleIdx], "В Schem", "Зберегти", "BOM", "Палітра", "+ Палітра", "BOM чат", "AI Стиль"
         };

         for (int index5 = 0; index5 < intArray.length; index5++) {
            this.addFlat(
               intArray[index5],
               value2 + index5 % 5 * index7,
               this.height - 60 + 19 * (index5 / 5),
               index7 - 3,
               17,
               string[index5],
               false,
               index5 < 5 ? UiTheme.ACCENT_CYAN : UiTheme.ACCENT_AMBER
            );
         }
      } else if (this.activeTab == 4) {
         this.modelControls(false);
         if (this.replacePickerOpen) {
            int[] pickerRect2 = this.getPickerRect();
            this.buttonList.clear();
            this.pickerSearchField = new GuiTextField(this.fontRendererObj, pickerRect2[0] + 12, pickerRect2[1] + 28, pickerRect2[2] - 122, 17);
            this.pickerSearchField.setMaxStringLength(64);
            this.pickerSearchField.setFocused(true);
            this.addFlat(600, pickerRect2[0] + pickerRect2[2] - 102, pickerRect2[1] + pickerRect2[3] - 26, 92, 18, "Скасувати", false, UiTheme.ACCENT_RED);
            this.addFlat(601, pickerRect2[0] + 12, pickerRect2[1] + pickerRect2[3] - 26, 30, 18, "<", false, UiTheme.ACCENT_CYAN);
            this.addFlat(602, pickerRect2[0] + 46, pickerRect2[1] + pickerRect2[3] - 26, 30, 18, ">", false, UiTheme.ACCENT_CYAN);
            this.addFlat(603, pickerRect2[0] + 82, pickerRect2[1] + pickerRect2[3] - 26, 66, 18, "Всі моди", "ALL".equals(this.selectedModFilter), UiTheme.ACCENT_AMBER);
         }
      } else if (this.activeTab == 5) {
         if (this.gtnhResult == null) {
            this.gtnhResult = GtnhComplexBuilder.build(this.gtnhType, this.gtnhScale, this.gtnhMega);
         }

         this.modelControls(true);
      } else if (this.activeTab == 3) {
         int max2 = Math.max(12, (this.width - 490) / 2);
         int index6 = (this.width - 2 * max2 - 5) / 2;
         this.addFlat(400, max2, 78, index6, 20, "AI-провайдери", false, UiTheme.ACCENT_CYAN);
         this.addFlat(
            407, max2 + index6 + 5, 78, index6, 20, "Обертання: " + (StudioConfig.spinPreview ? "ON" : "OFF"), StudioConfig.spinPreview, UiTheme.ACCENT_CYAN
         );
         this.addFlat(
            401,
            max2,
            103,
            index6,
            20,
            "Авто-пуш: " + (StudioConfig.autoPushToSchematica ? "ON" : "OFF"),
            StudioConfig.autoPushToSchematica,
            UiTheme.ACCENT_GREEN
         );
         this.addFlat(
            408, max2 + index6 + 5, 103, index6, 20, "Чат гри: " + (StudioConfig.chatWarnings ? "ON" : "OFF"), StudioConfig.chatWarnings, UiTheme.ACCENT_CYAN
         );
         this.addFlat(1304, max2, 128, index6, 20, "Теми й продуктивність", false, UiTheme.ACCENT_CYAN);
         this.addFlat(403, max2 + index6 + 5, 128, index6, 20, "Клавіші", false, UiTheme.ACCENT_CYAN);
         this.addFlat(8892,max2+index6+5,153,index6,20,"Яскравість і кольори",false,UiTheme.ACCENT_CYAN);
         this.addFlat(402, max2, 153, index6, 20, "Зберегти", true, UiTheme.ACCENT_CYAN);
      }
   }

   private void addFlat(int index, int index2, int index3, int index4, int index5, String text2, boolean flag, int index6) {
      UiTheme.FlatButton flatButton = new UiTheme.FlatButton(index, index2, index3, index4, index5, text2, index6);
      flatButton.active = flag;
      if (index == 200 || index == 218 || index == 863 || index == 925 || index == 402) {
         flatButton.kind = 3;
      }

      if (index >= 350 && index < 350 + LocalPresets.categories().length
         || index >= 7000 && index < 7000 + AdvancedGenerators.GenType.values().length
         || index >= 5000 && index < 5252) {
         flatButton.kind = 1;
      }

      this.buttonList.add(flatButton);
   }

   private String shortModel(String text2) {
      return text2 == null ? "" : text2.replace("gemini-", "").replace("-preview", "");
   }

   private int presetColumns() {
      return this.width < 520 ? 1 : 2;
   }

   private int presetCount() {
      return this.presetColumns() * Math.max(1, Math.min(6, (this.height - 144) / 44));
   }

   private int cardWidth() {
      return (this.width - 32 - (this.width < 520 ? 132 : 210)) / this.presetColumns();
   }

   private void refreshFilteredPresets() {
      this.hoveredPresetDoc = null;
      this.hoveredPresetId = null;
      String text2 = LocalPresets.categories()[this.presetCatIndex];
      String text3 = this.presetSearchField != null ? this.presetSearchField.getText() : "";
      this.filteredPresets = LocalPresets.filter(text2, text3);
      int max2 = Math.max(0, (this.filteredPresets.size() - 1) / this.presetCount());
      if (this.presetPage > max2) {
         this.presetPage = max2;
      }
   }

   private int pickerColumns() {
      return Math.max(1, Math.min(9, (this.getPickerRect()[2] - 120) / 32));
   }

   private int pickerCount() {
      return this.pickerColumns() * Math.max(1, Math.min(4, (this.getPickerRect()[3] - 78) / 32));
   }

   private int[] getPickerRect() {
      int min2 = Math.min(440, this.width - 36);
      int min3 = Math.min(230, this.height - 48);
      return new int[]{(this.width - min2) / 2, (this.height - min3) / 2, min2, min3};
   }

   private int[] getViewport3DRect() {
      return this.layout.view;
   }

   private boolean selected(int index) {
      if (EditorSidebarTools.hideNativeSelect(this.doc, index)) {
         return false;
      } else if (EditorSidebarTools.highlighted(this.doc, index)) {
         return true;
      } else if (index >= 1010 && index <= 1012) {
         return this.inspector == index - 1010;
      } else if (index >= 100 && index < 110) {
         return (this.flat || this.mode3D == 1) && this.activeTool.ordinal() == index - 100;
      } else {
         switch (index) {
            case 130:
               return this.viewport3D.sliceMode;
            case 131:
               return this.viewport3D.showAxes;
            case 133:
               return this.viewport3D.useRealTextures;
            case 134:
               return this.doc.symmetryX;
            case 135:
               return this.doc.symmetryZ;
            case 140:
               return this.mode3D == 0;
            case 142:
               return this.mode3D == 2;
            case 143:
               return this.mode3D == 3;
            case 726:
               return this.flat;
            case 727:
               return StudioConfig.showOnionSkin;
            case 1005:
               return this.focusMode;
            case 1006:
               return StudioConfig.showGrid;
            default:
               return false;
         }
      }
   }

   private void setView(int index) {
      this.viewport3D.yaw = index == 1003 ? 90.0F : (index == 1004 ? 45.0F : (index == 132 ? 38.0F : 0.0F));
      this.viewport3D.pitch = index == 1001 ? 90.0F : (index == 1004 ? 35.264F : (index == 132 ? 28.0F : 0.0F));
      this.viewport3D.panX = this.viewport3D.panY = 0.0F;
      this.viewport3D.zoom = 1.0F;
      if (this.flat) {
         this.canvas.reset();
      }
   }

   private void shortcut(int index) {
      this.actionPerformed(new GuiButton(index, 0, 0, 1, 1, ""));
   }

   void newProject(StudioDocument studioDocument) {
      this.viewport3D.resetInspection();
      Arrays.fill(this.doc.layerVisible, true);
      Arrays.fill(this.doc.layerLocked, false);
      this.doc.clearSelection();
      this.doc.acceptGenerated(studioDocument);
      this.doc.activeLayer = 0;
      this.cachedStats = StudioStats.compute(this.doc);
      this.inspector = 0;
      this.focusMode = false;
      this.flat = false;
      this.activeTool = ToolType.BRUSH;
      this.mode3D = 1;
      this.canvas.reset();
      this.setView(132);
      this.statusText = "Новий проєкт   /   " + this.doc.getName();
   }

   private void openPalette() {
      this.ensureAllBlocksCache();
      this.selectedModFilter = "ALL";
      this.modScroll = 0;
      this.updateFilteredBlocks("");
      this.pickerForGenerator = false;
      this.replaceTargetBlock = null;
      this.replacePickerOpen = true;
      this.rebuildControls();
   }

   private void label(String text2, int index, int index2, int index3, int index4) {
      if (index3 > 0) {
         this.fontRendererObj.drawString(this.fontRendererObj.trimStringToWidth(text2, index3), index, index2, index4, false);
      }
   }

   private void drawWorkspace(int index, int index2) {
      StudioLayout layout2 = this.layout;
      int[] view2 = layout2.view;
      drawRect(0, 27, this.width, 52, UiTheme.BG_PANEL);
      drawRect(0, 52, this.width, layout2.barY, UiTheme.BORDER_SUBTLE);
      drawRect(view2[0], view2[1], layout2.panel, layout2.barY - 1, UiTheme.BG_BACKDROP);
      if (!layout2.focused) {
         drawRect(0, 53, layout2.left, layout2.barY - 1, UiTheme.BG_PANEL);
         drawRect(layout2.panel, 53, this.width, layout2.barY - 1, UiTheme.BG_PANEL);
         if (layout2.labels) {
            this.label("ІНСТРУМЕНТИ", 9, 59, layout2.left - 12, UiTheme.TEXT_DIM);
         }

         if (this.inspector == 0) {
            int fieldX2 = layout2.fieldX;
            int fieldW2 = layout2.fieldW;
            this.label(
               this.doc.getWidth() + " × " + this.doc.getHeight() + " × " + this.doc.getLength(),
               fieldX2 + 3,
               81 + (layout2.step - 8) / 2,
               fieldW2 - 4,
               UiTheme.TEXT_PRIMARY
            );
            String text2 = "Y  " + this.doc.activeLayer;
            this.label(text2, fieldX2 + (fieldW2 - this.fontRendererObj.getStringWidth(text2)) / 2, 81 + layout2.step + (layout2.step - 9) / 2, fieldW2 - 36, UiTheme.ACCENT_CYAN);
            int index3 = 81 + layout2.step * 6;
            if (index3 + 12 < layout2.barY - 22) {
               this.label(this.activeBlock.getDisplayName(), fieldX2 + 2, index3 + 2, fieldW2 - 4, UiTheme.ACCENT_AMBER);
            }

            if (index3 + 40 < layout2.barY - 22 && !this.building3D && !this.stretching3D) {
               if (this.statsSource != this.doc || this.statsRevision != this.doc.revision() || this.cachedStats == null) {
                  this.cachedStats = StudioStats.compute(this.doc);
                  this.statsRevision = this.doc.revision();
                  this.statsSource = this.doc;
               }

               this.label("Блоки   " + this.cachedStats.solidBlocks, fieldX2 + 2, index3 + 17, fieldW2 - 4, UiTheme.TEXT_MUTED);
               this.label("Матеріали   " + this.cachedStats.materials.size(), fieldX2 + 2, index3 + 30, fieldW2 - 4, UiTheme.TEXT_MUTED);
               int min2 = Math.min(6, Math.min(this.cachedStats.materials.size(), (layout2.barY - index3 - 71) / 17));

               for (int index4 = 0; index4 < min2; index4++) {
                  StudioStats.MaterialCount get2 = this.cachedStats.materials.get(index4);
                  int index5 = index3 + 48 + 17 * index4;
                  String valueOf2 = String.valueOf(get2.count);
                  int stringWidth = this.fontRendererObj.getStringWidth(valueOf2);
                  this.label(get2.entry.getDisplayName(), fieldX2 + 2, index5, fieldW2 - stringWidth - 8, UiTheme.TEXT_MUTED);
                  this.label(valueOf2, fieldX2 + fieldW2 - 2 - stringWidth, index5, stringWidth + 1, UiTheme.TEXT_PRIMARY);
                  drawRect(fieldX2 + 2, index5 + 11, fieldX2 + fieldW2 - 2, index5 + 13, UiTheme.BORDER_SUBTLE);
                  int max2 = Math.max(1, (fieldW2 - 4) * get2.count / Math.max(1, this.cachedStats.solidBlocks));
                  drawRect(fieldX2 + 2, index5 + 11, fieldX2 + 2 + max2, index5 + 13, index4 == 0 ? UiTheme.ACCENT_CYAN : UiTheme.BORDER_PIP);
               }
            }
         } else if (this.saveNameField != null) {
            DarkPurpleStyle.field(this.saveNameField);
         }
      }

      if (!this.replacePickerOpen) {
         if (this.flat) {
            this.canvas.draw(this.doc, view2, index, index2);
         } else {
            this.viewport3D.grid = StudioConfig.showGrid;
            boolean flag = index >= view2[0] && index < view2[0] + view2[2] && index2 >= view2[1] && index2 < view2[1] + view2[3];
            this.viewport3D.hoveredHandle = flag && this.mode3D == 2 && !this.stretching3D
               ? this.viewport3D.pickHandle(this.doc, index, index2, view2[0], view2[1], view2[2], view2[3])
               : null;
            this.viewport3D.hoveredHit = null;
            if (flag && !this.rotating3D && !this.building3D && (this.mode3D == 1 || this.mode3D == 3)) {
               this.viewport3D.hoveredHit = this.viewport3D.pickVoxel(this.doc, index, index2, view2[0], view2[1], view2[2], view2[3]);
               if (this.viewport3D.hoveredHit == null && this.mode3D == 1) {
                  this.viewport3D.hoveredHit = this.viewport3D.plane(this.doc, index, index2, view2, this.doc.activeLayer);
               }
            }

            this.viewport3D.render(this.doc, view2[0], view2[1], view2[2], view2[3]);
         }
      }

      this.label((this.doc.dirty ? "* " : "") + this.doc.getName(), view2[0] + 7, view2[1] + 6, view2[2] - 48, UiTheme.TEXT_MUTED);
      this.label(this.flat ? "2D" : Math.round(this.viewport3D.zoom * 100.0F) + "%", layout2.panel - 35, view2[1] + 6, 34, UiTheme.ACCENT_CYAN);
      Viewport3DRenderer.PickHit hoveredHit2 = this.viewport3D.hoveredHit;
      String text3 = this.flat
         ? "Y " + this.doc.activeLayer + "   /   " + this.activeTool.label
         : (
            hoveredHit2 != null
               ? "X " + hoveredHit2.x + "    Y " + hoveredHit2.y + "    Z " + hoveredHit2.z
               : (
                  this.mode3D == 0
                     ? "ПКМ  орбіта     СКМ  зсув     F  центр"
                     : (
                        this.mode3D == 1
                           ? this.activeTool.label + "    Ctrl  висота"
                           : (this.mode3D == 2 ? "Тягни за маркер розміру" : "Обери блок для заміни")
                     )
               )
         );
      if (this.doc.hasSelection) {
         text3 = "Виділено "
            + (1 + this.doc.selMaxX - this.doc.selMinX)
            + "×"
            + (1 + this.doc.selMaxY - this.doc.selMinY)
            + "×"
            + (1 + this.doc.selMaxZ - this.doc.selMinZ)
            + "   Ctrl+F / Del";
      }

      this.label(this.ansShapeFooter(text3), view2[0] + 7, layout2.barY - 14, view2[2] - 12, UiTheme.TEXT_DIM);
      this.drawHotbar();
   }

   protected void actionPerformed(GuiButton guiButton) { if(guiButton.id==219 && pending!=null){rejectPreview();return;} if(guiButton.id==8892){saveSettings();mc.displayGuiScreen(new LightPanel(this));return;} if (guiButton.id == 8891) { notifyWalkDisabled(); return; }
      if (!this.ansShapeButton(guiButton)) {
         EditorSidebarTools.otherButton(this.doc, guiButton);
         if (!GuiPresetCatalog.intercept(this, guiButton)) {
            if (guiButton.id == 720 && guiButton.enabled && this.activeTab == 0) {
               this.ansOpenSelectionTools();
            } else if (!this.ansPatchHandleClear(guiButton)) {
               int id2 = guiButton.id;
               if (guiButton.enabled) {
                  if (id2 == 1300) {
                     if (this.activeTab == 3) {
                        this.saveSettings();
                     }

                     this.mc.displayGuiScreen(new GuiStudioExtras(this, this.doc, this.viewport3D));
                  } else if (id2 == 1304) {
                     this.saveSettings();
                     this.mc.displayGuiScreen(GuiAppearance.open(this));
                  } else if (id2 == 1303) {
                     this.mc.displayGuiScreen(new GuiSchematicLibrary(this));
                  } else if (id2 != 1301 && id2 != 1302) {
                     if (id2 != 19) {
                        this.clearUntil = 0L;
                     }

                     if (id2 == 19 && System.currentTimeMillis() > this.clearUntil) {
                        this.clearUntil = System.currentTimeMillis() + 4000L;
                        this.statusText = "Щоб очистити схему, натисни ще раз протягом 4 секунд";
                     } else {
                        if (id2 == 19) {
                           this.clearUntil = 0L;
                        }

                        if (id2 >= 1010 && id2 <= 1012) {
                           this.inspector = id2 - 1010;
                           this.rebuildControls();
                        } else if (id2 != 132 && (id2 < 1001 || id2 > 1004)) {
                           if (id2 == 1005) {
                              this.focusMode = !this.focusMode;
                              this.rebuildControls();
                           } else if (id2 == 1006) {
                              StudioConfig.showGrid = !StudioConfig.showGrid;
                              StudioConfig.sync(true);
                              this.rebuildControls();
                           } else if (id2 == 1008) {
                              this.mc.displayGuiScreen(new NewProjectScreen(this));
                           } else if (id2 == 1007) {
                              this.openPalette();
                           } else {
                              if (id2 == 392 || id2 == 395) {
                                 this.cachedStats = StudioStats.compute(this.doc);
                              }

                              if (this.activeTab == 3 && (id2 <= 6 || id2 >= 400 && id2 <= 408)) {
                                 this.saveSettings();
                              }

                              if (id2 != 218 && id2 != 219) {
                                 if (id2 == 726) {
                                    if (this.flat) {
                                       this.canvas.release(this.doc);
                                    }

                                    this.flat = !this.flat;
                                    this.mode3D = 1;
                                    if (!this.flat
                                       && (this.activeTool == ToolType.CIRCLE || this.activeTool == ToolType.CIRCLE_HOLLOW || this.activeTool == ToolType.LINE)
                                       )
                                     {
                                       this.activeTool = ToolType.BRUSH;
                                    }

                                    this.rebuildControls();
                                 } else if (id2 == 727) {
                                    StudioConfig.showOnionSkin = !StudioConfig.showOnionSkin;
                                    StudioConfig.sync(true);
                                    this.rebuildControls();
                                 } else {
                                    if (id2 >= 140 && id2 <= 143) {
                                       this.flat = false;
                                       if (this.activeTool == ToolType.LINE || this.activeTool == ToolType.CIRCLE || this.activeTool == ToolType.CIRCLE_HOLLOW) {
                                          this.activeTool = ToolType.BRUSH;
                                       }
                                    }

                                    if (id2 >= 1 && id2 <= 6) {
                                       this.manualPreview = false;
                                       this.orbitPreview = false;
                                       this.activeTab = id2 - 1;
                                       this.replacePickerOpen = false; if(walker!=null && overlay==0) startWalk();
                                       if (this.activeTab == 2) {
                                          this.cachedStats = StudioStats.compute(this.doc);
                                       }

                                       if (this.activeTab == 4 && this.genPreviewDoc == null) {
                                          this.genPreviewDoc = AdvancedGenerators.generate(this.genParams);
                                       }

                                       if (this.activeTab == 5 && this.gtnhResult == null) {
                                          this.gtnhResult = GtnhComplexBuilder.build(this.gtnhType, this.gtnhScale, this.gtnhMega);
                                       }

                                       this.rebuildControls();
                                    } else if (id2 >= 7000 && id2 < 7000 + AdvancedGenerators.GenType.values().length) {
                                       this.genParams.type = AdvancedGenerators.GenType.values()[id2 - 7000];
                                       this.genParams.variant = 0;
                                       this.genPreviewDoc = AdvancedGenerators.generate(this.genParams);
                                       this.rebuildControls();
                                    } else if (id2 == 1260 || id2 == 1261) {
                                       this.movePage(this.activeTab == 5, id2 == 1260 ? -1 : 1);
                                    } else if (id2 >= 1270 && id2 <= 1290) {
                                       this.setVariant(id2 == 1290 ? this.genParams.variant + 5 : id2 - 1270);
                                    } else if (id2 == 850 || id2 == 851) {
                                       this.setVariant(this.genParams.variant + (id2 == 851 ? 1 : -1));
                                    } else if (id2 >= 5000 && id2 < 5000 + GtnhComplexBuilder.ComplexType.values().length) {
                                       this.gtnhType = GtnhComplexBuilder.ComplexType.values()[id2 - 5000];
                                       this.gtnhResult = GtnhComplexBuilder.build(this.gtnhType, this.gtnhScale, this.gtnhMega);
                                       this.rebuildControls();
                                    } else if (id2 >= 920 && id2 <= 928) {
                                       if (id2 == 922) {
                                          this.gtnhScale = Math.max(1, this.gtnhScale - 1);
                                       } else if (id2 == 923) {
                                          this.gtnhScale = Math.min(4, this.gtnhScale + 1);
                                       } else if (id2 == 924) {
                                          this.gtnhMega = !this.gtnhMega;
                                       } else {
                                          if (id2 == 925 && this.gtnhResult != null) {
                                             this.doc.acceptGenerated(this.gtnhResult.doc);
                                             this.flat = false;
                                             this.cachedStats = StudioStats.compute(this.doc);
                                             this.activeTab = 0;
                                             this.statusText = "Відкрито GTNH комплекс: " + this.doc.getName();
                                             this.rebuildControls();
                                             return;
                                          }

                                          if (id2 == 926 && this.gtnhResult != null) {
                                             this.statusText = this.gtnhResult.doc.pushToSchematica(this.mc.thePlayer)
                                                ? "У Schematica · " + this.gtnhResult.doc.getName()
                                                : "Помилка Schematica";
                                             return;
                                          }

                                          if (id2 == 927 && this.gtnhResult != null) {
                                             String orderAndBuild3 = AutoBuilderBridge.orderAndBuild(this.gtnhResult.doc);
                                             this.statusText = orderAndBuild3;
                                             return;
                                          }

                                          if (id2 == 928 && this.gtnhResult != null) {
                                             boolean saveToSchematicFile4 = this.gtnhResult.doc.saveToSchematicFile(this.gtnhResult.doc.getName());
                                             this.statusText = saveToSchematicFile4 ? "Збережено: " + this.gtnhResult.doc.getName() + ".schematic" : "Помилка збереження";
                                             return;
                                          }
                                       }

                                       this.gtnhResult = GtnhComplexBuilder.build(this.gtnhType, this.gtnhScale, this.gtnhMega);
                                       this.rebuildControls();
                                    } else if (id2 == 880) {
                                       String text3 = RANDOM_NAMES[(int)(Math.random() * RANDOM_NAMES.length)] + "_" + (10 + (int)(Math.random() * 89.0));
                                       if (this.genTextField != null) {
                                          this.genTextField.setText(text3);
                                       }

                                       if (this.genPreviewDoc != null) {
                                          this.genPreviewDoc.setName(text3);
                                       }

                                       this.statusText = "Випадкова назва: " + text3;
                                    } else if (id2 == 881 && this.genPreviewDoc != null) {
                                       StudioStats compute2 = StudioStats.compute(this.genPreviewDoc);
                                       if (!compute2.materials.isEmpty()) {
                                          this.genReplaceIdx = this.genReplaceIdx % compute2.materials.size();
                                          BlockEntry entry2 = compute2.materials.get(this.genReplaceIdx).entry;
                                          this.genReplaceIdx++;
                                          this.ensureAllBlocksCache();
                                          this.updateFilteredBlocks("");
                                          this.pickerForGenerator = false;
                                          this.replaceTargetBlock = entry2;
                                          this.replacePickerOpen = true;
                                          this.rebuildControls();
                                          this.statusText = "Заміна матеріалу #"
                                             + this.genReplaceIdx
                                             + "/"
                                             + compute2.materials.size()
                                             + ": "
                                             + entry2.getDisplayName();
                                       }
                                    } else if (id2 >= 870 && id2 <= 876) {
                                       this.handleBloxelizerAction(id2);
                                    } else if (id2 >= 850 && id2 <= 865) {
                                       if (id2 == 852) {
                                          this.genParams.width = Math.max(5, this.genParams.width - 2);
                                       } else if (id2 == 853) {
                                          this.genParams.width = Math.min(96, this.genParams.width + 2);
                                       } else if (id2 == 854) {
                                          this.genParams.height = Math.max(1, this.genParams.height - 1);
                                       } else if (id2 == 855) {
                                          this.genParams.height = Math.min(64, this.genParams.height + 1);
                                       } else if (id2 == 856) {
                                          this.genParams.length = Math.max(5, this.genParams.length - 2);
                                       } else if (id2 == 857) {
                                          this.genParams.length = Math.min(96, this.genParams.length + 2);
                                       } else if (id2 == 858) {
                                          this.genParams.thickness = Math.max(1, this.genParams.thickness - 1);
                                       } else if (id2 == 859) {
                                          this.genParams.thickness = Math.min(6, this.genParams.thickness + 1);
                                       } else if (id2 == 860) {
                                          this.genParams.hollow = !this.genParams.hollow;
                                       } else if (id2 == 861) {
                                          this.genParams.seed = 1 + (int)(Math.random() * 99999.0);
                                       } else {
                                          if (id2 == 862) {
                                             this.ensureAllBlocksCache();
                                             this.updateFilteredBlocks("");
                                             this.pickerForGenerator = true;
                                             this.replaceTargetBlock = this.genParams.primary;
                                             this.replacePickerOpen = true;
                                             this.rebuildControls();
                                             return;
                                          }

                                          if (id2 == 863 && this.genPreviewDoc != null) {
                                             this.doc.acceptGenerated(this.genPreviewDoc);
                                             this.flat = false;
                                             this.cachedStats = StudioStats.compute(this.doc);
                                             this.activeTab = 0;
                                             this.statusText = "Відкрито в 3D Студії: " + this.doc.getName();
                                             this.rebuildControls();
                                             return;
                                          }

                                          if (id2 == 864 && this.genPreviewDoc != null) {
                                             this.statusText = this.genPreviewDoc.pushToSchematica(this.mc.thePlayer)
                                                ? "У Schematica · " + this.genPreviewDoc.getName()
                                                : "Помилка Schematica";
                                             return;
                                          }

                                          if (id2 == 865 && this.genPreviewDoc != null) {
                                             boolean saveToSchematicFile3 = this.genPreviewDoc.saveToSchematicFile(this.genPreviewDoc.getName());
                                             this.statusText = saveToSchematicFile3 ? "Збережено: " + this.genPreviewDoc.getName() + ".schematic" : "Помилка збереження";
                                             return;
                                          }
                                       }

                                       this.genPreviewDoc = AdvancedGenerators.generate(this.genParams);
                                       this.rebuildControls();
                                    } else if (id2 == 600) {
                                       this.replacePickerOpen = false; if(walker!=null && overlay==0) startWalk();
                                       this.replaceTargetBlock = null;
                                       this.pickerForGenerator = false;
                                       this.rebuildControls();
                                    } else if (id2 == 601) {
                                       this.pickerPage = Math.max(0, this.pickerPage - 1);
                                    } else if (id2 == 602) {
                                       int max3 = Math.max(0, (this.filteredBlocks.size() - 1) / this.pickerCount());
                                       this.pickerPage = Math.min(max3, this.pickerPage + 1);
                                    } else if (id2 == 603) {
                                       this.selectedModFilter = "ALL";
                                       this.updateFilteredBlocks(this.pickerSearchField != null ? this.pickerSearchField.getText() : "");
                                       this.rebuildControls();
                                    } else {
                                       if (id2 == 10) {
                                          this.doc.activeLayer = Math.max(0, this.doc.activeLayer - 1);
                                       } else if (id2 == 11) {
                                          this.doc.activeLayer = Math.min(this.doc.getHeight() - 1, this.doc.activeLayer + 1);
                                       } else if (id2 == 12) {
                                          String undo2 = this.doc.undo();
                                          this.cachedStats = StudioStats.compute(this.doc);
                                          this.rebuildControls();
                                          this.statusText = undo2 != null ? "Скасовано: " + undo2 : "Немає що скасовувати.";
                                       } else if (id2 == 13) {
                                          String redo2 = this.doc.redo();
                                          this.cachedStats = StudioStats.compute(this.doc);
                                          this.rebuildControls();
                                          this.statusText = redo2 != null ? "Повернуто: " + redo2 : "Немає що повертати.";
                                       } else if (id2 == 14) {
                                          this.doc.rotateY90();
                                          this.statusText = "Повернуто на 90° ("
                                             + this.doc.getWidth()
                                             + "x"
                                             + this.doc.getHeight()
                                             + "x"
                                             + this.doc.getLength()
                                             + ")";
                                       } else if (id2 == 15) {
                                          this.doc.flipX();
                                          this.statusText = "Віддзеркалено по X.";
                                       } else if (id2 == 16) {
                                          this.doc.flipZ();
                                          this.statusText = "Віддзеркалено по Z.";
                                       } else if (id2 == 17) {
                                          this.doc.hollowInterior();
                                          this.statusText = "Внутрішній об'єм очищено.";
                                       } else if (id2 == 18) {
                                          this.statusText = this.doc.cropToContent() ? "Обрізано до вмісту." : "Полотно порожнє.";
                                       } else if (id2 == 19) {
                                          this.doc.clearAll();
                                          this.statusText = "Полотно очищено.";
                                       } else if (id2 != 20 && id2 != 205) {
                                          if (id2 == 21) {
                                             StudioDocument studioDocument = new StudioDocument("Import", 1, 1, 1);
                                             if (studioDocument.loadFromSchematica()) {
                                                this.doc.acceptGenerated(studioDocument);
                                                if (this.saveNameField != null) {
                                                   this.saveNameField.setText(this.doc.getName());
                                                }

                                                this.cachedStats = StudioStats.compute(this.doc);
                                                this.statusText = "Імпортовано схему: "
                                                   + this.doc.getName()
                                                   + " ("
                                                   + this.doc.getWidth()
                                                   + "x"
                                                   + this.doc.getHeight()
                                                   + "x"
                                                   + this.doc.getLength()
                                                   + ")";
                                             } else {
                                                this.statusText = "У Schematica немає активної схеми.";
                                             }
                                          } else if (id2 != 22 && id2 != 206) {
                                             if (id2 >= 100 && id2 < 100 + ToolType.values().length) {
                                                this.activeTool = ToolType.values()[id2 - 100];
                                                this.mode3D = 1;
                                                this.statusText = this.activeTool.label
                                                   + (this.flat ? "   /   ЛКМ малювати    ПКМ зсув" : "   /   Ctrl для висоти");
                                                this.rebuildControls();
                                             } else if (id2 == 140) {
                                                this.mode3D = 0;
                                                this.rebuildControls();
                                             } else if (id2 == 141) {
                                                this.mode3D = 1;
                                                this.statusText = "Будівництво: без Ctrl — площина, із Ctrl — вгору (Y)!";
                                                this.rebuildControls();
                                             } else if (id2 == 142) {
                                                this.mode3D = 2;
                                                this.statusText = "Розтягування: тягни грань (вісь) або жовтий кут (вся пропорція)!";
                                                this.rebuildControls();
                                             } else if (id2 == 143) {
                                                this.mode3D = 3;
                                                this.statusText = "Клікни по будь-якому блоку у схемі, щоб відкрити NEI-меню заміни...";
                                                this.rebuildControls();
                                             } else if (id2 == 130) {
                                                this.viewport3D.sliceMode = !this.viewport3D.sliceMode;
                                                this.rebuildControls();
                                             } else if (id2 == 131) {
                                                this.viewport3D.showAxes = !this.viewport3D.showAxes;
                                                this.rebuildControls();
                                             } else if (id2 == 133) {
                                                this.viewport3D.useRealTextures = !this.viewport3D.useRealTextures;
                                                this.statusText = this.viewport3D.useRealTextures ? "Реальні текстури блоків: ON" : "Кольоровий режим: ON";
                                                this.rebuildControls();
                                             } else if (id2 == 134) {
                                                this.doc.symmetryX = !this.doc.symmetryX;
                                                this.statusText = "Симетрія X: " + (this.doc.symmetryX ? "ON" : "OFF");
                                                this.rebuildControls();
                                             } else if (id2 == 135) {
                                                this.doc.symmetryZ = !this.doc.symmetryZ;
                                                this.statusText = "Симетрія Z: " + (this.doc.symmetryZ ? "ON" : "OFF");
                                                this.rebuildControls();
                                             } else if (id2 == 136) {
                                                this.statusText = this.doc.copySelection() ? "Виділення скопійовано" : "Спочатку виділи ділянку";
                                             } else if (id2 == 137) {
                                                this.statusText = this.doc
                                                      .pasteAt(
                                                         this.doc.hasSelection ? this.doc.selMinX : 0,
                                                         this.doc.activeLayer,
                                                         this.doc.hasSelection ? this.doc.selMinZ : 0
                                                      )
                                                   ? "Вставлено з буфера на Y=" + this.doc.activeLayer
                                                   : "Буфер порожній!";
                                                this.cachedStats = StudioStats.compute(this.doc);
                                             } else if (id2 == 138) {
                                                int autoLight2 = this.doc.autoLight(6);
                                                this.cachedStats = StudioStats.compute(this.doc);
                                                this.statusText = "Авто-освітлення: встановлено " + autoLight2 + " світильників.";
                                             } else if (id2 == 139) {
                                                BlockEntry[] blockEntry = new BlockEntry[]{this.hotbarBlocks[0], this.hotbarBlocks[1], this.hotbarBlocks[2]};
                                                int mixFillSelection2 = this.doc.mixFillSelection(blockEntry);
                                                this.cachedStats = StudioStats.compute(this.doc);
                                                this.statusText = "Мікс-заливка (слоти 1-3): " + mixFillSelection2 + " блоків.";
                                             } else if (id2 == 207) {
                                                this.aiEditMode = !this.aiEditMode;
                                                this.statusText = this.aiEditMode
                                                   ? "AI Edit ON — AI допрацьовуватиме поточну схему"
                                                   : "AI Edit OFF — генерація з нуля";
                                                this.rebuildControls();
                                             } else if (id2 == 208 && !this.aiBusy && !this.lastPromptSent.isEmpty()) {
                                                this.runAiGeneration(this.lastPromptSent + " (alternative variation)");
                                             } else if (id2 == 392) {
                                                if (this.cachedStats == null) {
                                                   this.cachedStats = StudioStats.compute(this.doc);
                                                }

                                                StudioPersistence.exportBom(this.doc, this.cachedStats);
                                                this.statusText = "BOM експортовано у config/ans_ai_studio/ та скопійовано в буфер!";
                                             } else if (id2 == 393) {
                                                List palettes = StudioPersistence.loadPalettes();
                                                if (!palettes.isEmpty()) {
                                                   this.activePaletteIdx = (this.activePaletteIdx + 1) % palettes.size();
                                                   StudioPersistence.NamedPalette get2 = (StudioPersistence.NamedPalette)palettes.get(this.activePaletteIdx);

                                                   for (int index = 0; index < 10; index++) {
                                                      this.hotbarBlocks[index] = BlockEntry.parse(get2.specs[index]);
                                                   }

                                                   this.activeBlock = this.hotbarBlocks[this.activeHotbarSlot];
                                                   this.statusText = "Палітра: " + get2.name;
                                                }
                                             } else if (id2 == 23) {
                                                if (this.saveNameField != null) {
                                                   this.doc.setName(this.saveNameField.getText());
                                                }

                                                boolean exportNbtStructure2 = MultiFormatIO.exportNbtStructure(this.doc, this.doc.getName());
                                                this.statusText = exportNbtStructure2 ? "Експортовано структуру: " + this.doc.getName() + ".nbt" : "Помилка .nbt експорту";
                                             } else if (id2 == 700) {
                                                int stackSelectionX2 = this.doc.stackSelectionX(1);
                                                this.cachedStats = StudioStats.compute(this.doc);
                                                this.statusText = stackSelectionX2 > 0 ? "Клоновано (Стек X): +" + stackSelectionX2 + " блоків." : "Спочатку виділи область (Вибір)!";
                                             } else if (id2 == 701) {
                                                int tierSwap2 = MultiblockLibrary.tierSwap(this.doc, 1, 2);
                                                if (tierSwap2 == 0) {
                                                   tierSwap2 = MultiblockLibrary.tierSwap(this.doc, 0, 1);
                                                }

                                                if (tierSwap2 == 0) {
                                                   tierSwap2 = MultiblockLibrary.tierSwap(this.doc, 2, 4);
                                                }

                                                this.cachedStats = StudioStats.compute(this.doc);
                                                this.statusText = "Tier Swap виконано (замінено " + tierSwap2 + " блоків).";
                                             } else if (id2 == 702) {
                                                this.activePrimitive = this.activePrimitive.next();
                                                this.statusText = "Примітив: "
                                                   + this.activePrimitive.label
                                                   + " (R="
                                                   + this.primRadius
                                                   + " H="
                                                   + this.primHeight
                                                   + ")";
                                                this.rebuildControls();
                                             } else if (id2 == 703) {
                                                int generate2 = PrimitiveGenerator.generate(
                                                   this.doc, this.activePrimitive, this.activeBlock, this.primRadius, this.primHeight, this.primThickness
                                                );
                                                this.cachedStats = StudioStats.compute(this.doc);
                                                this.statusText = "Згенеровано " + this.activePrimitive.label + ": " + generate2 + " блоків.";
                                             } else if (id2 == 704) {
                                                this.activeModule = this.activeModule.next();
                                                this.statusText = "GTNH модуль: " + this.activeModule.label;
                                                this.rebuildControls();
                                             } else if (id2 == 705) {
                                                int index2 = this.doc.hasSelection ? this.doc.selMinX : Math.max(0, this.doc.getWidth() / 2 - 2);
                                                int index3 = this.doc.hasSelection ? this.doc.selMinZ : Math.max(0, this.doc.getLength() / 2 - 2);
                                                int stampModule2 = MultiblockLibrary.stampModule(this.doc, this.activeModule, index2, this.doc.activeLayer, index3);
                                                this.cachedStats = StudioStats.compute(this.doc);
                                                this.statusText = "Вставлено " + this.activeModule.label + ": " + stampModule2 + " блоків.";
                                             } else if (id2 == 710) {
                                                List recents = StudioPersistence.loadRecents();
                                                if (recents.isEmpty()) {
                                                   this.statusText = "Нещодавні файли порожні.";
                                                } else {
                                                   File playerSchematicDirectory = Schematica.proxy.getPlayerSchematicDirectory(Minecraft.getMinecraft().thePlayer, true);
                                                   StudioDocument importAny2 = MultiFormatIO.importAny(new File(playerSchematicDirectory, (String)recents.get(0)));
                                                   if (importAny2 != null) {
                                                      this.doc.acceptGenerated(importAny2);
                                                      this.rebuildControls();
                                                      this.cachedStats = StudioStats.compute(this.doc);
                                                      this.statusText = "Відкрито останній файл: " + (String)recents.get(0);
                                                   } else {
                                                      this.statusText = "Файл не знайдено: " + (String)recents.get(0);
                                                   }
                                                }
                                             } else if (id2 == 720) {
                                                if (this.doc.layerLocked[this.doc.activeStudioLayer]) {
                                                   this.statusText = "Шар '" + this.doc.getActiveLayerName() + "' заблоковано! Розблокуй перед декоруванням.";
                                                } else {
                                                   int applyDetailAndWeathering2 = AutoDetailer.applyDetailAndWeathering(this.doc);
                                                   this.cachedStats = StudioStats.compute(this.doc);
                                                   this.statusText = "Авто-декор / старіння застосовано: " + applyDetailAndWeathering2 + " змін.";
                                                }
                                             } else if (id2 == 721) {
                                                String orderAndBuild2 = AutoBuilderBridge.orderAndBuild(this.doc);
                                                this.statusText = orderAndBuild2;
                                                CHAT_LOG.add(new GuiAnsStudio.ChatEntry(false, "[AE2/AutoBuilder] " + orderAndBuild2, UiTheme.ACCENT_AMBER));
                                                this.persistChat();
                                             } else if (id2 == 722) {
                                                this.openSchematicFileChooser();
                                             } else if (id2 == 723) {
                                                this.doc.cycleStudioLayer();
                                                this.statusText = "Активний шар: " + this.doc.getActiveLayerName();
                                                this.rebuildControls();
                                             } else if (id2 == 724) {
                                                int activeStudioLayer2 = this.doc.activeStudioLayer;
                                                this.doc.layerVisible[activeStudioLayer2] = !this.doc.layerVisible[activeStudioLayer2];
                                                this.statusText = "Шар '"
                                                   + this.doc.getActiveLayerName()
                                                   + "' видимість: "
                                                   + (this.doc.layerVisible[activeStudioLayer2] ? "ON" : "OFF");
                                                this.rebuildControls();
                                             } else if (id2 == 725) {
                                                int activeStudioLayer3 = this.doc.activeStudioLayer;
                                                this.doc.layerLocked[activeStudioLayer3] = !this.doc.layerLocked[activeStudioLayer3];
                                                this.statusText = "Шар '"
                                                   + this.doc.getActiveLayerName()
                                                   + "' блокування: "
                                                   + (this.doc.layerLocked[activeStudioLayer3] ? "ON" : "OFF");
                                                this.rebuildControls();
                                             } else if (id2 == 216 && !this.aiBusy && this.pending == null) {
                                                this.openImageToSchematicChooser();
                                             } else if (id2 == 217 && !this.aiBusy) {
                                                this.runUrlSchematicImport();
                                             } else if (id2 == 215) {
                                                this.multiPassAi = !this.multiPassAi;
                                                this.statusText = "Запит із деталізацією: " + (this.multiPassAi ? "ON" : "OFF");
                                                this.rebuildControls();
                                             } else if (id2 == 394) {
                                                String text2 = "Палітра " + (StudioPersistence.loadPalettes().size() + 1);
                                                StudioPersistence.savePalette(text2, this.hotbarBlocks);
                                                this.statusText = "Збережено " + text2 + " (10 слотів)!";
                                             } else if (id2 == 395) {
                                                if (this.cachedStats == null) {
                                                   this.cachedStats = StudioStats.compute(this.doc);
                                                }

                                                if (this.mc.thePlayer != null) {
                                                   this.mc
                                                      .thePlayer
                                                      .addChatMessage(
                                                         new ChatComponentText(
                                                            "§b[ANS BOM] " + this.doc.getName() + " (" + this.cachedStats.solidBlocks + " блоків):"
                                                         )
                                                      );
                                                   int min2 = Math.min(8, this.cachedStats.materials.size());

                                                   for (int index4 = 0; index4 < min2; index4++) {
                                                      StudioStats.MaterialCount get3 = this.cachedStats.materials.get(index4);
                                                      this.mc
                                                         .thePlayer
                                                         .addChatMessage(
                                                            new ChatComponentText(
                                                               "§7- "
                                                                  + get3.entry.getDisplayName()
                                                                  + ": §f"
                                                                  + get3.count
                                                                  + " ("
                                                                  + get3.count / 64
                                                                  + " ст. + "
                                                                  + get3.count % 64
                                                                  + ")"
                                                            )
                                                         );
                                                   }
                                                }

                                                this.statusText = "BOM відправлено у чат гри!";
                                             } else if (id2 == 397) {
                                                this.presetScaleIdx = (this.presetScaleIdx + 1) % PRESET_SCALES.length;
                                                this.statusText = "Масштаб пресетів: " + PRESET_SCALES[this.presetScaleIdx];
                                                this.rebuildControls();
                                             } else if (id2 == 396) {
                                                this.activeTab = 1;
                                                this.aiEditMode = true;
                                                this.rebuildControls();
                                                if (this.pending == null && this.promptField != null) {
                                                   this.promptField
                                                      .setText("Зроби цю будівлю у стилі темного кіберпанку з обсидіаном, склом та підсвіткою");
                                                }

                                                this.statusText = "Опиши бажаний стиль для поточного пресета і натисни Enter!";
                                             } else if (id2 == 200 && !this.aiBusy) {
                                                this.runAiGeneration(this.promptField.getText());
                                             } else if (id2 == 405) {
                                                this.cycleGeminiModel();
                                                this.rebuildControls();
                                             } else if (id2 >= 350 && id2 < 350 + LocalPresets.categories().length) {
                                                this.presetCatIndex = id2 - 350;
                                                this.presetPage = 0;
                                                this.refreshFilteredPresets();
                                                this.rebuildControls();
                                             } else if (id2 == 390) {
                                                this.presetPage = Math.max(0, this.presetPage - 1);
                                             } else if (id2 == 391) {
                                                int max2 = Math.max(0, (this.filteredPresets.size() - 1) / this.presetCount());
                                                this.presetPage = Math.min(max2, this.presetPage + 1);
                                             } else if (id2 != 400 && (id2 != 202 || this.aiBusy)) {
                                                if (id2 == 401) {
                                                   StudioConfig.autoPushToSchematica = !StudioConfig.autoPushToSchematica;
                                                   StudioConfig.sync(true);
                                                   this.rebuildControls();
                                                } else if (id2 == 402) {
                                                   this.statusText = "Налаштування збережено у config/ans_ai_studio.cfg";
                                                } else if (id2 != 407 && id2 != 408) {
                                                   if (id2 == 406) {
                                                      this.showApiKeys = !this.showApiKeys;
                                                      this.rebuildControls();
                                                   } else if (id2 == 403) {
                                                      this.mc.displayGuiScreen(new GuiControls(this, this.mc.gameSettings));
                                                   } else if (id2 == 404) {
                                                      this.openBrowser("https://aistudio.google.com/app/apikey");
                                                      CHAT_LOG.add(
                                                         new GuiAnsStudio.ChatEntry(
                                                            false,
                                                            "Браузер відкрито! Скопіюй ключ Gemini, встав у Налаштування -> Gemini API Key і натисни Зберегти.",
                                                            UiTheme.ACCENT_AMBER
                                                         )
                                                      );
                                                      this.statusText = "Відкрито Google AI Studio у браузері для отримання безкоштовного ключа.";
                                                   }
                                                } else {
                                                   if (id2 == 407) {
                                                      StudioConfig.spinPreview = !StudioConfig.spinPreview;
                                                   } else {
                                                      StudioConfig.chatWarnings = !StudioConfig.chatWarnings;
                                                   }

                                                   StudioConfig.sync(true);
                                                   this.rebuildControls();
                                                }
                                             } else {
                                                this.mc.displayGuiScreen(new GuiAiProviders(this));
                                             }
                                          } else {
                                             if (this.activeTab == 1 && this.aiNameField != null) {
                                                this.doc.setName(this.aiNameField.getText());
                                             } else if (this.activeTab == 0 && this.saveNameField != null) {
                                                this.doc.setName(this.saveNameField.getText());
                                             }

                                             boolean saveToSchematicFile2 = this.doc.saveToSchematicFile(this.doc.getName());
                                             this.statusText = saveToSchematicFile2 ? "Збережено: " + this.doc.getName() + ".schematic" : "Помилка збереження .schematic";
                                          }
                                       } else {
                                          if (this.activeTab == 1 && this.aiNameField != null) {
                                             this.doc.setName(this.aiNameField.getText());
                                          } else if (this.activeTab == 0 && this.saveNameField != null) {
                                             this.doc.setName(this.saveNameField.getText());
                                          }

                                          this.statusText = this.doc.pushToSchematica(this.mc.thePlayer)
                                             ? "У Schematica · " + this.doc.getName()
                                             : "Не вдалося передати схему. Перевір журнал гри.";
                                       }
                                    }
                                 }
                              } else if (this.pending != null) {
                                 if (id2 == 218) {
                                    if (this.doc != this.sourceDoc || this.doc != ClientProxy.getActiveDocument() || this.doc.revision() != this.sourceRevision
                                       )
                                     {
                                       this.statusText = "Документ змінився. Відхили результат і повтори запит.";
                                       return;
                                    }

                                    this.doc.acceptGenerated(this.pending.document);
                                    this.cachedStats = StudioStats.compute(this.doc);
                                    boolean flag = !StudioConfig.autoPushToSchematica || this.doc.pushToSchematica(this.mc.thePlayer);
                                    this.activeTab = 0;
                                    this.flat = false;
                                    this.statusText = flag ? "Застосовано. Ctrl+Z для скасування." : "Застосовано у студії. Помилка передачі до Schematica.";
                                 } else {
                                    this.statusText = "Результат відхилено";
                                 }

                                 this.pending = null;
                                 this.sourceDoc = null;
                                 this.rebuildControls();
                              }
                           }
                        } else {
                           this.setView(id2);
                        }
                     }
                  } else {
                     this.presetCategoryPage += id2 == 1301 ? -1 : 1;
                     this.rebuildControls();
                  }
               }
            }
         }
      }
   }

   private void cycleGeminiModel() {
      String[] textArray = StudioConfig.GEMINI_MODELS;
      int index = 0;

      for (int index2 = 0; index2 < textArray.length; index2++) {
         if (textArray[index2].equalsIgnoreCase(StudioConfig.geminiModel)) {
            index = index2;
            break;
         }
      }

      StudioConfig.geminiModel = textArray[(index + 1) % textArray.length];
      StudioConfig.sync(true);
      this.statusText = "Обрано модель Gemini: " + StudioConfig.geminiModel;
   }

   private void persistChat() {
      ArrayList arrayList = new ArrayList(CHAT_LOG.size());

      for (GuiAnsStudio.ChatEntry chatEntry : CHAT_LOG) {
         arrayList.add(new StudioPersistence.SavedChatLine(chatEntry.isUser, chatEntry.text, chatEntry.color));
      }

      StudioPersistence.saveChat(arrayList);
   }

   private void openBrowser(String text2) {
      try {
         if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(new URI(text2));
         }
      } catch (Throwable throwable) {
         this.statusText = "Не вдалося відкрити браузер: " + text2;
      }
   }

   private void runAiGeneration(String var1) {
      if (this.pending == null && !this.aiBusy && var1 != null && !var1.trim().isEmpty()) {
         String trim2 = var1.trim();
         PROMPT_HISTORY.add(trim2);
         this.promptHistoryCursor = PROMPT_HISTORY.size();
         this.lastPromptSent = trim2;
         this.startRequest();
         CHAT_LOG.add(new GuiAnsStudio.ChatEntry(true, "Ти: " + trim2, UiTheme.TEXT_PRIMARY));
         this.persistChat();
         this.promptField.setText("");
         this.chatScroll = 0;
         this.aiBusy = true;
         this.statusText = "AI генерує схему...";
         this.rebuildControls();
         AiService.Callback callback = new AiService.Callback() {
            @Override
            public void onComplete(final AiResult var1) {
               GuiAnsStudio.this.mc.func_152344_a(new Runnable() {
                  @Override
                  public void run() {
                     GuiAnsStudio.this.aiBusy = false;
                     if (var1.document != null) {
                        GuiAnsStudio.this.offer(var1);
                     } else {
                        GuiAnsStudio.this.warnLocal(var1.message);
                        GuiAnsStudio.CHAT_LOG.add(new GuiAnsStudio.ChatEntry(false, "Помилка: " + var1.message, UiTheme.ACCENT_RED));
                        GuiAnsStudio.this.statusText = "Помилка AI: " + var1.message;
                     }

                     GuiAnsStudio.this.persistChat();
                     if (GuiAnsStudio.this.mc.currentScreen == GuiAnsStudio.this) {
                        GuiAnsStudio.this.rebuildControls();
                     }
                  }
               });
            }
         };
         if (this.aiEditMode) {
            AiService.generateEditAsync(this.doc, GuiDetailProfiles.decorate(trim2), callback);
         } else if (this.multiPassAi) {
            AiService.generateMultiPassAsync(GuiDetailProfiles.decorate(trim2), callback);
         } else {
            AiService.generateAsync(GuiDetailProfiles.decorate(trim2), callback);
         }
      }
   }

   protected void keyTyped(char ch, int index) {
      if(overlay==0 && walker!=null && replacePickerOpen && index==15){replacePickerOpen=false;rebuildControls();startWalk();return;}
      if (activeTab==1 && pending!=null && index==1) { rejectPreview(); return; }
      if (walker!=null && overlay==65 && walkKey(index)) return;
      if (!GuiPresetCatalog.key(this, ch, index)) {
         if (this.overlay != 0) {
            this.modalKey(index);
         } else if (index != 1 || !this.building3D && !this.stretching3D) {
            if (index == 1 && !this.replacePickerOpen) {
               if (this.activeTab == 3) {
                  this.saveSettings();
               }

               super.keyTyped(ch, index);
            } else if (this.replacePickerOpen && this.pickerSearchField != null) {
               if (index == 1) {
                  this.replacePickerOpen = false; if(walker!=null && overlay==0) startWalk();
                  this.rebuildControls();
               } else {
                  this.pickerSearchField.textboxKeyTyped(ch, index);
                  this.updateFilteredBlocks(this.pickerSearchField.getText());
               }
            } else if (this.activeTab == 4 && this.genTextField != null && this.genTextField.isFocused()) {
               this.genTextField.textboxKeyTyped(ch, index);
               this.genParams.customText = this.genTextField.getText();
               if (this.genParams.type == AdvancedGenerators.GenType.LETTER) {
                  this.genPreviewDoc = AdvancedGenerators.generate(this.genParams);
               }
            } else if (this.activeTab == 0 && this.saveNameField != null && this.saveNameField.isFocused()) {
               if (index == 28) {
                  this.saveNameField.setFocused(false);
               } else if (GuiScreen.isCtrlKeyDown() && index == 31) {
                  this.shortcut(22);
               } else {
                  this.saveNameField.textboxKeyTyped(ch, index);
                  this.doc.setName(this.saveNameField.getText());
               }
            } else if (this.activeTab == 2 && this.presetSearchField != null && this.presetSearchField.isFocused()) {
               this.presetSearchField.textboxKeyTyped(ch, index);
               this.presetPage = 0;
               this.refreshFilteredPresets();
            } else {
               if (this.activeTab == 1) {
                  if (this.pending != null) {
                     super.keyTyped(ch, index);
                     return;
                  }

                  if (this.aiNameField != null && this.aiNameField.isFocused()) {
                     this.aiNameField.textboxKeyTyped(ch, index);
                     return;
                  }

                  if (this.promptField != null && this.promptField.isFocused()) {
                     if (index == 28 && !this.aiBusy) {
                        this.runAiGeneration(this.promptField.getText());
                        return;
                     }

                     if (index == 200 && !PROMPT_HISTORY.isEmpty()) {
                        if (this.promptHistoryCursor < 0) {
                           this.promptHistoryCursor = PROMPT_HISTORY.size();
                        }

                        this.promptHistoryCursor = Math.max(0, this.promptHistoryCursor - 1);
                        this.promptField.setText(PROMPT_HISTORY.get(this.promptHistoryCursor));
                        return;
                     }

                     if (index == 208 && !PROMPT_HISTORY.isEmpty()) {
                        this.promptHistoryCursor = Math.min(PROMPT_HISTORY.size(), this.promptHistoryCursor + 1);
                        this.promptField.setText(this.promptHistoryCursor < PROMPT_HISTORY.size() ? PROMPT_HISTORY.get(this.promptHistoryCursor) : "");
                        return;
                     }

                     this.promptField.textboxKeyTyped(ch, index);
                     return;
                  }
               }

               if (this.activeTab == 3) {
                  if (this.ollamaUrlField != null && this.ollamaUrlField.isFocused()) {
                     this.ollamaUrlField.textboxKeyTyped(ch, index);
                     return;
                  }

                  if (this.ollamaModelField != null && this.ollamaModelField.isFocused()) {
                     this.ollamaModelField.textboxKeyTyped(ch, index);
                     return;
                  }

                  if (this.geminiKeyField != null && this.geminiKeyField.isFocused()) {
                     this.geminiKeyField.textboxKeyTyped(ch, index);
                     return;
                  }

                  if (this.groqKeyField != null && this.groqKeyField.isFocused()) {
                     this.groqKeyField.textboxKeyTyped(ch, index);
                     return;
                  }

                  if (this.openRouterKeyField != null && this.openRouterKeyField.isFocused()) {
                     this.openRouterKeyField.textboxKeyTyped(ch, index);
                     return;
                  }
               }

               if (this.activeTab == 4 || this.activeTab == 5) {
                  if (index == 201 || index == 209) {
                     this.movePage(this.activeTab == 5, index == 201 ? -1 : 1);
                     return;
                  }

                  if (this.activeTab == 4 && (index == 203 || index == 205)) {
                     this.setVariant(this.genParams.variant + (index == 203 ? -1 : 1));
                     return;
                  }
               }

               if (this.activeTab == 0 && !this.building3D && !this.stretching3D && !GuiScreen.isCtrlKeyDown()) {
                  switch (index) {
                     case 15:
                        this.shortcut(726);
                        return;
                     case 33:
                        this.shortcut(132);
                        return;
                     case 45:
                        this.shortcut(101);
                        return;
                     case 47:
                        this.shortcut(140);
                        return;
                     case 48:
                        this.shortcut(100);
                        return;
                     case 50:
                        this.shortcut(1007);
                        return;
                     case 62:
                        this.shortcut(1005);
                        return;
                     case 64:
                     case 65:
                     case 67:
                        if (Keyboard.isRepeatEvent()) {
                           return;
                        }

                        if (index == 65) {
                           startWalk();
                           return;
                        }
                        this.overlay = index;

                        if (index == 67) {
                           this.copies = Recovery.files(this.folder());
                           this.restoreIndex = 0;
                        }

                        return;
                     case 66:
                        if (!Keyboard.isRepeatEvent()) {
                           Viewport3DRenderer.fast = !Viewport3DRenderer.fast;
                        }

                        this.statusText = "Кеш граней · " + (Viewport3DRenderer.fast ? "ON" : "OFF");
                        return;
                     case 201:
                        this.shortcut(11);
                        return;
                     case 209:
                        this.shortcut(10);
                        return;
                  }
               }

               if (this.activeTab == 0 && !this.building3D && !this.stretching3D && isCtrlKeyDown() && index == 49) {
                  this.shortcut(1008);
               } else {
                  if (this.activeTab == 0 && !this.building3D && !this.stretching3D) {
                     if (isCtrlKeyDown() && index == 30) {
                        this.doc.setSelection(0, 0, 0, this.doc.getWidth() - 1, this.doc.getHeight() - 1, this.doc.getLength() - 1);
                        this.statusText = "Виділено весь об’єм";
                        return;
                     }

                     if (isCtrlKeyDown() && index == 32) {
                        this.doc.clearSelection();
                        this.statusText = "Виділення знято";
                        return;
                     }

                     if (index == 211 || isCtrlKeyDown() && index == 33) {
                        int fillSelection2 = this.doc.fillSelection(index == 211 ? BlockEntry.AIR : this.activeBlock);
                        this.statusText = fillSelection2 < 0 ? "Спочатку виділи ділянку" : "Змінено блоків · " + fillSelection2;
                        return;
                     }
                  }

                  if (GuiScreen.isCtrlKeyDown()) {
                     if (index == 44) {
                        this.doc.undo();
                        this.cachedStats = StudioStats.compute(this.doc);
                        this.rebuildControls();
                        this.statusText = "Undo";
                        return;
                     }

                     if (index == 21) {
                        this.doc.redo();
                        this.cachedStats = StudioStats.compute(this.doc);
                        this.rebuildControls();
                        this.statusText = "Redo";
                        return;
                     }

                     if (index == 46) {
                        this.statusText = this.doc.copySelection() ? "Скопійовано" : "Спочатку виділи ділянку";
                        return;
                     }

                     if (index == 47) {
                        this.shortcut(137);
                        return;
                     }

                     if (index == 31) {
                        boolean saveToSchematicFile2 = this.doc.saveToSchematicFile(this.doc.getName());
                        this.statusText = saveToSchematicFile2 ? "Збережено: " + this.doc.getName() + ".schematic" : "Помилка збереження";
                        return;
                     }
                  }

                  if (this.activeTab == 0) {
                     if (index == 19) {
                        this.doc.rotateY90();
                        this.statusText = "Поворот 90°";
                        return;
                     }

                     if (index == 17) {
                        this.viewport3D.panY += 14.0F;
                        return;
                     }

                     if (index == 31) {
                        this.viewport3D.panY -= 14.0F;
                        return;
                     }

                     if (index == 30) {
                        this.viewport3D.panX += 14.0F;
                        return;
                     }

                     if (index == 32) {
                        this.viewport3D.panX -= 14.0F;
                        return;
                     }

                     if (index == 48 && !isCtrlKeyDown()) { openKit(0, ""); return; }

                     if (index == 16) {
                        this.viewport3D.zoom = Math.max(0.25F, this.viewport3D.zoom * 0.9F);
                        return;
                     }

                     if (index == 18) {
                        this.viewport3D.zoom = Math.min(5.0F, this.viewport3D.zoom * 1.1F);
                        return;
                     }

                     if (index >= 2 && index <= 10) {
                        this.selectHotbarSlot(index - 2);
                        return;
                     }

                     if (index == 11) {
                        this.selectHotbarSlot(9);
                        return;
                     }
                  }

                  super.keyTyped(ch, index);
               }
            }
         } else {
            if (this.stretching3D) {
               this.doc.restoreSnapshot(this.stretchSnapshot);
            }

            this.stretchSnapshot = null;
            this.building3D = this.stretching3D = this.viewport3D.hasPreviewBox = false;
            this.viewport3D.activeHandle = null;
         }
      }
   }

   private void selectHotbarSlot(int index) {
      if (index >= 0 && index < 10) {
         this.activeHotbarSlot = index;
         this.activeBlock = this.hotbarBlocks[index];
         this.statusText = "Слот " + (index + 1) % 10 + ": " + this.activeBlock.getDisplayName() + (this.hotbarPinned[index] ? " [Закріплено]" : "");
      }
   }

   private boolean handleHotbarClick(int index, int index2) {
      int index3 = (index - this.layout.slotX) / this.layout.slotW;
      if (index >= this.layout.slotX && index3 < 10 && index2 >= this.layout.barY && index2 < this.height - 17) {
         this.selectHotbarSlot(index3);
         if (GuiScreen.isShiftKeyDown()) {
            this.hotbarPinned[index3] = !this.hotbarPinned[index3];
            this.statusText = this.hotbarPinned[index3] ? "Слот закріплено" : "Слот вільний";
         }

         return true;
      } else {
         return false;
      }
   }

   protected void mouseClicked(int index, int index2, int index3) {
      if (walker!=null && overlay==65) {
         if (index3==2) sampleBlock();
         else if (index3==0 || index3==1) beginStroke(index3);
         return;
      }
      if (activeTab==1 && pending!=null && index3==0) {
         for(Object object : buttonList) {
            GuiButton button=(GuiButton)object;
            if ((button.id==219 || button.id==218) && button.mousePressed(mc,index,index2)) {
               if(button.id==219) rejectPreview(); else actionPerformed(button);
               return;
            }
         }
      }
      if (overlay == 0 && activeTab == 0 && !replacePickerOpen && index3 == 0) {
         for (Object control : buttonList) {
            GuiButton button = (GuiButton)control;
            if (button.id == 8891 && index >= button.xPosition && index < button.xPosition + button.width && index2 >= button.yPosition && index2 < button.yPosition + button.height) { startWalk(); return; }
         }
      }
      if (!GuiPresetCatalog.click(this, index, index2, index3)) {
         if (!this.ansShapeMouse(index, index2, index3)) {
            if (this.overlay != 0) {
               if (this.overlay == 64 && index >= 10 && index2 >= 30) {
                  int index15 = (index - 10) / this.unit();
                  int index17 = (index2 - 30) / this.unit();
                  if (index15 < 8 && index17 < 8) {
                     this.modules.x = index15;
                     this.modules.z = index17;
                     this.modules.cells[index15][index17] = index3 == 1 ? 0 : (this.modules.cells[index15][index17] + 1) % 6;
                  }
               }
            } else if (this.replacePickerOpen) {
               super.mouseClicked(index, index2, index3);
               if (this.replacePickerOpen) {
                  if (this.pickerSearchField != null) {
                     this.pickerSearchField.mouseClicked(index, index2, index3);
                  }

                  int[] pickerRect = this.getPickerRect();
                  int index16 = pickerRect[0];
                  int index18 = pickerRect[1];
                  int index20 = pickerRect[2];
                  int index22 = pickerRect[3];
                  int index24 = index16 + index20 - 102;
                  int index25 = index18 + 28;
                  byte value4 = 9;

                  for (int index26 = 0; index26 < value4; index26++) {
                     int index27 = this.modScroll + index26;
                     if (index27 >= this.modList.size()) {
                        break;
                     }

                     int index29 = index25 + index26 * 16;
                     if (index >= index24 && index <= index24 + 92 && index2 >= index29 && index2 <= index29 + 15) {
                        this.selectedModFilter = this.modList.get(index27);
                        this.updateFilteredBlocks(this.pickerSearchField != null ? this.pickerSearchField.getText() : "");
                        return;
                     }
                  }

                  int pickerColumns2 = this.pickerColumns();
                  int index28 = index16 + 12;
                  int index30 = index18 + 52;
                  int index31 = this.pickerPage * this.pickerCount();

                  for (int index10 = 0; index10 < this.pickerCount() && index31 + index10 < this.filteredBlocks.size(); index10++) {
                     int index11 = index10 % pickerColumns2;
                     int index12 = index10 / pickerColumns2;
                     int index13 = index28 + index11 * 32;
                     int index14 = index30 + index12 * 32;
                     if (index >= index13 && index <= index13 + 28 && index2 >= index14 && index2 <= index14 + 28) {
                        BlockEntry get3 = this.filteredBlocks.get(index31 + index10);
                        if (this.activeTab == 0 && this.replaceTargetBlock == null) {
                           this.hotbarBlocks[this.activeHotbarSlot] = this.activeBlock = get3;
                           this.statusText = get3.getDisplayName();
                        } else if (this.pickerForGenerator) {
                           this.genParams.primary = get3;
                           this.genPreviewDoc = AdvancedGenerators.generate(this.genParams);
                           this.statusText = "Обрано блок генератора: " + get3.getDisplayName();
                           this.pickerForGenerator = false;
                        } else if (this.activeTab == 4 && this.genPreviewDoc != null) {
                           int replaceBlock3 = this.genPreviewDoc.replaceBlock(this.replaceTargetBlock, get3);
                           this.statusText = "У схемі замінено "
                              + replaceBlock3
                              + " блоків: "
                              + this.replaceTargetBlock.getDisplayName()
                              + " → "
                              + get3.getDisplayName();
                        } else {
                           int replaceBlock2 = this.doc.replaceBlock(this.replaceTargetBlock, get3);
                           this.cachedStats = StudioStats.compute(this.doc);
                           this.statusText = "Замінено " + replaceBlock2 + " блоків: " + this.replaceTargetBlock.getDisplayName() + " → " + get3.getDisplayName();
                        }

                        this.replacePickerOpen = false; if(walker!=null && overlay==0) startWalk();
                        this.replaceTargetBlock = null;
                        this.rebuildControls();
                        return;
                     }
                  }
               }
            } else {
               int activeTab2 = this.activeTab;
               super.mouseClicked(index, index2, index3);
               if (activeTab2 == this.activeTab && !this.replacePickerOpen) {
                  if (this.saveNameField != null) {
                     this.saveNameField.mouseClicked(index, index2, index3);
                  }

                  if (this.activeTab == 4 && this.genTextField != null) {
                     this.genTextField.mouseClicked(index, index2, index3);
                  }

                  if (this.activeTab == 1 && this.pending == null) {
                     if (this.promptField != null) {
                        this.promptField.mouseClicked(index, index2, index3);
                     }

                     if (this.aiNameField != null) {
                        this.aiNameField.mouseClicked(index, index2, index3);
                     }
                  }

                  if (this.activeTab == 2) {
                     if (this.presetSearchField != null) {
                        this.presetSearchField.mouseClicked(index, index2, index3);
                     }

                     byte value2 = 16;
                     int cardWidth2 = this.cardWidth();
                     byte value3 = 38;
                     int index4 = this.presetPage * this.presetCount();

                     for (int index5 = 0; index5 < this.presetCount() && index4 + index5 < this.filteredPresets.size(); index5++) {
                        int index6 = index5 % this.presetColumns();
                        int index7 = index5 / this.presetColumns();
                        int index8 = value2 + index6 * (cardWidth2 + 8);
                        int index9 = 84 + index7 * (value3 + 6);
                        if (index3 == 0 && index >= index8 && index <= index8 + cardWidth2 && index2 >= index9 && index2 <= index9 + value3) {
                           OfflinePresetLibrary.PresetInfo get2 = this.filteredPresets.get(index4 + index5);
                           StudioDocument build2 = LocalPresets.build(get2);
                           if (build2 == null) {
                              this.statusText = "Не вдалося прочитати схему. Поточний проєкт збережено.";
                              return;
                           }

                           if (this.presetScaleIdx == 1) {
                              build2.resizeScale(1.5F, 1.5F, 1.5F);
                           } else if (this.presetScaleIdx == 2) {
                              build2.resizeScale(2.0F, 2.0F, 2.0F);
                           }

                           this.doc.acceptGenerated(build2);
                           this.setView(132);
                           if ("atb".equals(get2.id)) {
                              this.viewport3D.yaw = 150.0F;
                              this.viewport3D.pitch = 25.0F;
                              this.viewport3D.zoom = 1.23F;
                           }

                           this.hoveredPresetDoc = null;
                           this.hoveredPresetId = null;
                           this.activeTab = 0;
                           this.flat = false;
                           this.rebuildControls();
                           this.cachedStats = StudioStats.compute(this.doc);
                           this.statusText = "Завантажено пресет: " + get2.name;
                           return;
                        }
                     }
                  }

                  if (this.activeTab == 3) {
                     if (this.ollamaUrlField != null) {
                        this.ollamaUrlField.mouseClicked(index, index2, index3);
                     }

                     if (this.ollamaModelField != null) {
                        this.ollamaModelField.mouseClicked(index, index2, index3);
                     }

                     if (this.geminiKeyField != null) {
                        this.geminiKeyField.mouseClicked(index, index2, index3);
                     }

                     if (this.groqKeyField != null) {
                        this.groqKeyField.mouseClicked(index, index2, index3);
                     }

                     if (this.openRouterKeyField != null) {
                        this.openRouterKeyField.mouseClicked(index, index2, index3);
                     }
                  }

                  this.lastMouseX = index;
                  this.lastMouseY = index2;
                  if (this.previewCamera() != null) {
                     int[] intArray = this.activeTab == 1 ? new int[]{10, 54, this.width - 20, this.height - 106} : this.modelRect();
                     if (index >= intArray[0] && index < intArray[0] + intArray[2] && index2 >= intArray[1] && index2 < intArray[1] + intArray[3]) {
                        this.manualPreview = true;
                        this.orbitPreview = true;
                     }
                  }

                  if (this.activeTab == 0) {
                     if (this.handleHotbarClick(index, index2)) {
                        if (index3 == 1 && !this.hotbarPinned[this.activeHotbarSlot] && !GuiScreen.isShiftKeyDown()) {
                           this.openPalette();
                        }

                        return;
                     }

                     int[] viewport3DRect = this.getViewport3DRect();
                     if (index >= viewport3DRect[0] && index <= viewport3DRect[0] + viewport3DRect[2] && index2 >= viewport3DRect[1] && index2 <= viewport3DRect[1] + viewport3DRect[3]) {
                        if (this.flat) {
                           this.activeBlock = this.canvas.press(this.doc, viewport3DRect, index, index2, index3, this.activeTool, this.activeBlock);
                           return;
                        }

                        if (index3 == 1) {
                           this.rotating3D = true;
                           return;
                        }

                        if (index3 == 2) {
                           this.panning3D = true;
                           return;
                        }

                        if (Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184)) {
                           Viewport3DRenderer.PickHit pickVoxel4 = this.viewport3D.pickVoxel(this.doc, index, index2, viewport3DRect[0], viewport3DRect[1], viewport3DRect[2], viewport3DRect[3]);
                           if (pickVoxel4 != null) {
                              this.activeBlock = this.doc.getBlock(pickVoxel4.x, pickVoxel4.y, pickVoxel4.z);
                              if (!this.hotbarPinned[this.activeHotbarSlot]) {
                                 this.hotbarBlocks[this.activeHotbarSlot] = this.activeBlock;
                              }

                              this.statusText = "Піпетка (Alt): " + this.activeBlock.getDisplayName();
                           }

                           return;
                        }

                        if (this.mode3D == 0) {
                           this.rotating3D = true;
                        } else if (this.mode3D == 2) {
                           Viewport3DRenderer.HandleType pickHandle2 = this.viewport3D.pickHandle(this.doc, index, index2, viewport3DRect[0], viewport3DRect[1], viewport3DRect[2], viewport3DRect[3]);
                           if (pickHandle2 != null) {
                              this.stretching3D = true;
                              this.viewport3D.activeHandle = pickHandle2;
                              this.stretchSnapshot = this.doc.createSnapshot();
                              this.stretchStartX = index;
                              this.stretchStartY = index2;
                              float[] project2 = this.viewport3D
                                 .project(
                                    this.doc,
                                    this.doc.getWidth() * 0.5F,
                                    this.doc.getHeight() * 0.5F,
                                    this.doc.getLength() * 0.5F,
                                    viewport3DRect[0],
                                    viewport3DRect[1],
                                    viewport3DRect[2],
                                    viewport3DRect[3]
                                 );
                              float scale = pickHandle2.sx == 0 ? this.doc.getWidth() * 0.5F : (pickHandle2.sx > 0 ? this.doc.getWidth() : 0.0F);
                              float scale2 = pickHandle2.sy == 0 ? this.doc.getHeight() * 0.5F : (pickHandle2.sy > 0 ? this.doc.getHeight() : 0.0F);
                              float scale3 = pickHandle2.sz == 0 ? this.doc.getLength() * 0.5F : (pickHandle2.sz > 0 ? this.doc.getLength() : 0.0F);
                              float[] project3 = this.viewport3D.project(this.doc, scale, scale2, scale3, viewport3DRect[0], viewport3DRect[1], viewport3DRect[2], viewport3DRect[3]);
                              float scale4 = project3[0] - project2[0];
                              float scale5 = project3[1] - project2[1];
                              float hypot2 = (float)Math.hypot(scale4, scale5);
                              if (hypot2 > 0.001F) {
                                 this.stretchDirX = scale4 / hypot2;
                                 this.stretchDirY = scale5 / hypot2;
                              } else {
                                 this.stretchDirX = 1.0F;
                                 this.stretchDirY = 0.0F;
                              }
                           } else {
                              this.rotating3D = true;
                           }
                        } else if (this.mode3D == 3) {
                           Viewport3DRenderer.PickHit pickVoxel2 = this.viewport3D.pickVoxel(this.doc, index, index2, viewport3DRect[0], viewport3DRect[1], viewport3DRect[2], viewport3DRect[3]);
                           if (pickVoxel2 != null) {
                              this.replaceTargetBlock = this.doc.getBlock(pickVoxel2.x, pickVoxel2.y, pickVoxel2.z);
                              this.ensureAllBlocksCache();
                              this.updateFilteredBlocks("");
                              this.replacePickerOpen = true;
                              this.rebuildControls();
                           } else {
                              this.statusText = "Натисни прямо на блок у схемі!";
                           }
                        } else if (this.mode3D == 1) {
                           Viewport3DRenderer.PickHit pickVoxel3 = this.viewport3D.pickVoxel(this.doc, index, index2, viewport3DRect[0], viewport3DRect[1], viewport3DRect[2], viewport3DRect[3]);
                           if (pickVoxel3 == null) {
                              pickVoxel3 = this.viewport3D.plane(this.doc, index, index2, viewport3DRect, this.doc.activeLayer);
                           }

                           if (pickVoxel3 != null) {
                              if (this.activeTool == ToolType.EYEDROPPER) {
                                 BlockEntry block2 = this.doc.getBlock(pickVoxel3.x, pickVoxel3.y, pickVoxel3.z);
                                 this.activeBlock = block2;
                                 if (!this.hotbarPinned[this.activeHotbarSlot]) {
                                    this.hotbarBlocks[this.activeHotbarSlot] = block2;
                                 }

                                 this.statusText = "Піпетка: " + block2.getDisplayName();
                              } else if (this.activeTool == ToolType.FILL) {
                                 this.doc.floodFill3DLayer(pickVoxel3.x, pickVoxel3.y, pickVoxel3.z, this.activeBlock);
                              } else {
                                 int index19 = this.activeTool != ToolType.ERASER && this.activeTool != ToolType.SELECT
                                    ? Math.max(0, Math.min(this.doc.getWidth() - 1, pickVoxel3.x + pickVoxel3.nx))
                                    : pickVoxel3.x;
                                 int index21 = this.activeTool != ToolType.ERASER && this.activeTool != ToolType.SELECT
                                    ? Math.max(0, Math.min(this.doc.getHeight() - 1, pickVoxel3.y + pickVoxel3.ny))
                                    : pickVoxel3.y;
                                 int index23 = this.activeTool != ToolType.ERASER && this.activeTool != ToolType.SELECT
                                    ? Math.max(0, Math.min(this.doc.getLength() - 1, pickVoxel3.z + pickVoxel3.nz))
                                    : pickVoxel3.z;
                                 this.building3D = true;
                                 this.buildStartX = index19;
                                 this.buildStartY = index21;
                                 this.buildStartZ = index23;
                                 this.buildCurX = index19;
                                 this.buildCurY = index21;
                                 this.buildCurZ = index23;
                                 this.buildDragStartMouseY = index2;
                                 this.updatePreviewBox();
                              }
                           } else {
                              this.rotating3D = true;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void updatePreviewBox() {
      this.viewport3D.hasPreviewBox = true;
      this.viewport3D.previewMinX = Math.min(this.buildStartX, this.buildCurX);
      this.viewport3D.previewMinY = Math.min(this.buildStartY, this.buildCurY);
      this.viewport3D.previewMinZ = Math.min(this.buildStartZ, this.buildCurZ);
      this.viewport3D.previewMaxX = Math.max(this.buildStartX, this.buildCurX);
      this.viewport3D.previewMaxY = Math.max(this.buildStartY, this.buildCurY);
      this.viewport3D.previewMaxZ = Math.max(this.buildStartZ, this.buildCurZ);
   }

   protected void mouseClickMove(int index, int index2, int index3, long time) {
      if (!GuiPresetCatalog.captured(this)) {
         if (this.overlay == 0) {
            super.mouseClickMove(index, index2, index3, time);
            int index4 = index - this.lastMouseX;
            int index5 = index2 - this.lastMouseY;
            if (this.orbitPreview && this.previewCamera() != null) {
               Viewport3DRenderer previewCamera2 = this.previewCamera();
               previewCamera2.yaw += index4 * 0.65F;
               previewCamera2.pitch = Math.max(-89.0F, Math.min(89.0F, previewCamera2.pitch + index5 * 0.65F));
            }

            this.lastMouseX = index;
            this.lastMouseY = index2;
            if (this.activeTab == 0) {
               int[] viewport3DRect = this.getViewport3DRect();
               if (this.flat) {
                  this.canvas.drag(this.doc, viewport3DRect, index, index2, index4, index5);
                  return;
               }

               if (this.stretching3D && this.stretchSnapshot != null && this.viewport3D.activeHandle != null) {
                  Viewport3DRenderer.HandleType activeHandle2 = this.viewport3D.activeHandle;
                  float scale = (index - this.stretchStartX) * this.stretchDirX + (index2 - this.stretchStartY) * this.stretchDirY;
                  if (activeHandle2.corner) {
                     float scale2 = 1.0F + scale * 0.015F;
                     scale2 = Math.max(0.25F, Math.min(6.0F, scale2));
                     int round3 = Math.round(this.stretchSnapshot.width * scale2);
                     int round4 = Math.round(this.stretchSnapshot.height * scale2);
                     int round5 = Math.round(this.stretchSnapshot.length * scale2);
                     this.doc.scaleFromSnapshot(this.stretchSnapshot, round3, round4, round5);
                     this.statusText = "Масштаб (всі боки): " + this.doc.getWidth() + "x" + this.doc.getHeight() + "x" + this.doc.getLength();
                  } else {
                     int round6 = Math.round(scale * 0.35F);
                     int index6 = this.stretchSnapshot.width + (activeHandle2.sx != 0 ? round6 : 0);
                     int index7 = this.stretchSnapshot.height + (activeHandle2.sy != 0 ? round6 : 0);
                     int index8 = this.stretchSnapshot.length + (activeHandle2.sz != 0 ? round6 : 0);
                     this.doc.scaleFromSnapshot(this.stretchSnapshot, index6, index7, index8);
                     this.statusText = "Розтягування: " + this.doc.getWidth() + "x" + this.doc.getHeight() + "x" + this.doc.getLength();
                  }
               } else if (this.building3D) {
                  if (GuiScreen.isCtrlKeyDown()) {
                     int round2 = Math.round((this.buildDragStartMouseY - index2) / 8.0F);
                     this.buildCurY = Math.max(0, Math.min(this.doc.getHeight() - 1, this.buildStartY + round2));
                     this.updatePreviewBox();
                     this.statusText = "Висота (Ctrl): Y="
                        + this.buildStartY
                        + ".."
                        + this.buildCurY
                        + " ("
                        + (Math.abs(this.buildCurY - this.buildStartY) + 1)
                        + " блоків)";
                  } else {
                     Viewport3DRenderer.PickHit pickVoxel2 = this.viewport3D.pickVoxel(this.doc, index, index2, viewport3DRect[0], viewport3DRect[1], viewport3DRect[2], viewport3DRect[3]);
                     if (pickVoxel2 == null) {
                        pickVoxel2 = this.viewport3D.plane(this.doc, index, index2, viewport3DRect, this.buildStartY);
                     }

                     if (pickVoxel2 != null) {
                        if (this.activeTool != ToolType.ERASER && this.activeTool != ToolType.SELECT) {
                           this.buildCurX = Math.max(0, Math.min(this.doc.getWidth() - 1, pickVoxel2.x + pickVoxel2.nx));
                           this.buildCurZ = Math.max(0, Math.min(this.doc.getLength() - 1, pickVoxel2.z + pickVoxel2.nz));
                        } else {
                           this.buildCurX = pickVoxel2.x;
                           this.buildCurZ = pickVoxel2.z;
                        }

                        this.buildCurY = this.buildStartY;
                        this.updatePreviewBox();
                        this.statusText = "Площина (тримай Ctrl для висоти): "
                           + (Math.abs(this.buildCurX - this.buildStartX) + 1)
                           + "x"
                           + (Math.abs(this.buildCurZ - this.buildStartZ) + 1);
                     }
                  }
               } else if (this.rotating3D) {
                  this.viewport3D.yaw += index4 * 0.65F;
                  this.viewport3D.pitch = Math.max(-89.0F, Math.min(89.0F, this.viewport3D.pitch + index5 * 0.65F));
               } else if (this.panning3D) {
                  this.viewport3D.panX += index4;
                  this.viewport3D.panY += index5;
               }
            }
         }
      }
   }

   protected void mouseMovedOrUp(int index, int index2, int index3) {
      if(overlay==65){if(stroke==index3)finishStroke();return;}
      if (!GuiPresetCatalog.captured(this)) {
         if (this.overlay == 0) {
            super.mouseMovedOrUp(index, index2, index3);
            if (index3 >= 0) {
               this.orbitPreview = false;
            }

            if (this.activeTab == 0 && this.flat && index3 >= 0) {
               if (this.canvas.release(this.doc)) {
                  this.ansShapeAfterSelection(index3);
                  this.cachedStats = StudioStats.compute(this.doc);
               }
            } else {
               if (index3 == 0 || index3 == 1 || index3 == 2) {
                  if (this.stretching3D) {
                     this.stretching3D = false;
                     this.viewport3D.activeHandle = null;
                     if (this.stretchSnapshot != null) {
                        this.doc.recordTransform("Stretch", this.stretchSnapshot);
                     }

                     this.stretchSnapshot = null;
                     this.cachedStats = StudioStats.compute(this.doc);
                     this.statusText = "Новий розмір: " + this.doc.getWidth() + "x" + this.doc.getHeight() + "x" + this.doc.getLength();
                  }

                  if (this.building3D) {
                     this.building3D = false;
                     this.viewport3D.hasPreviewBox = false;
                     int min2 = Math.min(this.buildStartX, this.buildCurX);
                     int max2 = Math.max(this.buildStartX, this.buildCurX);
                     int min3 = Math.min(this.buildStartY, this.buildCurY);
                     int max3 = Math.max(this.buildStartY, this.buildCurY);
                     int min4 = Math.min(this.buildStartZ, this.buildCurZ);
                     int max4 = Math.max(this.buildStartZ, this.buildCurZ);
                     if (this.activeTool == ToolType.SELECT) {
                        this.doc.setSelection(min2, min3, min4, max2, max3, max4);
                        this.ansShapeAfterSelection(index3);
                     } else {
                        BlockEntry blockEntry = this.activeTool == ToolType.ERASER ? BlockEntry.AIR : this.activeBlock;
                        boolean flag = this.activeTool == ToolType.RECT_HOLLOW;
                        this.doc.beginAction(this.activeTool == ToolType.ERASER ? "3D Erase" : "3D Build");

                        for (int index4 = min3; index4 <= max3; index4++) {
                           for (int index5 = min4; index5 <= max4; index5++) {
                              for (int index6 = min2; index6 <= max2; index6++) {
                                 if (!flag
                                    || index6 == min2
                                    || index6 == max2
                                    || min3 != max3 && (index4 == min3 || index4 == max3)
                                    || index5 == min4
                                    || index5 == max4) {
                                    this.doc.setBlockWithSymmetry(index6, index4, index5, blockEntry);
                                 }
                              }
                           }
                        }

                        this.doc.commitAction();
                        this.cachedStats = StudioStats.compute(this.doc);
                        this.statusText = "Побудовано " + (max2 - min2 + 1) + "x" + (max3 - min3 + 1) + "x" + (max4 - min4 + 1);
                     }
                  }

                  this.rotating3D = false;
                  this.panning3D = false;
               }
            }
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      if(walker!=null && overlay==65) {
         int wheel=Mouse.getEventDWheel();
         if(wheel!=0) {finishStroke(); kitSlot(activeHotbarSlot+(wheel>0?-1:1));}
         return;
      }
      if (!GuiPresetCatalog.wheel(this)) {
         if (this.overlay == 0) {
            int eventDWheel = Mouse.getEventDWheel();
            if (eventDWheel != 0) {
               if (this.replacePickerOpen) {
                  this.modScroll = Math.max(0, Math.min(Math.max(0, this.modList.size() - 9), this.modScroll + (eventDWheel > 0 ? -1 : 1)));
               } else if ((this.activeTab == 4 || this.activeTab == 5)
                  && (long)Mouse.getEventX() * this.width / this.mc.displayWidth < this.modelRect()[0]) {
                  this.movePage(this.activeTab == 5, eventDWheel > 0 ? -1 : 1);
               } else if (this.previewCamera() != null) {
                  Viewport3DRenderer previewCamera2 = this.previewCamera();
                  previewCamera2.zoom = Math.max(0.25F, Math.min(5.0F, previewCamera2.zoom * (eventDWheel > 0 ? 1.15F : 0.87F)));
               } else if (this.activeTab == 2) {
                  this.shortcut(eventDWheel > 0 ? 390 : 391);
               } else if (this.activeTab == 1) {
                  this.chatScroll = Math.max(0, Math.min(Math.max(0, CHAT_LOG.size() - 1), this.chatScroll + (eventDWheel > 0 ? 1 : -1)));
               } else if (this.activeTab == 0) {
                  if (this.flat) {
                     this.canvas.zoom(eventDWheel);
                     return;
                  }

                  this.viewport3D.zoom = Math.max(0.25F, Math.min(5.0F, this.viewport3D.zoom * (eventDWheel > 0 ? 1.15F : 0.87F)));
               }
            }
         }
      }
   }

   public void drawScreen(int index, int index2, float scale) {
      if (!GuiPresetCatalog.draw(this, index, index2, scale)) {
         long begin2 = FrameProfiler.begin();

         try {
            this.drawStudioFrame(index, index2, scale);
         } finally {
            FrameProfiler.end(begin2);
         }
      }
   }

   private void drawStudioFrame(int index, int index2, float scale) {
      if (Recovery.failed) {
         Recovery.failed = false;
         this.backed = null;
         this.statusText = "Помилка автозбереження. Перевір місце на диску";
      }

      if (System.currentTimeMillis() >= this.nextBackup) {
         if (this.doc.dirty) {
            this.backup();
         }

         this.nextBackup = System.currentTimeMillis() + 30000L;
      }

      if (this.overlay != 0) {
         this.modalDraw();
      } else {
         DarkPurpleStyle.backdrop(this.width, this.height);
         drawRect(0, 0, this.width, 27, UiTheme.BG_HEADER);
         if (DarkPurpleStyle.winter) Winter.garland(0, 26, this.width);
         UiTheme.icon(0, 7, 7, UiTheme.ACCENT_CYAN);
         this.label("ANS AI Studio", 25, 10, 81, UiTheme.TEXT_PRIMARY);
         drawRect(0, this.height - 17, this.width, this.height, UiTheme.BG_HEADER);
         if (this.activeTab == 0) {
            this.drawWorkspace(index, index2);
            if (this.building3D || this.stretching3D) {
               String text2 = this.building3D
                  ? Math.abs(this.buildCurX - this.buildStartX)
                     + 1
                     + "×"
                     + (Math.abs(this.buildCurY - this.buildStartY) + 1)
                     + "×"
                     + (Math.abs(this.buildCurZ - this.buildStartZ) + 1)
                  : this.doc.getWidth() + "×" + this.doc.getHeight() + "×" + this.doc.getLength();
               int index3 = this.fontRendererObj.getStringWidth(text2) + 10;
               UiTheme.drawPanel(index + 12, index2 - 14, index3, 14, DarkPurpleStyle.PANEL_BG, UiTheme.ACCENT_AMBER);
               this.drawString(this.fontRendererObj, text2, index + 17, index2 - 11, UiTheme.ACCENT_AMBER);
            }
         } else if (this.activeTab == 1) {
            this.drawAiChatTab();
         } else if (this.activeTab == 2) {
            this.drawPresetsTab(index, index2);
         } else if (this.activeTab == 4) {
            this.modelPanel(false);
         } else if (this.activeTab == 5) {
            this.modelPanel(true);
         } else if (this.activeTab == 3) {
            this.drawSettingsTab();
         }

         if (this.replacePickerOpen) {
            this.drawNeiPickerModal(index, index2);
         }

         super.drawScreen(index, index2, scale);
         String statusText2 = this.statusText;

         for (Object object2 : this.buttonList) {
            if (object2 instanceof UiTheme.FlatButton && ((UiTheme.FlatButton)object2).over()) {
               statusText2 = ((UiTheme.FlatButton)object2).hint;
            }
         }

         if (!this.replacePickerOpen && this.activeTab == 0 && index2 >= this.layout.barY && index2 < this.height - 17) {
            statusText2 = "ПКМ  вибрати блок    Shift + ЛКМ  закріпити    1–0  слот";
         }

         if (this.clearUntil > System.currentTimeMillis()) {
            statusText2 = this.statusText;
         }

         drawRect(6, this.height - 10, 10, this.height - 6, UiTheme.ACCENT_CYAN);
         String frameMetrics2 = DarkPurpleStyle.frameMetrics();
         int index4 = frameMetrics2.isEmpty() ? 0 : this.fontRendererObj.getStringWidth(frameMetrics2) + 6;
         this.label(this.ansShapeFooter(statusText2), 16, this.height - 12, this.width - 22 - index4, UiTheme.TEXT_MUTED);
         if (index4 > 0) {
            this.drawString(this.fontRendererObj, frameMetrics2, this.width - index4, this.height - 12, UiTheme.TEXT_DIM);
         }
      }
   }

   private void drawItemIcon(ItemStack itemStack, int index, int index2) {
      if (itemStack != null) {
         GL11.glPushAttrib(1048575);
         RenderHelper.enableGUIStandardItemLighting();
         GL11.glEnable(32826);
         GL11.glEnable(2929);
         itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), itemStack, index, index2);
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(2929);
         GL11.glPopAttrib();
      }
   }

   private void drawHotbar() {
      int barY2 = this.layout.barY;
      drawRect(0, barY2, this.width, this.height - 17, UiTheme.BG_HEADER);

      for (int index = 0; index < 10; index++) {
         int index2 = this.layout.slotX + index * this.layout.slotW;
         int index3 = this.layout.slotW - 2;
         boolean flag = index == this.activeHotbarSlot;
         drawRect(index2, barY2 + 2, index2 + index3, barY2 + 25, flag ? DarkPurpleStyle.SELECTED : UiTheme.BG_CARD);
         if (flag) {
            drawRect(index2, barY2 + 24, index2 + index3, barY2 + 26, UiTheme.ACCENT_CYAN);
         }

         if (this.hotbarPinned[index]) {
            drawRect(index2 + index3 - 5, barY2 + 3, index2 + index3 - 2, barY2 + 6, UiTheme.ACCENT_AMBER);
         }

         if (this.hotbarBlocks[index] != null) {
            this.drawItemIcon(this.hotbarBlocks[index].toItemStack(), index2 + (index3 - 16) / 2, barY2 + 5);
         }

         this.fontRendererObj.drawStringWithShadow("" + (index + 1) % 10, index2 + 1, barY2 + 3, UiTheme.TEXT_PRIMARY);
      }

      if (this.layout.slotX > 87) {
         this.label("ПАЛІТРА", 10, barY2 + 10, this.layout.slotX - 12, UiTheme.TEXT_DIM);
      }

      int index4 = this.layout.slotX + 10 * this.layout.slotW;
      if (this.width - index4 > 62) {
         this.label(this.activeBlock.getDisplayName(), index4 + 6, barY2 + 10, this.width - index4 - 10, UiTheme.TEXT_MUTED);
      }
   }

   private void drawNeiPickerModal(int index, int index2) {
      DarkPurpleStyle.dim(this.width, this.height);
      int[] pickerRect = this.getPickerRect();
      int index3 = pickerRect[0];
      int index4 = pickerRect[1];
      int index5 = pickerRect[2];
      int index6 = pickerRect[3];
      UiTheme.drawPanel(index3, index4, index5, index6, UiTheme.BG_PANEL, UiTheme.ACCENT_CYAN);
      this.drawString(
         this.fontRendererObj,
         "NEI Заміна: '" + (this.replaceTargetBlock != null ? this.replaceTargetBlock.getDisplayName() : "") + "'  (@mod для фільтру)",
         index3 + 12,
         index4 + 10,
         UiTheme.ACCENT_AMBER
      );
      if (this.pickerSearchField != null) {
         DarkPurpleStyle.field(this.pickerSearchField);
      }

      int index7 = index3 + index5 - 102;
      int index8 = index4 + 28;
      UiTheme.drawPanel(index7 - 2, index8 - 2, 96, 148, UiTheme.BG_INPUT, UiTheme.BORDER_SUBTLE);

      for (int index9 = 0; index9 < 9; index9++) {
         int index10 = this.modScroll + index9;
         if (index10 >= this.modList.size()) {
            break;
         }

         String get2 = this.modList.get(index10);
         int index11 = index8 + index9 * 16;
         boolean equalsIgnoreCase2 = get2.equalsIgnoreCase(this.selectedModFilter);
         if (equalsIgnoreCase2) {
            drawRect(index7, index11, index7 + 92, index11 + 15, UiTheme.BG_CARD);
         }

         String trimStringToWidth2 = this.fontRendererObj.trimStringToWidth(get2, 88);
         this.drawString(this.fontRendererObj, trimStringToWidth2, index7 + 3, index11 + 4, equalsIgnoreCase2 ? UiTheme.ACCENT_AMBER : UiTheme.TEXT_MUTED);
      }

      int pickerColumns2 = this.pickerColumns();
      int index16 = index3 + 12;
      int index17 = index4 + 52;
      int index18 = this.pickerPage * this.pickerCount();
      BlockEntry blockEntry = null;

      for (int index19 = 0; index19 < this.pickerCount() && index18 + index19 < this.filteredBlocks.size(); index19++) {
         int index12 = index19 % pickerColumns2;
         int index13 = index19 / pickerColumns2;
         int index14 = index16 + index12 * 32;
         int index15 = index17 + index13 * 32;
         BlockEntry get3 = this.filteredBlocks.get(index18 + index19);
         boolean flag = index >= index14 && index <= index14 + 28 && index2 >= index15 && index2 <= index15 + 28;
         UiTheme.drawPanel(index14, index15, 28, 28, flag ? DarkPurpleStyle.SELECTED : UiTheme.BG_CARD, flag ? UiTheme.ACCENT_CYAN : UiTheme.BORDER_SUBTLE);
         this.drawItemIcon(get3.toItemStack(), index14 + 6, index15 + 6);
         if (flag) {
            blockEntry = get3;
         }
      }

      int max2 = Math.max(1, (this.filteredBlocks.size() + this.pickerCount() - 1) / this.pickerCount());
      this.drawString(
         this.fontRendererObj,
         "Стор. " + (this.pickerPage + 1) + "/" + max2 + " (" + this.filteredBlocks.size() + ")",
         index3 + 156,
         index4 + index6 - 20,
         UiTheme.TEXT_MUTED
      );
      if (blockEntry != null) {
         int index20 = Math.max(this.fontRendererObj.getStringWidth(blockEntry.getDisplayName()), this.fontRendererObj.getStringWidth(blockEntry.getSpec())) + 12;
         int min2 = Math.min(this.width - index20 - 4, index + 10);
         int min3 = Math.min(this.height - 32, index2 - 12);
         UiTheme.drawPanel(min2, min3, index20, 26, DarkPurpleStyle.PANEL_BG, UiTheme.ACCENT_CYAN);
         this.drawString(this.fontRendererObj, blockEntry.getDisplayName(), min2 + 6, min3 + 4, UiTheme.TEXT_PRIMARY);
         this.drawString(this.fontRendererObj, blockEntry.getSpec(), min2 + 6, min3 + 15, UiTheme.TEXT_DIM);
      }
   }

   private int aiSide() {
      return this.width < 490 ? 0 : Math.min(224, this.width / 3);
   }

   private void aiControls() {
      if (this.pending != null) {
         this.addFlat(218, this.width / 2 - 110, this.height - 43, 106, 20, "Застосувати", true, UiTheme.ACCENT_GREEN);
         this.addFlat(219, this.width / 2 + 4, this.height - 43, 106, 20, "Відхилити", false, UiTheme.ACCENT_RED);
      } else {
         int index = this.aiSide() + 10;
         int index2 = this.width - index - 10;
         int index3 = (index2 - 6) / 3;
         this.addFlat(202, index, 36, index3, 19, StudioConfig.aiProvider.label, true, UiTheme.ACCENT_CYAN);
         this.addFlat(207, index + index3 + 3, 36, index3, 19, this.aiEditMode ? "Редагування" : "Нова схема", this.aiEditMode, UiTheme.ACCENT_AMBER);
         this.addFlat(215, index + 2 * index3 + 6, 36, index3, 19, "Стиль запиту", this.multiPassAi, UiTheme.ACCENT_GREEN);
         String text2 = this.promptField == null ? "" : this.promptField.getText();
         this.promptField = new GuiTextField(this.fontRendererObj, index + 1, this.height - 68, index2 - 83, 21);
         this.promptField.setMaxStringLength(800);
         this.promptField.setText(text2);
         this.promptField.setFocused(true);
         this.addFlat(200, index + index2 - 77, this.height - 69, 77, 23, this.aiBusy ? "Генерація" : "Надіслати", true, UiTheme.ACCENT_CYAN);
         this.addFlat(216, index, this.height - 40, index3, 17, "Фото AI", false, UiTheme.ACCENT_AMBER);
         this.addFlat(208, index + index3 + 3, this.height - 40, index3, 17, "Ще варіант", false, UiTheme.ACCENT_CYAN);
         this.addFlat(4, index + 2 * index3 + 6, this.height - 40, index3, 17, "Модель", false, UiTheme.ACCENT_CYAN);
         this.aiNameField = null;
         if (this.aiSide() > 0) {
            this.aiNameField = new GuiTextField(this.fontRendererObj, 10, this.height - 68, this.aiSide() - 20, 19);
            this.aiNameField.setMaxStringLength(64);
            this.aiNameField.setText(this.doc.getName());
            this.addFlat(205, 9, this.height - 41, this.aiSide() / 2 - 11, 18, "В Schem", false, UiTheme.ACCENT_CYAN);
            this.addFlat(206, this.aiSide() / 2 + 2, this.height - 41, this.aiSide() / 2 - 11, 18, "Зберегти", false, UiTheme.ACCENT_CYAN);
         }

         this.ansPatchAddClear();
      }
   }

   private void drawAiChatTab() {
      if (this.pending != null) {
         this.preview.showAxes = false;
         if (!this.manualPreview && StudioConfig.spinPreview) {
            this.preview.yaw = (float)(System.currentTimeMillis() % 32000L) * 0.01125F;
         }

         this.preview.render(this.pending.document, 10, 54, this.width - 20, this.height - 106);
         this.label(this.pending.source + "   /   " + this.pending.message, 14, 37, this.width - 28, UiTheme.ACCENT_CYAN);
      } else {
         int index = this.aiSide() + 10;
         int index2 = this.width - index - 10;
         if (this.aiSide() > 0) {
            drawRect(0, 28, this.aiSide(), this.height - 17, UiTheme.BG_PANEL);
            this.label("ПОТОЧНА СХЕМА", 10, 42, this.aiSide() - 20, UiTheme.TEXT_DIM);
            this.preview.showAxes = false;
            this.preview.yaw = 38.0F;
            this.preview.render(this.doc, 6, 59, this.aiSide() - 12, this.height - 150);
            this.label(
               this.doc.getWidth() + " × " + this.doc.getHeight() + " × " + this.doc.getLength(),
               10,
               this.height - 84,
               this.aiSide() - 20,
               UiTheme.ACCENT_CYAN
            );
            DarkPurpleStyle.field(this.aiNameField);
         }

         drawRect(index, 61, index + index2, this.height - 76, UiTheme.BG_PANEL);
         this.label("Без API: /local box", index + 10, 64, index2 - 100, UiTheme.TEXT_DIM);
         int max2 = Math.max(0, CHAT_LOG.size() - this.chatScroll);
         int index3 = this.height - 82;

         for (int index4 = max2 - 1; index4 >= 0 && index3 > 86; index4--) {
            GuiAnsStudio.ChatEntry get2 = CHAT_LOG.get(index4);
            List listFormattedStringToWidth2 = this.fontRendererObj.listFormattedStringToWidth(get2.text, index2 - 28);
            int min2 = Math.min(listFormattedStringToWidth2.size(), (index3 - 78) / 11);
            if (min2 < 1) {
               break;
            }

            int index5 = index3 - 11 * min2;
            drawRect(index + 7, index5, index + 9, index3, get2.isUser ? UiTheme.ACCENT_CYAN : get2.color);

            for (int index6 = 0; index6 < min2; index6++) {
               this.label(String.valueOf(listFormattedStringToWidth2.get(index6)), index + 15, index5 + 1 + index6 * 11, index2 - 25, get2.isUser ? UiTheme.TEXT_PRIMARY : get2.color);
            }

            index3 = index5 - 9;
         }

         DarkPurpleStyle.field(this.promptField);
         this.ansPatchDrawProgress();
      }
   }

   private void drawPresetsTab(int index, int index2) {
      byte value2 = 16;
      if (this.presetSearchField != null) {
         DarkPurpleStyle.field(this.presetSearchField);
      }

      this.drawString(this.fontRendererObj, "" + this.filteredPresets.size(), value2 + 188, 43, UiTheme.TEXT_MUTED);
      int cardWidth2 = this.cardWidth();
      byte value3 = 38;
      int index3 = this.presetPage * this.presetCount();

      for (int index4 = 0; index4 < this.presetCount() && index3 + index4 < this.filteredPresets.size(); index4++) {
         OfflinePresetLibrary.PresetInfo get2 = this.filteredPresets.get(index3 + index4);
         int index5 = index4 % this.presetColumns();
         int index6 = index4 / this.presetColumns();
         int index7 = value2 + index5 * (cardWidth2 + 8);
         int index8 = 84 + index6 * (value3 + 6);
         boolean flag = index >= index7 && index <= index7 + cardWidth2 && index2 >= index8 && index2 <= index8 + value3;
         UiTheme.drawPanel(index7, index8, cardWidth2, value3, flag ? DarkPurpleStyle.SELECTED : UiTheme.BG_CARD, flag ? UiTheme.ACCENT_AMBER : UiTheme.BORDER_SUBTLE);
         this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(get2.name, cardWidth2 - 12), index7 + 6, index8 + 7, UiTheme.TEXT_PRIMARY);
         this.drawString(this.fontRendererObj, get2.category + "   /   " + PRESET_SCALES[this.presetScaleIdx], index7 + 6, index8 + 21, UiTheme.TEXT_DIM);
      }

      OfflinePresetLibrary.PresetInfo presetInfo = null;

      for (int index11 = 0; index11 < this.presetCount() && index3 + index11 < this.filteredPresets.size(); index11++) {
         int index13 = index11 % this.presetColumns();
         int index15 = index11 / this.presetColumns();
         int index16 = value2 + index13 * (cardWidth2 + 8);
         int index17 = 84 + index15 * (value3 + 6);
         if (index >= index16 && index <= index16 + cardWidth2 && index2 >= index17 && index2 <= index17 + value3) {
            presetInfo = LocalPresets.hover(this.filteredPresets.get(index3 + index11));
            break;
         }
      }

      if (presetInfo != null && !presetInfo.id.equals(this.hoveredPresetId)) {
         this.hoveredPresetId = presetInfo.id;
         this.hoveredPresetDoc = OfflinePresetLibrary.buildPreset(presetInfo);
         if (this.presetScaleIdx > 0) {
            float scale = 1.0F + this.presetScaleIdx * 0.5F;
            this.hoveredPresetDoc.resizeScale(scale, scale, scale);
         }

         this.previewStats = StudioStats.compute(this.hoveredPresetDoc);
      }

      int index12 = this.width < 520 ? 122 : 184;
      int index14 = this.width - index12 - 16;
      UiTheme.drawPanel(index14, 84, index12, this.height - 150, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      StudioDocument studioDocument = this.hoveredPresetDoc != null ? this.hoveredPresetDoc : this.doc;
      int min3 = Math.min(110, Math.max(40, (this.height - 184) / 2));
      UiTheme.drawPanel(index14 + 6, 90, index12 - 12, min3, DarkPurpleStyle.PANEL_BG, UiTheme.BORDER_SUBTLE);
      if (studioDocument != null) {
         if (StudioConfig.spinPreview) {
            this.presetPreviewViewport.yaw = (float)(System.currentTimeMillis() % 32000L) * 0.01125F;
         }

         this.presetPreviewViewport.pitch = 26.0F;
         this.presetPreviewViewport.showAxes = false;
         this.presetPreviewViewport.showHandles = false;
         this.presetPreviewViewport.render(studioDocument, index14 + 6, 90, index12 - 12, min3);
      }

      int index18 = 96 + min3;
      this.drawString(this.fontRendererObj, this.hoveredPresetDoc != null ? "Прев'ю + BOM" : "Ресурси (BOM)", index14 + 8, index18, UiTheme.ACCENT_CYAN);
      if (this.cachedStats == null) {
         this.cachedStats = StudioStats.compute(this.doc);
      }

      StudioStats studioStats = this.hoveredPresetDoc == null ? this.cachedStats : this.previewStats;
      int min2 = Math.min(Math.max(0, (this.height - 68 - index18 - 14) / 18), studioStats.materials.size());

      for (int index9 = 0; index9 < min2; index9++) {
         StudioStats.MaterialCount get3 = studioStats.materials.get(index9);
         int index10 = index18 + 14 + index9 * 18;
         ItemStack itemStack = get3.entry.toItemStack();
         if (itemStack != null) {
            this.drawItemIcon(itemStack, index14 + 8, index10);
         }

         this.drawString(
            this.fontRendererObj, this.fontRendererObj.trimStringToWidth(get3.entry.getDisplayName(), index12 - 74), index14 + 28, index10 + 4, UiTheme.TEXT_PRIMARY
         );
         this.drawString(this.fontRendererObj, String.valueOf(get3.count), index14 + index12 - 40, index10 + 4, UiTheme.ACCENT_AMBER);
      }

      int max2 = Math.max(1, (this.filteredPresets.size() + this.presetCount() - 1) / this.presetCount());
      this.drawString(this.fontRendererObj, "Стор. " + (this.presetPage + 1) + "/" + max2, this.width - 83, 43, UiTheme.TEXT_MUTED);
   }

   private boolean campus() {
      return this.genParams.type == AdvancedGenerators.GenType.AREA_PLAN;
   }

   private void movePage(boolean flag, int index) {
      int index2 = flag ? GtnhComplexBuilder.ComplexType.values().length : AdvancedGenerators.GenType.values().length;
      int index3 = (index2 + 9) / 10;
      if (flag) {
         this.factoryPage = Math.floorMod(this.factoryPage + index, index3);
      } else {
         this.shapePage = Math.floorMod(this.shapePage + index, index3);
      }

      this.rebuildControls();
   }

   private void setVariant(int index) {
      this.genParams.variant = Math.floorMod(index, this.genParams.type.variants.length);
      this.genPreviewDoc = AdvancedGenerators.generate(this.genParams);
      this.statusText = this.campus()
         ? AreaPlanner.info(this.genParams.variant)
         : this.genParams.type.label + " / " + this.genParams.type.variants[this.genParams.variant];
      this.rebuildControls();
   }

   private int[] modelRect() {
      int index = this.width >= 620 ? 134 : (this.width >= 420 ? 100 : 80);
      int index2 = this.width >= 620 ? 162 : (this.width >= 420 ? 126 : 100);
      return new int[]{index + 5, 34, this.width - index - index2 - 10, this.height - (this.activeTab == 4 ? 102 : 60)};
   }

   private Viewport3DRenderer previewCamera() {
      if (this.activeTab == 1 && this.pending != null) {
         return this.preview;
      } else if (this.activeTab == 5) {
         return this.gtnhViewport;
      } else {
         return this.activeTab == 4 ? this.genViewport : null;
      }
   }

   private void modelControls(boolean flag) {
      int[] modelRect2 = this.modelRect();
      int index = modelRect2[0] + modelRect2[2] + 10;
      int index2 = this.width - index - 5;
      int index3 = flag ? GtnhComplexBuilder.ComplexType.values().length : AdvancedGenerators.GenType.values().length;
      int index4 = flag ? this.factoryPage : this.shapePage;
      int min2 = Math.min(26, (this.height - 94) / 10);

      for (int index5 = index4 * 10; index5 < Math.min(index3, index4 * 10 + 10); index5++) {
         String text2 = flag ? GtnhComplexBuilder.ComplexType.values()[index5].label : AdvancedGenerators.GenType.values()[index5].label;
         boolean flag2 = index5 == (flag ? this.gtnhType.ordinal() : this.genParams.type.ordinal());
         this.addFlat((flag ? 5000 : 7000) + index5, 5, 47 + index5 % 10 * min2, modelRect2[0] - 15, min2 - 1, text2, flag2, UiTheme.ACCENT_CYAN);
      }

      int index8 = 47 + 10 * min2 + 2;
      this.addFlat(1260, 5, index8, 18, 17, "<", false, UiTheme.ACCENT_CYAN);
      this.addFlat(1261, modelRect2[0] - 28, index8, 18, 17, ">", false, UiTheme.ACCENT_CYAN);
      int min3 = Math.min(25, (this.height - 69) / 10);

      for (int index9 = 0; index9 < (!flag && !this.campus() ? 5 : 1); index9++) {
         int index6 = (flag ? 922 : 850) + 2 * index9;
         this.addFlat(index6, index, 47 + index9 * min3, 16, min3 - 2, "-", false, UiTheme.ACCENT_CYAN);
         this.addFlat(index6 + 1, index + index2 - 16, 47 + index9 * min3, 16, min3 - 2, "+", false, UiTheme.ACCENT_CYAN);
      }

      if (flag) {
         this.addFlat(924, index, 47 + min3, index2, min3 - 2, this.gtnhMega ? "MEGA" : "Стандарт", this.gtnhMega, UiTheme.ACCENT_CYAN);
         this.addFlat(925, index, 47 + 6 * min3, index2, min3 - 2, "До редактора", true, UiTheme.ACCENT_GREEN);
         this.addFlat(926, index, 47 + 7 * min3, index2, min3 - 2, "У Schematica", false, UiTheme.ACCENT_CYAN);
         this.addFlat(927, index, 47 + 8 * min3, index2, min3 - 2, "AutoBuilder", false, UiTheme.ACCENT_CYAN);
         this.addFlat(928, index, 47 + 9 * min3, index2, min3 - 2, "Зберегти", false, UiTheme.ACCENT_CYAN);
      } else {
         if (!this.campus()) {
            this.addFlat(
               860, index, 47 + 5 * min3, index2 / 2 - 1, min3 - 2, this.genParams.hollow ? "Контур" : "Заливка", this.genParams.hollow, UiTheme.ACCENT_CYAN
            );
            this.addFlat(861, index + index2 / 2 + 1, 47 + 5 * min3, index2 / 2 - 1, min3 - 2, "Інший", false, UiTheme.ACCENT_AMBER);
            this.addFlat(862, index, 47 + 6 * min3, index2, min3 - 2, this.genParams.primary.getDisplayName(), false, UiTheme.ACCENT_CYAN);
         } else {
            for (int index10 = 0; index10 < 5; index10++) {
               int index11 = this.genParams.variant / 5 * 5 + index10;
               this.addFlat(
                  1270 + index11,
                  index,
                  47 + (index10 + 1) * min3,
                  index2,
                  min3 - 2,
                  AreaPlanner.STAGES[index11],
                  this.genParams.variant == index11,
                  UiTheme.ACCENT_CYAN
               );
            }

            this.addFlat(1290, index, 47 + 6 * min3, index2, min3 - 2, "Далі +5", false, UiTheme.ACCENT_AMBER);
         }

         this.addFlat(863, index, 47 + 7 * min3, index2, min3 - 2, "До редактора", true, UiTheme.ACCENT_GREEN);
         this.addFlat(864, index, 47 + 8 * min3, index2, min3 - 2, "У Schematica", false, UiTheme.ACCENT_CYAN);
         this.addFlat(865, index, 47 + 9 * min3, index2, min3 - 2, "Зберегти", false, UiTheme.ACCENT_CYAN);
         this.genTextField = new GuiTextField(this.fontRendererObj, modelRect2[0] + 2, this.height - 61, modelRect2[2] - 4, 17);
         this.genTextField.setMaxStringLength(32);
         this.genTextField.setText(this.genParams.customText == null ? "" : this.genParams.customText);
         String[] string = new String[]{"Назва", "Заміна", "PNG"};
         int[] intArray = new int[]{880, 881, 870};

         for (int index7 = 0; index7 < 3; index7++) {
            this.addFlat(intArray[index7], modelRect2[0] + index7 * (modelRect2[2] / 3), this.height - 40, modelRect2[2] / 3 - 2, 17, string[index7], false, UiTheme.ACCENT_CYAN);
         }
      }
   }

   private void modelPanel(boolean flag) {
      int[] modelRect2 = this.modelRect();
      int index = modelRect2[0] + modelRect2[2] + 10;
      int index2 = this.width - index - 5;
      int min2 = Math.min(25, (this.height - 69) / 10);
      drawRect(0, 28, modelRect2[0] - 5, this.height - 18, UiTheme.BG_PANEL);
      drawRect(index - 5, 28, this.width, this.height - 18, UiTheme.BG_PANEL);
      this.label(flag ? "КОМПЛЕКСИ" : "ФОРМИ", 8, 34, modelRect2[0] - 16, UiTheme.TEXT_DIM);
      int index3 = flag ? GtnhComplexBuilder.ComplexType.values().length : AdvancedGenerators.GenType.values().length;
      String text2 = 1 + (flag ? this.factoryPage : this.shapePage) + "/" + (index3 + 9) / 10;
      this.label(
         text2,
         (modelRect2[0] - 5 - this.fontRendererObj.getStringWidth(text2)) / 2,
         53 + 10 * Math.min(26, (this.height - 94) / 10),
         modelRect2[0] - 44,
         UiTheme.ACCENT_CYAN
      );
      this.label(!flag && this.campus() ? "ЕТАП GTNH" : "ПАРАМЕТРИ", index + 2, 34, index2 - 4, UiTheme.TEXT_DIM);
      StudioDocument studioDocument = flag ? this.gtnhResult.doc : this.genPreviewDoc;
      Viewport3DRenderer previewCamera2 = this.previewCamera();
      if (!this.manualPreview && StudioConfig.spinPreview) {
         previewCamera2.yaw = (float)(System.currentTimeMillis() % 32000L) * 0.01125F;
      }

      previewCamera2.showAxes = false;
      if (!this.replacePickerOpen && studioDocument != null) {
         previewCamera2.render(studioDocument, modelRect2[0], modelRect2[1], modelRect2[2], modelRect2[3]);
         this.label(flag ? this.gtnhType.label : this.genParams.type.label, modelRect2[0] + 6, 40, modelRect2[2] - 12, UiTheme.TEXT_PRIMARY);
         this.label(
            studioDocument.getWidth() + " × " + studioDocument.getHeight() + " × " + studioDocument.getLength(), modelRect2[0] + 6, modelRect2[1] + modelRect2[3] - 13, modelRect2[2] - 12, UiTheme.ACCENT_CYAN
         );
      }

      String[] textArray = flag
         ? new String[]{"× " + this.gtnhScale}
         : new String[]{
            this.genParams.type.variants[this.genParams.variant % this.genParams.type.variants.length],
            "X   " + this.genParams.width,
            "Y   " + this.genParams.height,
            "Z   " + this.genParams.length,
            "Товщ. " + this.genParams.thickness
         };
      if (!flag) {
         this.label(this.genParams.type.variants[this.genParams.variant], modelRect2[0] + 6, 53, modelRect2[2] - 12, UiTheme.ACCENT_AMBER);
         if (this.campus()) {
            textArray = new String[]{this.genParams.variant + 1 + " / 20"};
            this.label(AreaPlanner.info(this.genParams.variant), modelRect2[0] + 6, modelRect2[1] + modelRect2[3] - 27, modelRect2[2] - 12, UiTheme.TEXT_MUTED);
         } else {
            textArray[0] = this.genParams.variant + 1 + " / " + this.genParams.type.variants.length;
         }
      }

      for (int index4 = 0; index4 < textArray.length; index4++) {
         String trimStringToWidth2 = this.fontRendererObj.trimStringToWidth(textArray[index4], index2 - 36);
         this.label(trimStringToWidth2, index + (index2 - this.fontRendererObj.getStringWidth(trimStringToWidth2)) / 2, 47 + index4 * min2 + (min2 - 10) / 2, index2 - 34, UiTheme.TEXT_PRIMARY);
      }

      if (flag) {
         this.label("Блоки  " + this.gtnhResult.totalBlocks, index, 48 + 3 * min2, index2, UiTheme.ACCENT_CYAN);
         this.label("Стаки  " + (this.gtnhResult.totalBlocks + 63) / 64, index, 49 + 4 * min2, index2, UiTheme.TEXT_MUTED);
         this.label(IndustrialSites.description(this.gtnhType), modelRect2[0] + 6, 53, modelRect2[2] - 12, UiTheme.TEXT_DIM);
         this.label(this.gtnhResult.note, modelRect2[0] + 6, modelRect2[1] + modelRect2[3] - 26, modelRect2[2] - 12, UiTheme.ACCENT_AMBER);
      } else {
         DarkPurpleStyle.field(this.genTextField);
      }
   }

   private void drawSettingsTab() {
      int max2 = Math.max(12, (this.width - 490) / 2);
      UiTheme.drawPanel(max2 - 6, 35, this.width - 2 * max2 + 12, Math.min(this.height - 57, 204), UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      this.drawString(this.fontRendererObj, "ANS AI Studio / v1.5.0 BETA", max2 + 3, 46, UiTheme.ACCENT_CYAN);
      this.label("Провайдер: " + StudioConfig.aiProvider.label, max2 + 3, 61, this.width - 2 * max2 - 6, UiTheme.TEXT_MUTED);
      this.label("F10 — інструменти сцени · F4 — чистий вигляд", max2 + 3, 182, this.width - 2 * max2 - 6, UiTheme.TEXT_MUTED);
   }

   private void openSchematicFileChooser() {
      this.statusText = "Відкриваю вибір файлу (.schematic / .schem / .nbt)...";
      new Thread(
            new Runnable() {
               @Override
               public void run() {
                  try {
                     JFileChooser jFileChooser = new JFileChooser();
                     jFileChooser.setDialogTitle("Імпорт схеми (1.7.10 — 1.21)");
                     jFileChooser.setFileFilter(new FileNameExtensionFilter("Schematics (*.schematic, *.schem, *.nbt)", "schematic", "schem", "nbt"));
                     int showOpenDialog2 = jFileChooser.showOpenDialog(null);
                     if (showOpenDialog2 != 0) {
                        return;
                     }

                     final File var3 = jFileChooser.getSelectedFile();
                     final StudioDocument var4 = MultiFormatIO.importAny(var3);
                     GuiAnsStudio.this.mc
                        .func_152344_a(
                           new Runnable() {
                              @Override
                              public void run() {
                                 if (var4 != null) {
                                    GuiAnsStudio.this.doc.acceptGenerated(var4);
                                    GuiAnsStudio.this.cachedStats = StudioStats.compute(GuiAnsStudio.this.doc);
                                    GuiAnsStudio.this.statusText = "Імпортовано: "
                                       + var3.getName()
                                       + " ["
                                       + GuiAnsStudio.this.doc.getWidth()
                                       + "x"
                                       + GuiAnsStudio.this.doc.getHeight()
                                       + "x"
                                       + GuiAnsStudio.this.doc.getLength()
                                       + "]";
                                    if (GuiAnsStudio.this.saveNameField != null) {
                                       GuiAnsStudio.this.saveNameField.setText(GuiAnsStudio.this.doc.getName());
                                    }
                                 } else {
                                    GuiAnsStudio.this.statusText = "Не вдалося імпортувати: " + var3.getName();
                                 }

                                 if (GuiAnsStudio.this.mc.currentScreen == GuiAnsStudio.this) {
                                    GuiAnsStudio.this.rebuildControls();
                                 }
                              }
                           }
                        );
                  } catch (Throwable throwable) {
                     GuiAnsStudio.this.mc.func_152344_a(new Runnable() {
                        @Override
                        public void run() {
                           GuiAnsStudio.this.statusText = "Помилка вибору файлу.";
                        }
                     });
                  }
               }
            },
            "ANS-Import-Chooser"
         )
         .start();
   }

   private void openImageToSchematicChooser() {
      this.startRequest();
      final String var1 = this.promptField != null ? this.promptField.getText().trim() : "";
      this.statusText = "Обери скріншот або концепт-арт (.png/.jpg) для AI Vision...";
      new Thread(
            new Runnable() {
               @Override
               public void run() {
                  try {
                     JFrame var1x = new JFrame();
                     var1x.setAlwaysOnTop(true);
                     var1x.setLocationRelativeTo(null);
                     JFileChooser jFileChooser = new JFileChooser();
                     jFileChooser.setDialogTitle("Фото в схематику — 1–4 зображення");
                     jFileChooser.setMultiSelectionEnabled(true);
                     jFileChooser.setFileFilter(new FileNameExtensionFilter("Images (*.png, *.jpg, *.jpeg)", "png", "jpg", "jpeg"));
                     int showOpenDialog2 = jFileChooser.showOpenDialog(var1x);
                     var1x.dispose();
                     if (showOpenDialog2 != 0) {
                        GuiAnsStudio.this.mc.func_152344_a(() -> {
                           GuiAnsStudio.this.aiBusy = false;
                           GuiAnsStudio.this.statusText = "Вибір скасовано";
                           if (GuiAnsStudio.this.mc.currentScreen == GuiAnsStudio.this) {
                              GuiAnsStudio.this.rebuildControls();
                           }
                        });
                        return;
                     }

                     final File[] var4 = jFileChooser.getSelectedFiles();
                     GuiAnsStudio.this.mc
                        .func_152344_a(
                           new Runnable() {
                              @Override
                              public void run() {
                                 GuiAnsStudio.CHAT_LOG
                                    .add(
                                       new GuiAnsStudio.ChatEntry(
                                          true, "Ти [Фото]: " + var4.length + " фото" + (var1.isEmpty() ? "" : " | " + var1), UiTheme.TEXT_PRIMARY
                                       )
                                    );
                                 GuiAnsStudio.this.persistChat();
                                 GuiAnsStudio.this.statusText = "AI Vision аналізує " + var4.length + " фото" + "...";
                                 if (GuiAnsStudio.this.mc.currentScreen == GuiAnsStudio.this) {
                                    GuiAnsStudio.this.rebuildControls();
                                 }
                              }
                           }
                        );
                     AiService.generateFromImagesAsync(var4, var1, new AiService.Callback() {
                        @Override
                        public void onComplete(final AiResult var1x) {
                           GuiAnsStudio.this.mc.func_152344_a(new Runnable() {
                              @Override
                              public void run() {
                                 GuiAnsStudio.this.aiBusy = false;
                                 if (var1x.document != null) {
                                    GuiAnsStudio.this.offer(var1x);
                                 } else {
                                    GuiAnsStudio.this.warnLocal(var1x.message);
                                    GuiAnsStudio.CHAT_LOG.add(new GuiAnsStudio.ChatEntry(false, "Помилка Vision: " + var1x.message, UiTheme.ACCENT_RED));
                                    GuiAnsStudio.this.statusText = "Помилка Vision: " + var1x.message;
                                 }

                                 GuiAnsStudio.this.persistChat();
                                 if (GuiAnsStudio.this.mc.currentScreen == GuiAnsStudio.this) {
                                    GuiAnsStudio.this.rebuildControls();
                                 }
                              }
                           });
                        }
                     });
                  } catch (Throwable throwable) {
                     GuiAnsStudio.this.mc.func_152344_a(new Runnable() {
                        @Override
                        public void run() {
                           GuiAnsStudio.this.aiBusy = false;
                           GuiAnsStudio.this.statusText = "Помилка вибору зображення.";
                           if (GuiAnsStudio.this.mc.currentScreen == GuiAnsStudio.this) {
                              GuiAnsStudio.this.rebuildControls();
                           }
                        }
                     });
                  }
               }
            },
            "ANS-Vision-Chooser"
         )
         .start();
   }

   private void runUrlSchematicImport() {
      final String var1 = this.promptField != null ? this.promptField.getText().trim() : "";
      if (!var1.startsWith("http://") && !var1.startsWith("https://")) {
         this.statusText = "Встав пряме посилання (https://...) на .schematic/.schem у поле чату!";
         CHAT_LOG.add(new GuiAnsStudio.ChatEntry(false, this.statusText, UiTheme.ACCENT_AMBER));
         this.persistChat();
      } else {
         this.aiBusy = true;
         CHAT_LOG.add(new GuiAnsStudio.ChatEntry(true, "Ти [URL]: імпорт схеми", UiTheme.TEXT_PRIMARY));
         this.statusText = "Завантажую схему з URL...";
         this.rebuildControls();
         new Thread(
               new Runnable() {
                  @Override
                  public void run() {
                     final StudioDocument var1x = MultiFormatIO.importFromUrl(var1);
                     GuiAnsStudio.this.mc
                        .func_152344_a(
                           new Runnable() {
                              @Override
                              public void run() {
                                 GuiAnsStudio.this.aiBusy = false;
                                 if (var1x != null) {
                                    GuiAnsStudio.this.doc.acceptGenerated(var1x);
                                    GuiAnsStudio.this.cachedStats = StudioStats.compute(GuiAnsStudio.this.doc);
                                    if (GuiAnsStudio.this.aiNameField != null) {
                                       GuiAnsStudio.this.aiNameField.setText(GuiAnsStudio.this.doc.getName());
                                    }

                                    if (GuiAnsStudio.this.promptField != null) {
                                       GuiAnsStudio.this.promptField.setText("");
                                    }

                                    GuiAnsStudio.CHAT_LOG
                                       .add(
                                          new GuiAnsStudio.ChatEntry(
                                             false,
                                             "[URL] Імпортовано "
                                                + GuiAnsStudio.this.doc.getName()
                                                + " ["
                                                + GuiAnsStudio.this.doc.getWidth()
                                                + "x"
                                                + GuiAnsStudio.this.doc.getHeight()
                                                + "x"
                                                + GuiAnsStudio.this.doc.getLength()
                                                + "]",
                                             UiTheme.ACCENT_GREEN
                                          )
                                       );
                                    GuiAnsStudio.this.statusText = "Імпортовано з URL: " + GuiAnsStudio.this.doc.getName();
                                    if (StudioConfig.autoPushToSchematica) {
                                       GuiAnsStudio.this.doc.pushToSchematica(GuiAnsStudio.this.mc.thePlayer);
                                    }
                                 } else {
                                    GuiAnsStudio.CHAT_LOG
                                       .add(new GuiAnsStudio.ChatEntry(false, "[URL] Не вдалося завантажити або розпізнати файл.", UiTheme.ACCENT_RED));
                                    GuiAnsStudio.this.statusText = "Помилка URL імпорту.";
                                 }

                                 GuiAnsStudio.this.persistChat();
                                 if (GuiAnsStudio.this.mc.currentScreen == GuiAnsStudio.this) {
                                    GuiAnsStudio.this.rebuildControls();
                                 }
                              }
                           }
                        );
                  }
               },
               "ANS-URL-Import"
            )
            .start();
      }
   }

   private void handleBloxelizerAction(final int var1) {
      if (var1 == 875 && this.genPreviewDoc != null) {
         this.statusText = MultiFormatIO.exportNbtStructure(this.genPreviewDoc, this.genPreviewDoc.getName()) ? "Експорт NBT" : "Помилка NBT";
      } else if (var1 == 876 && this.genPreviewDoc != null) {
         boolean var3 = MultiFormatIO.exportMcFunction(this.genPreviewDoc, this.genPreviewDoc.getName());
         this.statusText = var3 ? "Експортовано .mcfunction!" : "Помилка експорту .mcfunction";
      } else if (var1 == 873) {
         final String var2 = this.genTextField != null ? this.genTextField.getText().trim() : "";
         if (var2.isEmpty()) {
            this.statusText = "Введи нікнейм у поле 'Текст / Нік скіна'!";
         } else {
            this.statusText = "Завантажую скін " + var2 + "...";
            new Thread(new Runnable() {
               @Override
               public void run() {
                  try {
                     final StudioDocument var1x = SkinStatueGenerator.fromUsername(var2);
                     GuiAnsStudio.this.mc.func_152344_a(new Runnable() {
                        @Override
                        public void run() {
                           GuiAnsStudio.this.genPreviewDoc = var1x;
                           GuiAnsStudio.this.statusText = "Статуя створена: " + var1x.getName();
                        }
                     });
                  } catch (final Throwable var2x) {
                     GuiAnsStudio.this.mc.func_152344_a(new Runnable() {
                        @Override
                        public void run() {
                           GuiAnsStudio.this.statusText = "Помилка скіна: " + var2x.getMessage();
                        }
                     });
                  }
               }
            }, "ANS-Skin-Fetch").start();
         }
      } else {
         new Thread(
               new Runnable() {
                  @Override
                  public void run() {
                     try {
                        JFileChooser var1x = new JFileChooser();
                        if (var1 == 874) {
                           var1x.setDialogTitle("Обери 2-гу схему для Schematic Diff");
                           var1x.setFileFilter(new FileNameExtensionFilter("Schematics", "schematic", "schem", "nbt"));
                        } else {
                           var1x.setDialogTitle("Обери PNG/JPG зображення");
                           var1x.setFileFilter(new FileNameExtensionFilter("Images (*.png, *.jpg)", "png", "jpg", "jpeg"));
                        }

                        if (var1x.showOpenDialog(null) != 0) {
                           return;
                        }

                        File var2 = var1x.getSelectedFile();
                        if (var1 == 874) {
                           StudioDocument var3 = MultiFormatIO.importAny(var2);
                           if (var3 == null) {
                              return;
                           }

                           final SchematicDiff.DiffResult var4 = SchematicDiff.compare(GuiAnsStudio.this.doc, var3);
                           GuiAnsStudio.this.mc.func_152344_a(new Runnable() {
                              @Override
                              public void run() {
                                 GuiAnsStudio.this.genPreviewDoc = var4.document;
                                 GuiAnsStudio.this.statusText = "Diff: +" + var4.added + " (зел) / -" + var4.removed + " (черв) / ~" + var4.changed + " (жовт)";
                              }
                           });
                        } else {
                           final StudioDocument var6 = var1 == 872
                              ? SkinStatueGenerator.fromFile(var2)
                              : PixelArtConverter.convert(var2, Math.max(16, Math.min(96, GuiAnsStudio.this.genParams.width)), var1 == 871, true);
                           GuiAnsStudio.this.mc
                              .func_152344_a(
                                 new Runnable() {
                                    @Override
                                    public void run() {
                                       GuiAnsStudio.this.genPreviewDoc = var6;
                                       GuiAnsStudio.this.statusText = "Згенеровано: "
                                          + var6.getName()
                                          + " ["
                                          + var6.getWidth()
                                          + "x"
                                          + var6.getHeight()
                                          + "x"
                                          + var6.getLength()
                                          + "]";
                                    }
                                 }
                              );
                        }
                     } catch (final Throwable var5) {
                        GuiAnsStudio.this.mc.func_152344_a(new Runnable() {
                           @Override
                           public void run() {
                              GuiAnsStudio.this.statusText = "Помилка: " + var5.getMessage();
                           }
                        });
                     }
                  }
               },
               "ANS-Bloxelizer-Tool"
            )
            .start();
      }
   }

   private void ansPatchAddClear() {
      int index = this.aiSide() + 10;
      int index2 = this.width - 10;
      if (index2 - index >= 180 && this.height >= 170) {
         this.addFlat(
            2353, index2 - 88, 61, 88, 17, this.ansPatchClearUntil > System.currentTimeMillis() ? "Підтвердити" : "Очистити чат", false, UiTheme.ACCENT_RED
         );
      }
   }

   private void ansPatchDrawProgress() {
      if (this.ansPatchClearUntil != 0L && System.currentTimeMillis() >= this.ansPatchClearUntil) {
         this.ansPatchClearUntil = 0L;

         for (Object object2 : this.buttonList) {
            if (object2 instanceof GuiButton && ((GuiButton)object2).id == 2353) {
               ((GuiButton)object2).displayString = "Очистити чат";
            }
         }
      }

      if (this.aiBusy && this.height >= 170) {
         int index5 = this.aiSide() + 10;
         int index6 = this.width - 10;
         int index = index6 - index5;
         if (index >= 40) {
            int max2 = Math.max(14, index / 4);
            int index2 = index - max2;
            int index3 = (int)(System.currentTimeMillis() % 1800L);
            int index4 = index2 * (index3 <= 900 ? index3 : 1800 - index3) / 900;
            drawRect(index5, 56, index6, 60, UiTheme.BG_CARD);
            drawRect(index5 + index4, 56, index5 + index4 + max2, 60, UiTheme.ACCENT_CYAN);
         }
      }
   }

   private boolean ansPatchHandleClear(GuiButton guiButton) {
      if (guiButton.id == 215 && this.activeTab == 1 && guiButton.enabled) {
         if (!this.aiRequestPending()) {
            this.mc.displayGuiScreen(new GuiDetailProfiles(this, this.multiPassAi));
         }

         return true;
      } else if (guiButton.id != 2353 || this.activeTab != 1) {
         this.ansPatchClearUntil = 0L;
         return false;
      } else if (!guiButton.enabled || this.aiRequestPending()) {
         return true;
      } else if (CHAT_LOG.isEmpty()) {
         this.ansPatchClearUntil = 0L;
         this.statusText = "Історія чату вже порожня.";
         return true;
      } else {
         long currentTimeMillis2 = System.currentTimeMillis();
         if (currentTimeMillis2 >= this.ansPatchClearUntil) {
            this.ansPatchClearUntil = currentTimeMillis2 + 5000L;
            this.statusText = "Щоб стерти історію AI-чату, підтвердь протягом 5 секунд.";
            this.rebuildControls();
            return true;
         } else {
            this.ansPatchClearUntil = 0L;
            CHAT_LOG.clear();
            PROMPT_HISTORY.clear();
            this.promptHistoryCursor = 0;
            this.chatScroll = 0;
            this.lastPromptSent = "";
            this.persistChat();
            this.statusText = "Історію AI-чату очищено.";
            this.rebuildControls();
            return true;
         }
      }
   }

   public void ansPatchApplyDetail(boolean flag) {
      this.multiPassAi = flag;
   }

   private void ansOpenSelectionTools() {
      this.mc.displayGuiScreen(new GuiSelectionTools(this, this.doc, this.activeBlock));
   }

   public void ansApplyCatalogPreset(StudioDocument studioDocument) {
      this.newProject(studioDocument);
      this.activeTab = 0;
   }

   public boolean ansBeforeCatalog() {
      if (this.overlay != 0) {
         return false;
      } else {
         if (this.activeTab == 3) {
            this.saveSettings();
         }

         return true;
      }
   }

   // The world keeps running behind the studio, so a hit must hand control back to the player.
   private boolean inDanger() {
      return walker != null && mc.thePlayer != null && (mc.thePlayer.hurtTime > 0 || mc.thePlayer.getHealth() <= 0);
   }

   public void updateScreen() {
      super.updateScreen();
      GuiPresetCatalog.tick(this);
      if (inDanger()) { inBag = false; finishStroke(); mc.displayGuiScreen(null); }
   }

   private boolean ansShapeMouse(int index, int index2, int index3) {
      if (index3 == 0 && this.activeTab == 0 && this.overlay == 0 && !this.replacePickerOpen && !this.focusMode) {
         GuiButton hit2 = EditorSidebarTools.hit(this.buttonList, this.mc, index, index2);
         if (hit2 != null) {
            return this.ansShapeButton(hit2);
         }
      }

      return false;
   }

   private boolean ansShapeButton(GuiButton guiButton) {
      if (EditorSidebarTools.dispatch(guiButton)
         && this.activeTab == 0
         && this.overlay == 0
         && !this.replacePickerOpen
         && !this.focusMode
         && !this.building3D
         && !this.stretching3D) {
         this.statusText = EditorSidebarTools.press(this.doc, this.activeBlock, guiButton.id);
         int armed2 = EditorSidebarTools.armed(this.doc);
         if (armed2 != 0) {
            this.activeTool = ToolType.SELECT;
            this.mode3D = 1;
         }

         this.cachedStats = StudioStats.compute(this.doc);
         this.rebuildControls();
         return true;
      } else {
         return false;
      }
   }

   private void ansShapeAfterSelection(int index) {
      if (index == 0) {
         String afterSelection2 = EditorSidebarTools.afterSelection(this.doc, this.activeBlock);
         if (afterSelection2 != null) {
            this.statusText = afterSelection2;
            this.cachedStats = StudioStats.compute(this.doc);
            this.rebuildControls();
         }
      }
   }

   private String ansShapeFooter(String text2) {
      if (this.activeTab == 0 && this.overlay == 0 && !this.replacePickerOpen && !this.focusMode) {
         String footer2 = EditorSidebarTools.footer(this.doc, this.statusText);
         if (footer2 != null) {
            return footer2;
         }
      }

      return text2;
   }

   private static class ChatEntry {
      final boolean isUser;
      final String text;
      final int color;

      ChatEntry(boolean flag, String text2, int index) {
         this.isUser = flag;
         this.text = text2;
         this.color = index;
      }
   }
}

