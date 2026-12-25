package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.ai.AiProvider;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public final class GuiAiProviders extends GuiScreen {
   private final GuiScreen parent;
   private AiProvider chosen = StudioConfig.aiProvider;
   private final AiProvider[] order = new AiProvider[]{
      AiProvider.HYBRID_AUTO,
      AiProvider.OFFLINE_ONLY,
      AiProvider.OLLAMA,
      AiProvider.LM,
      AiProvider.CPP,
      AiProvider.OR_FREE,
      AiProvider.GEMINI,
      AiProvider.GROQ,
      AiProvider.CLOUDFLARE,
      AiProvider.SAMBA,
      AiProvider.CEREBRAS,
      AiProvider.OPENROUTER,
      AiProvider.OPENAI,
      AiProvider.CLAUDE,
      AiProvider.DEEPSEEK,
      AiProvider.MISTRAL,
      AiProvider.CUSTOM
   };
   private int left;
   private int top;
   private int panelW;
   private int panelH;
   private int page;
   private int perPage;
   private GuiTextField model;
   private GuiTextField key;
   private GuiTextField extra;
   private boolean revealed = false;

   public GuiAiProviders(GuiScreen guiScreen) {
      this.parent = guiScreen;
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.left = Math.max(4, (this.width - 520) / 2);
      this.top = Math.max(3, (this.height - 280) / 2);
      this.panelW = this.width - 2 * this.left;
      this.panelH = this.height - 2 * this.top;
      this.perPage = Math.max(1, Math.min(15, (this.panelH - 68) / 20));
      this.page = Math.min(this.page, (this.order.length - 1) / this.perPage);
      this.rebuild();
   }

   private void button(int index, int index2, int index3, int index4, int index5, String text, boolean flag) {
      UiTheme.FlatButton flatButton = new UiTheme.FlatButton(index, index2, index3, index4, index5, text, UiTheme.ACCENT_CYAN);
      flatButton.active = flag;
      if (index == 1) flatButton.kind = 3;
      this.buttonList.add(flatButton);
   }

   private GuiTextField field(int index, int index2, int index3, String text) {
      GuiTextField guiTextField = new GuiTextField(this.fontRendererObj, index, index2, index3, 16);
      guiTextField.setMaxStringLength(4096);
      guiTextField.setText(text);
      return guiTextField;
   }

   private boolean hasModel() {
      return this.chosen != AiProvider.HYBRID_AUTO && this.chosen != AiProvider.OFFLINE_ONLY;
   }

   private boolean hasKey() {
      return this.chosen.mayBill() || this.chosen == AiProvider.OR_FREE || this.chosen == AiProvider.CUSTOM;
   }

   private boolean hasExtra() {
      return this.chosen == AiProvider.CUSTOM || this.chosen == AiProvider.OLLAMA || this.chosen == AiProvider.CLOUDFLARE;
   }

   private String modelValue() {
      switch (this.chosen) {
         case OLLAMA:
            return StudioConfig.ollamaModel;
         case LM:
            return StudioConfig.lmModel;
         case CPP:
            return StudioConfig.cppModel;
         case GEMINI:
            return StudioConfig.geminiModel;
         case GROQ:
            return StudioConfig.groqModel;
         case OPENROUTER:
            return StudioConfig.openRouterModel;
         case OR_FREE:
            return StudioConfig.freeRouterModel;
         case CLOUDFLARE:
            return StudioConfig.cloudModel;
         case CUSTOM:
            return StudioConfig.customModel;
         case OPENAI:
            return StudioConfig.openAiModel;
         case SAMBA:
            return StudioConfig.sambaModel;
         case CEREBRAS:
            return StudioConfig.cerebrasModel;
         case CLAUDE:
            return StudioConfig.claudeModel;
         case DEEPSEEK:
            return StudioConfig.deepSeekModel;
         case MISTRAL:
            return StudioConfig.mistralModel;
         default:
            return "";
      }
   }

   private String keyValue() {
      switch (this.chosen) {
         case GEMINI:
            return StudioConfig.geminiApiKey;
         case GROQ:
            return StudioConfig.groqApiKey;
         case OPENROUTER:
         case OR_FREE:
            return StudioConfig.openRouterApiKey;
         case CLOUDFLARE:
            return StudioConfig.cloudKey;
         case CUSTOM:
            return StudioConfig.customKey;
         case OPENAI:
            return StudioConfig.openAiKey;
         case SAMBA:
            return StudioConfig.sambaKey;
         case CEREBRAS:
            return StudioConfig.cerebrasKey;
         case CLAUDE:
            return StudioConfig.claudeKey;
         case DEEPSEEK:
            return StudioConfig.deepSeekKey;
         case MISTRAL:
            return StudioConfig.mistralKey;
         default:
            return "";
      }
   }

   private String extraValue() {
      switch (this.chosen) {
         case OLLAMA:
            return StudioConfig.ollamaUrl;
         case CLOUDFLARE:
            return StudioConfig.cloudAccount;
         case CUSTOM:
            return StudioConfig.customUrl;
         default:
            return "";
      }
   }

   private void save() {
      String text = this.model == null ? this.modelValue() : this.model.getText().trim();
      String text2 = this.key == null ? this.keyValue() : this.key.getText().trim();
      String text3 = this.extra == null ? this.extraValue() : this.extra.getText().trim();
      switch (this.chosen) {
         case OLLAMA:
            StudioConfig.ollamaModel = text;
            StudioConfig.ollamaUrl = text3;
            break;
         case LM:
            StudioConfig.lmModel = text;
            break;
         case CPP:
            StudioConfig.cppModel = text;
            break;
         case GEMINI:
            StudioConfig.geminiModel = text;
            StudioConfig.geminiApiKey = text2;
            break;
         case GROQ:
            StudioConfig.groqModel = text;
            StudioConfig.groqApiKey = text2;
            break;
         case OPENROUTER:
            StudioConfig.openRouterModel = text;
            StudioConfig.openRouterApiKey = text2;
            break;
         case OR_FREE:
            StudioConfig.freeRouterModel = text;
            StudioConfig.openRouterApiKey = text2;
            break;
         case CLOUDFLARE:
            StudioConfig.cloudModel = text;
            StudioConfig.cloudKey = text2;
            StudioConfig.cloudAccount = text3;
            break;
         case CUSTOM:
            StudioConfig.customModel = text;
            StudioConfig.customKey = text2;
            StudioConfig.customUrl = text3;
            break;
         case OPENAI:
            StudioConfig.openAiModel = text;
            StudioConfig.openAiKey = text2;
            break;
         case SAMBA:
            StudioConfig.sambaModel = text;
            StudioConfig.sambaKey = text2;
            break;
         case CEREBRAS:
            StudioConfig.cerebrasModel = text;
            StudioConfig.cerebrasKey = text2;
            break;
         case CLAUDE:
            StudioConfig.claudeModel = text;
            StudioConfig.claudeKey = text2;
            break;
         case DEEPSEEK:
            StudioConfig.deepSeekModel = text;
            StudioConfig.deepSeekKey = text2;
            break;
         case MISTRAL:
            StudioConfig.mistralModel = text;
            StudioConfig.mistralKey = text2;
      }

      StudioConfig.aiProvider = this.chosen;
      StudioConfig.sync(true);
   }

   private int sx() {
      return this.left + this.panelW / 3 + 12;
   }

   private int sw() {
      return Math.max(10, this.left + this.panelW - this.sx() - 9);
   }

   private String prefix(AiProvider aiProvider2) {
      switch (aiProvider2) {
         case GEMINI:
         case GROQ:
         case CLOUDFLARE:
         case SAMBA:
         case CEREBRAS:
            return "~ ";
         case OPENROUTER:
         case OPENAI:
         default:
            return aiProvider2.mayBill() ? "$ " : "";
         case OR_FREE:
            return "FREE ";
         case CUSTOM:
            return "* ";
      }
   }

   private void rebuild() {
      this.buttonList.clear();
      int index = this.panelW / 3 - 12;

      for (int index2 = this.page * this.perPage; index2 < Math.min(this.order.length, (this.page + 1) * this.perPage); index2++) {
         this.button(
            100 + index2,
            this.left + 7,
            this.top + 29 + (index2 - this.page * this.perPage) * 20,
            index,
            18,
            this.prefix(this.order[index2]) + this.order[index2].label,
            this.chosen == this.order[index2]
         );
      }

      this.button(2, this.left + 7, this.top + this.panelH - 34, index / 2 - 1, 16, "<", false);
      this.button(3, this.left + 7 + index / 2, this.top + this.panelH - 34, index / 2, 16, ">", false);
      this.button(1, this.left + this.panelW - 80, this.top + this.panelH - 19, 74, 16, "Готово", true);
      this.button(6, this.sx(), this.top + this.panelH - 19, Math.max(10, this.sw() - 79), 16, "Економія AI", false);
      this.model = this.hasModel() ? this.field(this.sx(), this.top + 65, this.sw(), this.modelValue()) : null;
      this.key = this.hasKey() ? this.field(this.sx(), this.top + 97, this.sw(), this.keyValue()) : null;
      this.extra = this.hasExtra() ? this.field(this.sx(), this.top + 129, this.sw(), this.extraValue()) : null;
      if (this.hasKey()) {
         this.button(
            4,
            this.sx(),
            this.top + 97,
            this.sw(),
            16,
            this.revealed ? "Приховати ключ" : (this.keyValue().isEmpty() ? "Ввести API-ключ" : "Змінити / показати ключ"),
            false
         );
      }

      if (this.revealed && this.hasKey()) {
         this.buttonList.remove(this.buttonList.size() - 1);
         this.button(4, this.left + this.panelW - 58, this.top + 81, 49, 15, "Сховати", false);
      }

      if (this.chosen.mayBill() || this.chosen == AiProvider.CUSTOM) {
         this.button(
            5,
            this.sx(),
            this.top + this.panelH - 38,
            this.sw(),
            17,
            StudioConfig.allowBillable ? "Оплата / квота: дозволено" : "Оплата / квота: вимкнено",
            StudioConfig.allowBillable
         );
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      this.save();
      if (guiButton.id == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (guiButton.id == 6) {
         this.mc.displayGuiScreen(new GuiAiQuota(this));
      } else {
         if (guiButton.id == 2) {
            this.page = Math.max(0, this.page - 1);
         } else if (guiButton.id == 3) {
            this.page = Math.min((this.order.length - 1) / this.perPage, this.page + 1);
         } else if (guiButton.id == 4) {
            this.revealed = !this.revealed;
         } else if (guiButton.id == 5) {
            StudioConfig.allowBillable = !StudioConfig.allowBillable;
            StudioConfig.sync(true);
         } else if (guiButton.id >= 100 && guiButton.id < 100 + this.order.length) {
            this.chosen = this.order[guiButton.id - 100];
            this.revealed = false;
            StudioConfig.aiProvider = this.chosen;
            StudioConfig.sync(true);
         }

         this.rebuild();
      }
   }

   public void drawScreen(int index, int index2, float scale) {
      UiTheme.drawPanel(this.left, this.top, this.panelW, this.panelH, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      this.drawString(this.fontRendererObj, "ANS AI Studio · AI-провайдери", this.left + 8, this.top + 9, UiTheme.TEXT_PRIMARY);
      this.drawString(this.fontRendererObj, this.chosen.label, this.sx(), this.top + 30, UiTheme.ACCENT_CYAN);
      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(this.chosen.category, this.sw()), this.sx(), this.top + 42, UiTheme.TEXT_MUTED);
      if (this.model != null) {
         this.drawString(this.fontRendererObj, "Модель (API ID)", this.sx(), this.top + 54, UiTheme.TEXT_DIM);
         DarkPurpleStyle.field(this.model);
      }

      if (this.key != null) {
         this.drawString(this.fontRendererObj, "API-ключ (тільки клієнт)", this.sx(), this.top + 86, UiTheme.TEXT_DIM);
         if (this.revealed) {
            DarkPurpleStyle.field(this.key);
         }
      }

      if (this.extra != null) {
         this.drawString(this.fontRendererObj, this.chosen == AiProvider.CLOUDFLARE ? "Account ID" : "URL", this.sx(), this.top + 118, UiTheme.TEXT_DIM);
         DarkPurpleStyle.field(this.extra);
      }

      if (this.chosen == AiProvider.HYBRID_AUTO) {
         this.fontRendererObj
            .drawSplitString(
               "Ollama → OpenRouter Free (з ключем) → офлайн пресети. Без автоматичної оплати.", this.sx(), this.top + 58, this.sw(), UiTheme.TEXT_MUTED
            );
      }

      if (this.chosen == AiProvider.OR_FREE) {
         this.fontRendererObj.drawSplitString("Лише openrouter/free або ID :free; можливі квоти.", this.sx(), this.top + 119, this.sw(), UiTheme.TEXT_MUTED);
      }

      if (this.chosen == AiProvider.OFFLINE_ONLY) {
         this.fontRendererObj.drawSplitString("Готові процедурні моделі без запитів до AI.", this.sx(), this.top + 59, this.sw(), UiTheme.TEXT_MUTED);
      }

      super.drawScreen(index, index2, scale);
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         this.save();
         this.mc.displayGuiScreen(this.parent);
      } else {
         if (this.model != null) {
            this.model.textboxKeyTyped(ch, index);
         }

         if (this.key != null && this.revealed) {
            this.key.textboxKeyTyped(ch, index);
         }

         if (this.extra != null) {
            this.extra.textboxKeyTyped(ch, index);
         }
      }
   }

   protected void mouseClicked(int index, int index2, int index3) {
      super.mouseClicked(index, index2, index3);
      if (this.model != null) {
         this.model.mouseClicked(index, index2, index3);
      }

      if (this.key != null && this.revealed) {
         this.key.mouseClicked(index, index2, index3);
      }

      if (this.extra != null) {
         this.extra.mouseClicked(index, index2, index3);
      }
   }

   public void updateScreen() {
      if (this.model != null) {
         this.model.updateCursorCounter();
      }

      if (this.key != null) {
         this.key.updateCursorCounter();
      }

      if (this.extra != null) {
         this.extra.updateCursorCounter();
      }
   }

   public void onGuiClosed() {
      this.save();
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
