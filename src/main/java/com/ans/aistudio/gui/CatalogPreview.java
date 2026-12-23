package com.ans.aistudio.gui;

import com.ans.aistudio.ai.OfflinePresetLibrary;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.Viewport3DRenderer;
import java.io.IOException;
import org.apache.logging.log4j.LogManager;

final class CatalogPreview {
   private final Viewport3DRenderer view;
   private StudioDocument doc;
   private int lastW = -1;
   private int lastH = -1;
   private boolean unreadable;

   CatalogPreview() {
      this(new Viewport3DRenderer());
   }

   CatalogPreview(Viewport3DRenderer var1) {
      this.view = var1;
      this.view.yaw = 38.0F;
      this.view.pitch = 26.0F;
      this.view.showAxes = false;
      this.view.showHandles = false;
      this.view.grid = false;
      this.view.cinematic = true;
      this.view.useRealTextures = true;
   }

   StudioDocument document() {
      return this.doc;
   }

   boolean failed() {
      return this.unreadable;
   }

   void clear() {
      this.doc = null;
      this.unreadable = false;
      this.lastW = -1;
      this.lastH = -1;
   }

   void show(StudioDocument var1) {
      this.clear();
      this.doc = var1;
      this.unreadable = var1 == null;
   }

   void load(OfflinePresetLibrary.PresetInfo var1) {
      if (var1 == null) {
         this.clear();
      } else {
         try {
            this.show(AuthorPresets.has(var1) ? AuthorPresets.load(var1) : LocalPresets.build(var1));
         } catch (RuntimeException | IOException var3) {
            this.show(null);
            LogManager.getLogger("ANS").warn("Cannot preview catalog preset " + var1.id, var3);
         }
      }
   }

   private void fit(int var1, int var2) {
      if (this.lastW != var1 || this.lastH != var2) {
         this.view.zoom = 1.0F;
         this.view.panX = 0.0F;
         this.view.panY = 0.0F;
         float var3 = Float.MAX_VALUE;
         float var4 = Float.MAX_VALUE;
         float var5 = -Float.MAX_VALUE;
         float var6 = -Float.MAX_VALUE;

         for (int var7 = 0; var7 < 8; var7++) {
            float[] var8 = this.view
               .project(
                  this.doc,
                  (var7 & 1) == 0 ? 0.0F : this.doc.getWidth(),
                  (var7 & 2) == 0 ? 0.0F : this.doc.getHeight(),
                  (var7 & 4) == 0 ? 0.0F : this.doc.getLength(),
                  0,
                  0,
                  var1,
                  var2
               );
            var3 = Math.min(var3, var8[0]);
            var4 = Math.min(var4, var8[1]);
            var5 = Math.max(var5, var8[0]);
            var6 = Math.max(var6, var8[1]);
         }

         this.view.zoom = Math.min(5.0F, Math.min((var1 - 14.0F) / Math.max(1.0F, var5 - var3), (var2 - 14.0F) / Math.max(1.0F, var6 - var4)));
         this.view.panY = -0.02F * var2;
         this.lastW = var1;
         this.lastH = var2;
      }
   }

   void draw(int var1, int var2, int var3, int var4) {
      if (this.doc != null && var3 >= 24 && var4 >= 24) {
         this.fit(var3, var4);
         this.view.render(this.doc, var1, var2, var3, var4);
      }
   }
}
