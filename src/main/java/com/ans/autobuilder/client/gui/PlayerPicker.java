package com.ans.autobuilder.client.gui;
import net.minecraft.client.gui.*;
import java.util.*;

final class PlayerPicker extends GuiScreen {
   private final GuiScreen parent;
   private final GuiTextField target;
   private final Set<String> selected = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
   private final List<String> online = new ArrayList<>();
   private int start;
   private int rows;
   private String title = "Учасники онлайн";
   PlayerPicker(GuiScreen parent, GuiTextField target) {
      this.parent=parent; this.target=target;
      for (String token : target.getText().split("[,;\\s]+")) if (!token.isEmpty()) selected.add(token);
   }
   public void initGui() {
      buttonList.clear();
      online.clear();
      for (Object row : mc.getNetHandler().playerInfoList) {
         String name=((GuiPlayerInfo)row).name;
         if(name.matches("[A-Za-z0-9_]{1,16}") && !online.contains(name)) online.add(name);
      }
      Collections.sort(online,String.CASE_INSENSITIVE_ORDER);
      rows=Math.max(1,Math.min(10,(height-75)/21));
      start=Math.max(0,Math.min(start,Math.max(0,online.size()-1)));
      int x=width/2-112, y=height/2-rows*21/2;
      for(int i=0;i<rows && start+i<online.size();i++) {
         String name=online.get(start+i);
         boolean chosen=selected.contains(name);
         buttonList.add(new DarkPurpleStyle.StyledButton(100+i,x,y+i*21,224,19,(chosen?"§a+ ":"  ")+name,chosen));
      }
      y+=rows*21+4;
      buttonList.add(new DarkPurpleStyle.StyledButton(1,x,y,30,18,"<",false));
      buttonList.add(new DarkPurpleStyle.StyledButton(2,x+194,y,30,18,">",false));
      buttonList.add(new DarkPurpleStyle.StyledButton(3,x+34,y,156,18,"Готово",true));
   }
   protected void actionPerformed(GuiButton button) {
      int id=button.id;
      if(id==3) {
         String result=String.join(",",selected);
         if(result.length()>700) {title="Забагато учасників";return;}
         target.setText(result);
         mc.displayGuiScreen(parent);
         return;
      }
      if(id==1)start=Math.max(0,start-rows);
      if(id==2 && start+rows<online.size())start+=rows;
      if(id>=100) {
         String name=online.get(start+id-100);
         if(!selected.remove(name))selected.add(name);
      }
      initGui();
   }
   protected void keyTyped(char c,int key) {
      if(key==1)mc.displayGuiScreen(parent);
   }
   public void drawScreen(int x,int y,float pt) {
      int top=height/2-rows*21/2;
      DarkPurpleStyle.drawOrnatePanel(width/2-120,top-24,240,rows*21+54);
      drawCenteredString(fontRendererObj,title+"  "+(start/rows+1)+"/"+Math.max(1,(online.size()+rows-1)/rows),width/2,top-16,-1);
      super.drawScreen(x,y,pt);
   }
   public boolean doesGuiPauseGame(){return false;}
}
