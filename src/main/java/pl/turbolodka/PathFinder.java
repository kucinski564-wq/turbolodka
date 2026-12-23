package pl.turbolodka;

import java.util.*;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PathFinder {
    private record Node(int x, int z, double g, double f) {}

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xffffffffL);
    }

    private static boolean open(World w, int x, int y, int z) {
        BlockPos p = new BlockPos(x, y, z);
        return w.getBlockState(p).getCollisionShape(w, p).isEmpty();
    }

    // lod pod spodem i 1 blok luzu od scian
    private static boolean free(World w, int x, int y, int z) {
        if (!w.getBlockState(new BlockPos(x, y - 1, z)).isIn(BlockTags.ICE)) return false;
        for (int a = -1; a <= 1; a++)
            for (int b = -1; b <= 1; b++)
                if (!open(w, x + a, y, z + b)) return false;
        return true;
    }

    private static boolean line(World w, int y, int[] a, int[] b) {
        int steps = (int) (Math.hypot(b[0] - a[0], b[1] - a[1]) * 4) + 1;
        for (int i = 1; i <= steps; i++) {
            int x = (int) Math.floor(a[0] + 0.5 + (b[0] - a[0]) * (double) i / steps);
            int z = (int) Math.floor(a[1] + 0.5 + (b[1] - a[1]) * (double) i / steps);
            if (!free(w, x, y, z)) return false;
        }
        return true;
    }

    // zwraca liste zakretow albo null, gdy nie ma drogi
    public static List<int[]> find(World w, int sx, int y, int sz, int tx, int tz) {
        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingDouble(Node::f));
        Map<Long, Double> cost = new HashMap<>();
        Map<Long, int[]> parent = new HashMap<>();
        queue.add(new Node(sx, sz, 0, 0));
        cost.put(key(sx, sz), 0.0);
        int checked = 0;
        while (!queue.isEmpty() && checked++ < 80000) {
            Node n = queue.poll();
            if (Math.hypot(n.x() - tx, n.z() - tz) <= 3) {
                List<int[]> path = new ArrayList<>();
                int[] c = {n.x(), n.z()};
                while (c != null) {
                    path.add(c);
                    c = parent.get(key(c[0], c[1]));
                }
                Collections.reverse(path);
                List<int[]> corners = new ArrayList<>();
                int i = 0;
                while (i < path.size() - 1) {
                    int j = path.size() - 1;
                    while (j > i + 1 && !line(w, y, path.get(i), path.get(j))) j--;
                    corners.add(path.get(j));
                    i = j;
                }
                return corners;
            }
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    int x = n.x() + a, z = n.z() + b;
                    double g = n.g() + Math.hypot(a, b);
                    if (g >= cost.getOrDefault(key(x, z), Double.MAX_VALUE)) continue;
                    boolean nearStart = Math.abs(x - sx) <= 1 && Math.abs(z - sz) <= 1;
                    if (nearStart ? !open(w, x, y, z) : !free(w, x, y, z)) continue;
                    cost.put(key(x, z), g);
                    parent.put(key(x, z), new int[]{n.x(), n.z()});
                    queue.add(new Node(x, z, g, g + Math.hypot(x - tx, z - tz)));
                }
            }
        }
        return null;
    }
}
