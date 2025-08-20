// File: DiskSchedulingSimulator.java
import java.util.*;

public class DiskSchedulingSimulator {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Disk Scheduling Simulator ===");
        System.out.print("Enter number of requests: ");
        int n = sc.nextInt();
        int[] req = new int[n];
        System.out.println("Enter request queue (cylinder numbers):");
        for (int i=0;i<n;i++) req[i]=sc.nextInt();
        System.out.print("Enter initial head position: ");
        int head = sc.nextInt();
        System.out.print("Enter disk max cylinder (e.g., 199 for 0..199): ");
        int maxCyl = sc.nextInt();

        System.out.println("\nChoose Algorithm: 1) FCFS  2) SSTF  3) SCAN  4) C-SCAN");
        int ch = sc.nextInt();

        Result res;
        switch (ch) {
            case 1: res = fcfs(req, head); break;
            case 2: res = sstf(req, head); break;
            case 3: res = scan(req, head, maxCyl, true); break;   // true => move towards higher first
            case 4: res = cscan(req, head, maxCyl); break;
            default: System.out.println("Invalid"); return;
        }
        print(res);
    }

    static class Result {
        List<Integer> sequence; int movement;
        Result(List<Integer> seq, int mv){ sequence=seq; movement=mv; }
    }

    static Result fcfs(int[] req, int head) {
        List<Integer> seq = new ArrayList<>();
        int cur = head, move = 0;
        for (int r: req) { move += Math.abs(r-cur); seq.add(r); cur = r; }
        return new Result(seq, move);
    }

    static Result sstf(int[] req, int head) {
        List<Integer> pending = new ArrayList<>();
        for (int r: req) pending.add(r);
        List<Integer> seq = new ArrayList<>();
        int cur = head, move = 0;
        while (!pending.isEmpty()) {
            int best = -1, bestDist = Integer.MAX_VALUE, idx = -1;
            for (int i=0;i<pending.size();i++) {
                int d = Math.abs(pending.get(i)-cur);
                if (d < bestDist) { bestDist = d; best = pending.get(i); idx=i; }
            }
            move += bestDist; cur = best; seq.add(best); pending.remove(idx);
        }
        return new Result(seq, move);
    }

    // SCAN (Elevator). directionUp=true means go up first (to max), then reverse.
    static Result scan(int[] req, int head, int maxCyl, boolean directionUp) {
        List<Integer> lower = new ArrayList<>(), higher = new ArrayList<>();
        for (int r: req) { if (r < head) lower.add(r); else higher.add(r); }
        Collections.sort(lower); Collections.sort(higher);
        List<Integer> seq = new ArrayList<>();
        int cur = head, move = 0;

        if (directionUp) {
            for (int r: higher) { move += Math.abs(r-cur); seq.add(r); cur = r; }
            if (!lower.isEmpty()) { move += Math.abs(maxCyl - cur); cur = maxCyl; }
            for (int i=lower.size()-1;i>=0;i--) { int r=lower.get(i); move += Math.abs(r-cur); seq.add(r); cur=r; }
        } else {
            for (int i=lower.size()-1;i>=0;i--) { int r=lower.get(i); move += Math.abs(r-cur); seq.add(r); cur=r; }
            if (!higher.isEmpty()) { move += Math.abs(cur - 0); cur = 0; }
            for (int r: higher) { move += Math.abs(r-cur); seq.add(r); cur=r; }
        }
        return new Result(seq, move);
        }

    // C-SCAN: go one way to the end, jump to start, continue.
    static Result cscan(int[] req, int head, int maxCyl) {
        List<Integer> lower = new ArrayList<>(), higher = new ArrayList<>();
        for (int r: req) { if (r < head) lower.add(r); else higher.add(r); }
        Collections.sort(lower); Collections.sort(higher);
        List<Integer> seq = new ArrayList<>();
        int cur = head, move = 0;

        // go up to max
        for (int r: higher) { move += Math.abs(r-cur); seq.add(r); cur = r; }
        if (!lower.isEmpty()) {
            // move to end, jump to 0 (jump not counted as movement across media in standard C-SCAN? 
            // In many textbooks, the jump is not counted; here we will NOT count the jump.)
            move += Math.abs(maxCyl - cur); cur = 0;  // reached end; reset to 0 with no extra move
        }
        for (int r: lower) { move += Math.abs(r-cur); seq.add(r); cur = r; }

        return new Result(seq, move);
    }

    static void print(Result r) {
        System.out.println("\nService Order: " + r.sequence);
        System.out.println("Total Head Movement: " + r.movement + " cylinders");
    }
}
