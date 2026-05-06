import java.util.List;

public class RetworkProtocol {

    public static class LinkResult {
        public final VirtualAlienReader r1;
        public final VirtualAlienReader r2;
        public final boolean connected;
        public final int flagBTagCount;
        public final long elapsedMs;

        public LinkResult(
                VirtualAlienReader r1,
                VirtualAlienReader r2,
                boolean connected,
                int flagBTagCount,
                long elapsedMs
        ) {
            this.r1 = r1;
            this.r2 = r2;
            this.connected = connected;
            this.flagBTagCount = flagBTagCount;
            this.elapsedMs = elapsedMs;
        }
    }

    public LinkResult detectConnection(VirtualAlienReader r1, VirtualAlienReader r2) throws Exception {
        long start = System.currentTimeMillis();

        // Step 1: vi sets all tags in its coverage to flag A.
        r1.setFlagA();
        // Step 2: vj sets all tags in its coverage to flag B.
        r2.setFlagB();
        // Step 3: vi inventories tags with flag B.
        int count = r1.countFlagBTags();

        long elapsed = System.currentTimeMillis() - start;

        return new LinkResult(r1, r2, count > 0, count, elapsed);
    }

    public boolean[][] discoverTopology(List<VirtualAlienReader> readers) throws Exception {
        int n = readers.size();
        boolean[][] graph = new boolean[n][n];

        long totalElapsed = 0;

        System.out.println("========== Retwork Topology Discovery ==========");
        System.out.println("Virtual reader number: " + n);
        System.out.println();

        for (int i = 0; i < n; i++) {
            graph[i][i] = false;

            for (int j = i + 1; j < n; j++) {
                LinkResult result = detectConnection(readers.get(i), readers.get(j));

                graph[i][j] = result.connected;
                graph[j][i] = result.connected;
                totalElapsed += result.elapsedMs;

                System.out.println("[PAIR] " + result.r1 + " <-> " + result.r2 + " | connected=" + result.connected
                                + " | flagBTags=" + result.flagBTagCount + " | time=" + result.elapsedMs + " ms");
            }
        }
        System.out.println();
        System.out.println("Total topology discovery time: " + totalElapsed + " ms");
        System.out.println("================================================");
        System.out.println();

        return graph;
    }

    public void printAdjacencyMatrix(List<VirtualAlienReader> readers, boolean[][] graph) {
        System.out.println("Adjacency Matrix:");

        System.out.print("       ");
        for (VirtualAlienReader r : readers) {
            System.out.printf("%8s", r.getName());
        }
        System.out.println();

        for (int i = 0; i < graph.length; i++) {
            System.out.printf("%7s", readers.get(i).getName());

            for (int j = 0; j < graph[i].length; j++) {
                System.out.printf("%8d", graph[i][j] ? 1 : 0);
            }
            System.out.println();
        }
    }
}