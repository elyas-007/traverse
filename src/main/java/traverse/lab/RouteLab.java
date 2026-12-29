package main.java.traverse.lab;

import java.util.Scanner;

public class RouteLab {
    private final Scanner in = new Scanner(System.in);

    public static boolean active(String[] args) {
        return args.length == 2 && args[0].equals("--lab");
    }

    public static final class Trip {
        public int source;
        public int[] targets;
        public int[][] blocked;
    }

    public Trip next() {
        if (!in.hasNextInt()) return null;
        Trip t = new Trip();
        t.source = in.nextInt();
        t.targets = new int[in.nextInt()];
        for (int i=0; i<t.targets.length; i++) t.targets[i]=in.nextInt();
        t.blocked = new int[in.nextInt()][2];
        for (int[] pair : t.blocked) { pair[0]=in.nextInt(); pair[1]=in.nextInt(); }
        return t;
    }

    public static void answer(int[] path) {
        if (path == null || path.length == 0) {
            System.out.println("-1");
            return;
        }

        StringBuilder s = new StringBuilder();
        for (int v : path) {
            if (!s.isEmpty()) {
                s.append(' ');
                s.append(v);
            }
        }
        System.out.println(s);
    }

    public static void skip() {
        System.out.println("SKIP");
    }
}
