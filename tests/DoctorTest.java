import com.ans.aistudio.core.SchemeDoctor;
import com.ans.aistudio.core.SchemeDoctor.Kind;
import java.util.*;

/** One sound house, then one mistake at a time: each must be found, and nothing else. */
public class DoctorTest {
   static final int W = 13, H = 8, L = 13;
   // 0 air, 1 stone, 2 glass, 3 lamp, 4 sand, 5 water, 6 door (way along X), 7 torch, 8 portal
   static final int OP = SchemeDoctor.opacity(15), STONE = SchemeDoctor.FULL | SchemeDoctor.CUBE | OP;
   static final int[] FLAGS = {0, STONE, SchemeDoctor.CUBE, STONE | SchemeDoctor.light(15), STONE | SchemeDoctor.FALLS,
      SchemeDoctor.SOURCE | SchemeDoctor.FLUID | SchemeDoctor.opacity(3), SchemeDoctor.DOOR, SchemeDoctor.light(14), SchemeDoctor.ODD};
   static int[] c;

   static int at(int x, int y, int z) { return (y * L + z) * W + x; }

   /** Walls 1..11, floor at 0, roof at 5, a doorway at x=1, one lamp in the middle of the floor and four by the corners. */
   static void house() {
      c = new int[W * H * L];
      for (int x = 0; x < W; x++) for (int z = 0; z < L; z++) {
         c[at(x, 0, z)] = 1;
         boolean in = x >= 1 && z >= 1 && x <= 11 && z <= 11, wall = in && (x == 1 || z == 1 || x == 11 || z == 11);
         if (in) c[at(x, 5, z)] = 1;
         if (wall) for (int y = 1; y < 5; y++) c[at(x, y, z)] = 1;
      }
      c[at(1, 1, 6)] = 6;
      c[at(1, 2, 6)] = 0;
      c[at(6, 7, 6)] = 7; c[at(6, 6, 6)] = 1;
      for (int x : new int[] {4, 8}) for (int z : new int[] {4, 8}) c[at(x, 0, z)] = 3;
   }

   static SchemeDoctor look() { return new SchemeDoctor(W, H, L, c, FLAGS); }

   static void only(String what, Kind... kinds) {
      Set<Kind> got = look().found.keySet(), want = new TreeSet<>(Arrays.asList(kinds));
      if (!got.equals(want)) throw new AssertionError(what + ": " + got + ", expected " + want);
   }

   public static void main(String[] a) {
      house(); only("sound house");
      house(); for (int x : new int[] {4, 8}) for (int z : new int[] {4, 8}) c[at(x, 0, z)] = 1;
      only("no lamps", Kind.DARK);
      int[] lamps = look().lamps();
      if (lamps.length < 1 || lamps.length > 6) throw new AssertionError("lamps " + lamps.length);
      for (int i : lamps) c[i - W * L] = 3;
      only("after lighting");
      house(); c[at(5, 3, 5)] = 1; only("lone block", Kind.FLOATING);
      house(); c[at(4, 5, 4)] = 0; only("hole in the roof", Kind.HOLE);
      house(); c[at(4, 5, 4)] = c[at(5, 5, 4)] = 0; only("two block hole in the roof", Kind.HOLE);
      house(); c[at(11, 3, 5)] = 0; only("hole in the wall", Kind.HOLE);
      house(); c[at(11, 1, 5)] = c[at(11, 2, 5)] = 0; only("second doorway is not a hole");
      house(); c[at(5, 1, 5)] = 5; only("puddle", Kind.FLUID);
      house(); c[at(5, 4, 5)] = 4; only("sand under the roof", Kind.FALLING);
      house(); c[at(2, 1, 6)] = 1; only("blocked door", Kind.DOOR);
      house(); c[at(5, 1, 5)] = 8; only("portal", Kind.ODD);
      house(); for (int y = 1; y < 4; y++) for (int x = 5; x < 8; x++) for (int z = 5; z < 8; z++) c[at(x, y, z)] = 1;
      only("solid pillar", Kind.HIDDEN);
      house(); for (int i = 0; i < W * L; i++) c[i] = 0; only("empty layer below", Kind.MARGIN);
      house(); c[at(3, 3, 3)] = 1; c[at(9, 3, 9)] = 1; c[at(9, 3, 8)] = 1;
      int[] p = look().places(Kind.FLOATING);
      if (p.length != 2 || p[0] == at(3, 3, 3)) throw new AssertionError("places " + Arrays.toString(p));

      Random r = new Random(5);
      c = new int[128 * 128 * 128];
      for (int i = 0; i < c.length; i++) c[i] = r.nextInt(3) == 0 ? 1 + r.nextInt(8) : 0;
      long t = System.nanoTime();
      SchemeDoctor d = new SchemeDoctor(128, 128, 128, c, FLAGS);
      long mid = System.nanoTime();
      int n = d.lamps().length;
      System.out.println("doctor OK; noise of 2M cells " + (mid - t) / 1000000 + " ms, " + n + " lamps " + (System.nanoTime() - mid) / 1000000 + " ms");
   }
}
