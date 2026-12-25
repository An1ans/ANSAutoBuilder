package com.ans.aistudio.gui;

import com.ans.aistudio.ai.AiSession;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

/** "I like this one": keeps the request, or its look, under a name of the player's choice. */
final class GuiKeep extends GuiScreen {
   private final GuiScreen parent;
   private final AiSession.Variant variant;
   private GuiTextField name;
   private String status = "";
   private int x, y, w;

   GuiKeep(GuiScreen parent, AiSession.Variant variant) {
      this.parent = parent;
      this.variant = variant;
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      w = Math.min(340, width - 12);
      x = (width - w) / 2;
      y = (height - 130) / 2;
      String text = name == null ? PromptProfileLibrary.clean(variant.doc.getName(), 40) : name.getText();
      name = new GuiTextField(fontRendererObj, x + 10, y + 36, w - 20, 17);
      name.setMaxStringLength(40);
      name.setText(text);
      name.setFocused(true);
      buttonList.clear();
      int half = (w - 24) / 2;
      UiTheme.FlatButton prompt = new UiTheme.FlatButton(1, x + 10, y + 84, half, 18, "Зберегти промт", UiTheme.ACCENT_CYAN);
      prompt.kind = 3;
      buttonList.add(prompt);
      buttonList.add(new UiTheme.FlatButton(2, x + 14 + half, y + 84, half, 18, "Зберегти стиль", UiTheme.ACCENT_CYAN));
      buttonList.add(new UiTheme.FlatButton(0, x + 10, y + 106, w - 20, 16, "Назад", UiTheme.ACCENT_CYAN));
   }

   @Override
   protected void actionPerformed(GuiButton button) {
      if (button.id != 0) {
         String problem = button.id == 1 ? PromptBook.keep(name.getText(), variant.prompt) : GuiDetailProfiles.keep(name.getText(), variant.doc);
         if (problem != null) {
            status = problem;
            return;
         }
         AiSession.add((button.id == 1 ? "Промт" : "Стиль") + " «" + name.getText().trim() + "» збережено. Він у списку «" + (button.id == 1 ? "Промти" : "Стиль") + "».", AiSession.GOOD);
      }
      mc.displayGuiScreen(parent);
   }

   @Override
   protected void keyTyped(char c, int key) {
      if (key == 1) mc.displayGuiScreen(parent);
      else name.textboxKeyTyped(c, key);
   }

   @Override
   protected void mouseClicked(int mx, int my, int button) {
      super.mouseClicked(mx, my, button);
      name.mouseClicked(mx, my, button);
   }

   @Override
   public void updateScreen() {
      name.updateCursorCounter();
   }

   @Override
   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   @Override
   public void drawScreen(int mx, int my, float partial) {
      DarkPurpleStyle.backdrop(width, height);
      UiTheme.drawPanel(x, y, w, 130, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      fontRendererObj.drawString("Зберегти те, що сподобалось", x + 10, y + 10, UiTheme.TEXT_PRIMARY);
      fontRendererObj.drawString("Назва", x + 10, y + 25, UiTheme.TEXT_DIM);
      DarkPurpleStyle.field(name);
      String text = status.isEmpty() ? "Промт повторить запит. Стиль додасть ці матеріали й вигляд до будь-якого запиту." : status;
      fontRendererObj.drawSplitString(text, x + 10, y + 59, w - 20, status.isEmpty() ? UiTheme.TEXT_MUTED : UiTheme.ACCENT_RED);
      super.drawScreen(mx, my, partial);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
