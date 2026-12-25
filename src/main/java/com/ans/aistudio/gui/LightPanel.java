package com.ans.aistudio.gui;
import net.minecraft.client.gui.*;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;

final class LightPanel extends GuiScreen {
   private final GuiScreen parent;
   private final int[] initial=DarkPurpleStyle.levels.clone();
   private final String[] labels={"Панелі","Картки","Наведення","Акценти","Тло","Шапка","Поля вводу","Текст"};
   LightPanel(GuiScreen parent){this.parent=parent;}
   public void initGui(){
      buttonList.clear();
      int x=width/2-144,y=height/2-86;
      for(int i=0;i<8;i++){
         buttonList.add(new UiTheme.FlatButton(2*i,x+181,y+i*20,26,18,"−",UiTheme.ACCENT_CYAN));
         buttonList.add(new UiTheme.FlatButton(2*i+1,x+262,y+i*20,26,18,"+",UiTheme.ACCENT_CYAN));
      }
      String[] footer={"Скинути","Скасувати","Зберегти"};
      for(int i=0;i<3;i++)buttonList.add(new UiTheme.FlatButton(16+i,x+97*i,y+165,94,18,footer[i],UiTheme.ACCENT_CYAN));
   }
   protected void actionPerformed(GuiButton b){
      int id=b.id;
      int[] v=DarkPurpleStyle.levels;
      if(id<16)v[id/2]=Math.min(140,Math.max(50,v[id/2]+(id%2==0?-5:5)));
      if(id==16)java.util.Arrays.fill(v,100);
      if(id==17)System.arraycopy(initial,0,v,0,8);
      DarkPurpleStyle.refresh();
      if(id==18)DarkPurpleStyle.save();
      if(id>=17)mc.displayGuiScreen(parent);
   }
   protected void keyTyped(char c,int key){if(key==1)actionPerformed(new GuiButton(17,0,0,""));}
   public void drawScreen(int mx,int my,float pt){
      int x=width/2-144,y=height/2-86;
      DarkPurpleStyle.backdrop(this.width, this.height);
      UiTheme.drawPanel(x-6,y-20,300,210,UiTheme.BG_PANEL,UiTheme.BORDER_SUBTLE);
      drawCenteredString(fontRendererObj,"Яскравість інтерфейсу",x+144,y-15,UiTheme.TEXT_PRIMARY);
      int[] swatches={UiTheme.BG_PANEL,UiTheme.BG_CARD,UiTheme.BORDER_PIP,UiTheme.ACCENT_CYAN,UiTheme.BG_BACKDROP,UiTheme.BG_HEADER,UiTheme.BG_INPUT,UiTheme.TEXT_PRIMARY};
      for(int i=0;i<8;i++){
         int row=y+i*20;
         drawRect(x,row,x+20,row+17,swatches[i]);
         fontRendererObj.drawString(labels[i],x+26,row+5,UiTheme.TEXT_PRIMARY);
         drawCenteredString(fontRendererObj,DarkPurpleStyle.levels[i]+"%",x+234,row+5,UiTheme.TEXT_PRIMARY);
      }
      super.drawScreen(mx,my,pt);
   }
}
