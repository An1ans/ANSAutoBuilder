package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.List;
import java.util.Map;

/** Walls and fences through clicked points: they follow the ground and get towers in the corners and a gate. */
public final class Walls {
   public static final String[] STYLES = {"Фортечний мур", "Цегляна огорожа", "Частокіл", "Дерев'яний паркан", "Живопліт", "Сучасна огорожа"};
   public static final String[] TOWERS = {"Без веж", "Вежі квадратні", "Вежі круглі", "Вежі зі шпилем"};
   private static final String[] MIXES = {"stonebrick*7 stonebrick:2*1 stonebrick:1*1 cobblestone*1", "brick_block", "log:1*3 log:0*1", "planks:1", "leaves:4*4 leaves:5*1", "quartz_block"};
   public int style, height = 8, thick = 3, step = 7, towers = 1;
   public boolean gate = true;
   public final Mix mix = new Mix(MIXES[0]);

   public void style(int next) {
      style = next;
      mix.set(MIXES[next]);
      height = new int[]{8, 3, 5, 2, 3, 3}[next];
      thick = next == 0 ? 3 : 1;
      step = new int[]{7, 5, 6, 4, 6, 4}[next];
      towers = next == 0 ? 1 : 0;
   }

   private Plan p;

   public Plan build(StudioDocument doc, List<int[]> points) {
      p = new Plan(doc);
      if (points.isEmpty()) return p;
      int thick = style == 0 ? this.thick : 1;
      Path path = new Path(points, false, thick % 2 == 0 ? 0 : 0.5);
      double half = thick / 2.0;
      Map<Long, Path.Column> cells = path.columns(half + 1);
      double gateAt = -99;
      if (gate) {
         // the middle of the longest side
         double s = 0, best = 0;
         for (int i = 1; i < points.size(); i++) {
            double l = Math.hypot(points.get(i)[0] - points.get(i - 1)[0], points.get(i)[2] - points.get(i - 1)[2]);
            if (l > best) {
               best = l;
               gateAt = s + l / 2;
            }
            s += l;
         }
         if (best < 9) gateAt = -99;
      }
      for (Path.Column c : cells.values()) {
         double door = Math.abs(c.s - gateAt);
         int y = (int)Math.floor(c.y + 0.5), s = Math.floorMod((int)Math.floor(c.s), Math.max(2, step));
         if (style == 0) rampart(c, half, y, s, door);
         else if (c.d < 0.5 || c.d < 0.75 && Math.abs(c.side) < 0.71) fence(c, y, s, door);
      }
      if (style == 0 && towers > 0) for (int i = 0; i < points.size(); i++) tower(points.get(i), thick);
      return p;
   }

   private void footing(int x, int y, int z) {
      int g = p.ground(x, y, z);
      for (int i = y; i > g && i > y - 24; i--) p.set(x, i, z, mix.at(x, i, z, 0));
   }

   private void rampart(Path.Column c, double half, int y, int s, double door) {
      boolean body = c.d < half, buttress = s < 2;
      int top = y + height, wide = height > 6 ? 5 : 4;
      if (door < 2.5 && height >= 5) {
         // an arched gateway with a raised portcullis
         int arch = wide - (door < 1.5 ? 0 : 1);
         if (body) {
            p.set(c.x, y, c.z, Materials.of("cobblestone"));
            for (int i = 1; i <= height; i++) p.set(c.x, y + i, c.z, i > arch ? wall(c.x, y + i, c.z, i) : c.d < 0.5 && i >= arch ? Materials.of("iron_bars") : BlockEntry.AIR);
         }
         buttress = false;
      } else if (door < 4.2 && height >= 5) {
         buttress = true;
         if (body) column(c, y, top);
      } else if (body) column(c, y, top);
      if (body) {
         if (half > 1 && c.d < half - 1) p.set(c.x, top, c.z, Materials.of("stonebrick"));
         if (half < 1.5) crenel(c, top + 1);
         return;
      }
      int out = Path.facing(c.side * -c.at.tz, c.side * c.at.tx), back = out + 2 & 3;
      BlockEntry stone = Materials.of("stonebrick");
      boolean way = door < 2.5;
      if (!way && buttress) {
         footing(c.x, y, c.z);
         for (int i = 1; i <= height - 3; i++) p.set(c.x, y + i, c.z, wall(c.x, y + i, c.z, i));
         p.set(c.x, y + height - 2, c.z, Materials.stairs(stone, back, false));
      } else if (!way) {
         footing(c.x, y, c.z);
         p.set(c.x, y + 1, c.z, Materials.stairs(stone, back, false));
      }
      if (half >= 1.5) {
         // the parapet stands on corbels outside of the walkway
         if (!buttress || way) {
            if (s % 2 == 0) p.set(c.x, top - 1, c.z, Materials.stairs(stone, back, true));
         } else p.set(c.x, top - 1, c.z, Materials.stairs(stone, back, true));
         p.set(c.x, top, c.z, stone);
         crenel(c, top + 1);
      }
      if (!way && !buttress && s == step / 2 + 1 && height >= 6) {
         int ix = c.x + Turn.DX[back], iz = c.z + Turn.DZ[back];
         for (int i = 3; i <= 4; i++) p.set(ix, y + i, iz, Materials.of("iron_bars"));
      }
   }

   private void column(Path.Column c, int y, int top) {
      footing(c.x, y, c.z);
      for (int i = y + 1; i <= top; i++) p.set(c.x, i, c.z, wall(c.x, i, c.z, i - y));
   }

   /** Damp moss near the ground, the palette higher up. */
   private BlockEntry wall(int x, int y, int z, int above) {
      if (above <= 2 && mix.blocks.size() > 1 && Mix.hash(x, y, z, 21) < 0.22) return Materials.of("stonebrick:1");
      return mix.at(x, y, z, (double)above / height);
   }

   private void crenel(Path.Column c, int y) {
      boolean merlon = Math.floorMod((int)Math.floor(c.s), 4) < 2;
      p.set(c.x, y, c.z, merlon ? Materials.of("stonebrick") : Materials.of("stone_slab:5"));
      if (merlon) p.set(c.x, y + 1, c.z, Materials.of("stone_slab:5"));
   }

   private void fence(Path.Column c, int y, int s, double door) {
      int x = c.x, z = c.z, g = p.ground(x, y + 3, z);
      if (g >= 0 && Math.abs(g - y) <= 4) y = g;
      footing(x, y, z);
      boolean way = door < 1.5, jamb = door >= 1.5 && door < 2.5, post = jamb || !way && s == 0;
      if (way) return;
      BlockEntry main = mix.at(x, y, z), stone = Materials.of("stonebrick");
      for (int i = 1; i <= height + (jamb ? 1 : 0); i++) {
         BlockEntry b;
         if (style == 1) b = post ? stone : i == height ? Materials.of("iron_bars") : i > 1 && i > height / 2 ? Materials.of("iron_bars") : i == 1 ? stone : mix.at(x, y + i, z);
         else if (style == 2) b = i == height && Mix.hash(x, 0, z, 3) < 0.4 && !jamb ? null : Materials.log(main, 0);
         else if (style == 3) b = post ? Materials.of("log:1") : Materials.post(main);
         else if (style == 4) b = jamb ? stone : mix.at(x, y + i, z);
         else b = post ? main : i == 1 ? Materials.of("double_stone_slab") : Materials.of("stained_glass_pane:8");
         if (b != null) p.set(x, y + i, z, b);
      }
      int over = y + height + (jamb ? 2 : 1);
      if (style == 2 && Mix.hash(x, 0, z, 3) >= 0.4 && !jamb) p.set(x, over, z, Materials.of("fence"));
      else if (jamb && style != 5) p.set(x, over, z, Materials.of("glowstone"));
      else if (post && style != 4 && style != 2) p.set(x, over, z, style == 1 ? Materials.of("stone_slab:5") : style == 3 ? Materials.of("wooden_slab:1") : Materials.of("glowstone"));
   }

   private void tower(int[] at, int thick) {
      boolean round = towers > 1;
      int r = Math.max(3, thick / 2 + 3), top = height + 4;
      BlockEntry stone = Materials.of("stonebrick");
      for (int dx = -r - 1; dx <= r + 1; dx++) for (int dz = -r - 1; dz <= r + 1; dz++) {
         double d = round ? Math.hypot(dx, dz) - 0.35 : Math.max(Math.abs(dx), Math.abs(dz));
         int x = at[0] + dx, y = at[1], z = at[2] + dz, back = Path.facing(-dx, -dz);
         if (d > r + 1) continue;
         if (d > r) {
            boolean corner = !round && Math.abs(dx) == Math.abs(dz);
            footing(x, y, z);
            if (!corner && p.at(x, y + 1, z).isAir()) p.set(x, y + 1, z, Materials.stairs(stone, back, false));
            p.set(x, y + top - 1, z, corner ? stone : Materials.stairs(stone, back, true));
            p.set(x, y + top, z, stone);
            boolean merlon = round ? (int)Math.floor((Math.atan2(dz, dx) + Math.PI) / Math.PI * (r + 1) * 1.55) % 2 == 0 : corner || Math.floorMod(dx + dz + r + 1, 4) < 2;
            if (towers < 3) {
               p.set(x, y + top + 1, z, merlon ? stone : Materials.of("stone_slab:5"));
               if (merlon) p.set(x, y + top + 2, z, Materials.of("stone_slab:5"));
            }
            continue;
         }
         boolean shell = d > r - 1;
         footing(x, y, z);
         for (int i = 1; i <= top; i++) {
            boolean floor = i == top || i == height;
            if (shell) p.set(x, y + i, z, slit(dx, dz, i) ? Materials.of("iron_bars") : i == height ? stone : wall(x, y + i, z, i));
            else p.set(x, y + i, z, floor ? Materials.of("planks:1") : BlockEntry.AIR);
         }
         if (dx == 0 && dz == 0 && towers < 3) p.set(x, y + top + 1, z, Materials.of("glowstone"));
      }
      if (towers == 3) spire(at[0], at[1] + top + 1, at[2], r + 1.65);
   }

   private boolean slit(int dx, int dz, int i) {
      return (dx == 0 || dz == 0) && (i % 6 == 3 || i % 6 == 4) && i < height + 3;
   }

   /** A pointed roof of dark stairs on a ring of posts. */
   private void spire(int x, int y, int z, double r) {
      BlockEntry tile = Materials.of("planks:5");
      int n = (int)Math.ceil(r), h = (int)Math.ceil(r * 2.2);
      for (int i = 0; i <= h; i++) {
         double now = r * (1 - (double)i / h), next = r * (1 - (double)(i + 1) / h);
         for (int dx = -n; dx <= n; dx++) for (int dz = -n; dz <= n; dz++) {
            double d = Math.hypot(dx, dz);
            if (d > now || d < next - 1.3) continue;
            boolean rim = d > next;
            p.set(x + dx, y + i, z + dz, rim && d > 0 ? Materials.stairs(tile, Path.facing(-dx, -dz), false) : tile);
         }
      }
      p.set(x, y + h, z, tile);
      p.set(x, y + h + 1, z, Materials.of("fence"));
      p.set(x, y + h + 2, z, Materials.of("fence"));
   }
}
