package com.ans.autobuilder.client.gui;

import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.aistudio.gui.UiTheme;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class DarkPurpleStyle {
   public static int PANEL_BG;
   public static int CARD_BG;
   public static int CARD_HOVER;
   public static int BORDER_PURPLE;
   public static int BORDER_MUTED;
   public static int ACCENT_GLOW;
   public static final String[] names = new String[]{
      "Сутінки", "Лагуна", "Льодовик", "Хвоя", "Бурштин", "Космос", "Титан", "Неон", "Гранат", "Аметист", "Як на сервері", "Власна"
   };
   private static final int[][] palettes = new int[][]{
      {0x22242e,0x30333e,0x494c60,0xa499bd},
      {0x051d22,0x0b343b,0x116269,0x39ead4},
      {0x0b152b,0x162c49,0x265588,0x86d7ff},
      {0x081d18,0x14352b,0x23614b,0x71efa1},
      {0x211306,0x38220e,0x714115,0xffbc55},
      {0x090c26,0x171b48,0x383d88,0x969aff},
      {0x101215,0x22272d,0x454f5a,0xd4e4ed},
      {0x180925,0x341041,0x741678,0xff73de},
      {0x210a17,0x42132b,0x79203c,0xff7492},{0x181524,0x292733,0x503581,0xb49aff},
      {0x22242e,0x30333e,0x494c60,0xa499bd}
   };
   public static int theme;
   public static int opacity = 105;
   public static int scalePercent = 84;
   public static int customAccent = 0xa499bd;
   public static int customPanel = 0x22242e;
   public static boolean telemetry = false;
   public static String profile = "Збалансований";
   private static File file;
   private static long frameStart;
   private static int frames;
   private static int fps;
   public static final int GOLD_ACCENT = -1726149;
   public static final int TEXT_PRIMARY = -1906448;
   public static final int TEXT_MUTED = -7035976;

   public static String frameMetrics() {
      if (!telemetry) {
         return "";
      } else {
         long nanoTime2 = System.nanoTime();
         if (frameStart == 0L) {
            frameStart = nanoTime2;
         }

         frames++;
         if (nanoTime2 - frameStart >= 1000000000L) {
            fps = (int)(frames * 1.0E9 / (nanoTime2 - frameStart));
            frames = 0;
            frameStart = nanoTime2;
         }

         Runtime runtime = Runtime.getRuntime();
         return fps + " FPS · " + (runtime.totalMemory() - runtime.freeMemory() >> 20) + " MiB";
      }
   }

   public static void load(File file2) {
      file = new File(file2, "ans-builder-theme.txt");

      try {
         List list = Files.readAllLines(file.toPath());
         if (list.size() >= 7) {
            opacity = Math.max(45, Math.min(230, Integer.parseInt((String)list.get(1))));
            scalePercent = Math.max(65, Math.min(100, Integer.parseInt((String)list.get(2))));
            customAccent = Integer.parseInt((String)list.get(3)) & 16777215;
            customPanel = Integer.parseInt((String)list.get(4)) & 16777215;
            telemetry = Boolean.parseBoolean((String)list.get(5));
            profile = (String)list.get(6);
            if (list.size() > 7) {
               Viewport3DRenderer.fast = Boolean.parseBoolean((String)list.get(7));
            }
         }

         for(int i=0;i<levels.length && i+8<list.size();i++) levels[i]=Math.max(50,Math.min(140,Integer.parseInt((String)list.get(i+8))));
         int old=Integer.parseInt((String)list.get(0)); apply(list.size()>16?old:(old==9?11:old==0?10:old));
      } catch (Exception exception) {
         apply(10);
      }
   }

   public static void cycle() {
      select(theme + 1);
   }

   public static void select(int value) {
      apply(value);
      save();
   }

   public static void save() {
      if (file != null) {
         try {
            File file2 = new File(file.getParentFile(), file.getName() + ".tmp");
            Files.write(
               file2.toPath(),
               Arrays.asList(
                  "" + theme, "" + opacity, "" + scalePercent, "" + customAccent, "" + customPanel, "" + telemetry, profile, "" + Viewport3DRenderer.fast, ""+levels[0], ""+levels[1], ""+levels[2], ""+levels[3], ""+levels[4], ""+levels[5], ""+levels[6], ""+levels[7],"ui18"
               )
            );

            try {
               Files.move(file2.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
               Files.move(file2.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
         } catch (Exception exception) {
            FMLLog.warning("ANS theme save failed", new Object[0]);
         }
      }
   }

   private static int blend(int value, int value2, float amount) {
      int value3 = 0;

      for (byte index = 0; index <= 16; index += 8) {
         value3 |= (int)((value >> index & 0xFF) * (1.0F - amount) + (value2 >> index & 0xFF) * amount) << index;
      }

      return value3;
   }

   public static final int[] levels={100,100,100,100,100,100,100,100};
   public static int tone(int rgb,int level){
      int result=rgb&0xff000000;
      for(int i=0;i<=16;i+=8) result |= Math.min(255,((rgb>>i)&255)*levels[level]/100)<<i;
      return result;
   }
   public static void refresh(){ apply(theme); }
   private static int resolved;
   public static boolean amethyst(){
      if(theme==10 && resolved!=com.ans.autobuilder.network.PacketSyncBoundKey.serverTheme)apply(10);
      return resolved==9;
   }
   private static void apply(int value) {
      theme = Math.floorMod(value, names.length);
      resolved=theme==10?com.ans.autobuilder.network.PacketSyncBoundKey.serverTheme:theme; int[] intArray = palettes[resolved==11?0:resolved].clone();
      if (theme == names.length - 1) {
         intArray[0] = customPanel;
         intArray[1] = blend(customPanel, customAccent, 0.18F);
         intArray[2] = blend(customPanel, customAccent, 0.45F);
         intArray[3] = customAccent;
      }

      if(resolved<9){
         int[] neutral={0x242932,0x313842,0x495360,0xa5adb5};
         for(int i=0;i<4;i++)intArray[i]=blend(intArray[i],neutral[i],i==3?0.52f:0.64f);
      }
      for(int i=0;i<4;i++)intArray[i]=tone(intArray[i],i);
      PANEL_BG = -318767104 | intArray[0];
      CARD_BG = -671088640 | intArray[1];
      CARD_HOVER = -318767104 | intArray[2];
      BORDER_PURPLE = -1442840576 | intArray[3];
      BORDER_MUTED = -2063597568 | intArray[2];
      ACCENT_GLOW = 0xFF000000 | intArray[3];
      UiTheme.palette(intArray[0], intArray[1], intArray[2], intArray[3]);
   }

   static int translucent(int value, int value2) {
      return value & 16777215 | value2 << 24;
   }

   public static void drawOrnatePanel(int value, int value2, int value3, int value4) {
      drawOrnatePanel(value, value2, value3, value4, PANEL_BG, BORDER_PURPLE);
   }

   public static void drawTranslucentOrnatePanel(int value, int value2, int value3, int value4) {
      drawOrnatePanel(value, value2, value3, value4, translucent(PANEL_BG, opacity), BORDER_PURPLE);
   }

   public static void drawOrnatePanel(int value, int value2, int value3, int value4, int value5, int value6) {
      Gui.drawRect(value, value2, value + value3, value2 + value4, value5);
      if(amethyst()) frame(value,value2,value3,value4); else Gui.drawRect(value, value2, value + value3, value2 + 1, value6);
   }

   static void box(int x,int y,int w,int h,int c){Gui.drawRect(x,y,x+w,y+h,c);}
   public static void frame(int x,int y,int w,int h){
      if(w<24||h<20)return;
      for(int i=0;i<3;i++){
         int a=i==0?0xff090811:i==1?0xff433567:ACCENT_GLOW;
         int b=i==2?0xff7134cf:a;
         box(x+i,y+i,w-2*i,1,a); box(x+i,y+h-i-1,w-2*i,1,b);
         box(x+i,y+i,1,h-2*i,a); box(x+w-i-1,y+i,1,h-2*i,b);
      }
      if(w>=90&&h>=55)for(int u:new int[]{x+1,x+w-2})for(int v:new int[]{y+1,y+h-2}){
         box(u-5,v-5,11,11,0xff090811);box(u-4,v-4,9,9,0xff392c59);
         box(u-3,v-3,7,7,0xff211934);box(u-2,v-2,5,5,ACCENT_GLOW);
         box(u-1,v-1,3,3,0xff8651ef);box(u,v,1,1,0xfff9ebff);
         int sign=u==x+1?1:-1;
         for(int j=8;j<13;j+=4)box(u+sign*j,v-1,1,3,ACCENT_GLOW);
      }
   }
   public static void keycap(int x,int y,int w,int h,int col,boolean on){
      if(w<8||h<7)return;
      int face=on?tone(0xff783de1,2):col;
      box(x+2,y+2,w-4,h-2,on?0xff3f2177:0xff100e16);
      box(x,y+2,w,h-5,face);box(x+1,y+1,w-2,h-3,face);
      box(x+2,y,w-4,1,on?ACCENT_GLOW:0xff50495e);
      box(x+1,y+1,w-2,h/2-1,on?0x26ffffff:0x0dffffff);
   }
   static {
      apply(10);
   }

   public static class StyledButton extends GuiButton {
      private final boolean primary;

      public StyledButton(int value, int value2, int value3, int value4, int value5, String text, boolean flag) {
         super(value, value2, value3, value4, value5, text);
         this.primary = flag;
      }

      public void drawButton(Minecraft minecraft2, int value, int value2) {
         if (this.visible) {
            FontRenderer fontRenderer2 = minecraft2.fontRenderer;
            this.field_146123_n = value >= this.xPosition
               && value2 >= this.yPosition
               && value < this.xPosition + this.width
               && value2 < this.yPosition + this.height;
            int value3;
            if (!this.enabled) {
               value3 = DarkPurpleStyle.translucent(DarkPurpleStyle.PANEL_BG, 145);
               int value4 = -14208960;
            } else if (this.primary) {
               value3 = this.field_146123_n ? DarkPurpleStyle.translucent(DarkPurpleStyle.ACCENT_GLOW, 165) : DarkPurpleStyle.CARD_HOVER;
               int value5 = DarkPurpleStyle.ACCENT_GLOW;
            } else {
               value3 = this.field_146123_n ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG;
               int value6 = this.field_146123_n ? DarkPurpleStyle.BORDER_PURPLE : DarkPurpleStyle.BORDER_MUTED;
            }

            boolean flag = minecraft2.currentScreen instanceof GuiStyledControl;
            if (flag && !this.field_146123_n) {
               value3 = DarkPurpleStyle.translucent(value3, this.primary ? Math.min(240, DarkPurpleStyle.opacity + 40) : Math.max(35, DarkPurpleStyle.opacity - 17));
            }

            if(amethyst())keycap(xPosition,yPosition,width,height,value3,primary&&enabled); else Gui.drawRect(
               this.xPosition, this.yPosition, this.xPosition + this.width, this.yPosition + this.height, value3
            );
            if (this.field_146123_n && this.enabled) {
               Gui.drawRect(
                  this.xPosition,
                  this.yPosition + this.height - 2,
                  this.xPosition + this.width,
                  this.yPosition + this.height,
                  DarkPurpleStyle.ACCENT_GLOW
               );
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            int value7 = !this.enabled ? -9075046 : -1906448;
            String text = this.displayString == null ? "" : this.displayString;
            if (fontRenderer2.getStringWidth(text) > this.width - 4) {
               text = fontRenderer2.trimStringToWidth(text, Math.max(1, this.width - 8)) + "…";
            }

            int value8 = this.xPosition + (this.width - fontRenderer2.getStringWidth(text)) / 2;
            if (flag) {
               fontRenderer2.drawStringWithShadow(text, value8, this.yPosition + (this.height - 8) / 2, value7);
            } else {
               fontRenderer2.drawString(text, value8, this.yPosition + (this.height - 8) / 2, value7);
            }

            StudioButtonHighlight.draw(this, this.width, this.height);
         }
      }
   }
}

