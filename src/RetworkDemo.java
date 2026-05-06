import java.util.ArrayList;
import java.util.List;

public class RetworkDemo {

    public static void main(String[] args) throws Exception {
        AlienReaderConfig reader1Config = new AlienReaderConfig(
                "PhysicalReader-1",
                "192.168.1.102",
                "freq=0",
                2
        );

        AlienReaderConfig reader2Config = new AlienReaderConfig(
                "PhysicalReader-2",
                "192.168.1.103",
                "freq=15",
                2
        );

        /*
         * Optional tuning.
         */
        reader1Config.flagSelectCount = 1;
        reader2Config.flagSelectCount = 1;

        reader1Config.flagAcquireCount = 0;
        reader2Config.flagAcquireCount = 0;

        reader1Config.queryAcquireCount = 1;
        reader2Config.queryAcquireCount = 1;

        PhysicalAlienReader physicalReader1 = new PhysicalAlienReader(reader1Config);
        PhysicalAlienReader physicalReader2 = new PhysicalAlienReader(reader2Config);

        List<VirtualAlienReader> virtualReaders = new ArrayList<>();

        /*
         * Two physical readers, each with up to four antenna ports.
         */
        // Physical reader 1: virtual readers V0-V3
        virtualReaders.add(new VirtualAlienReader("V0", physicalReader1, 0));
        virtualReaders.add(new VirtualAlienReader("V1", physicalReader1, 1));
        virtualReaders.add(new VirtualAlienReader("V2", physicalReader1, 2));
        virtualReaders.add(new VirtualAlienReader("V3", physicalReader1, 3));

        // Physical reader 2: virtual readers V4-V7
        virtualReaders.add(new VirtualAlienReader("V4", physicalReader2, 0));
        virtualReaders.add(new VirtualAlienReader("V5", physicalReader2, 1));
        virtualReaders.add(new VirtualAlienReader("V6", physicalReader2, 2));
        virtualReaders.add(new VirtualAlienReader("V7", physicalReader2, 3));

        try {
            physicalReader1.connect();
            physicalReader2.connect();

            RetworkProtocol protocol = new RetworkProtocol();
            boolean[][] graph = protocol.discoverTopology(virtualReaders);
            protocol.printAdjacencyMatrix(virtualReaders, graph);
        } finally {
            physicalReader1.close();
            physicalReader2.close();
        }
    }
}