import java.util.ArrayList;
import java.util.List;

public class BaselineDemo {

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
         * Tuning parameters.
         */
        reader1Config.flagSelectCount = 1;
        reader2Config.flagSelectCount = 1;

        reader1Config.flagAcquireCount = 0;
        reader2Config.flagAcquireCount = 0;

        reader1Config.queryAcquireCount = 1;
        reader2Config.queryAcquireCount = 1;

        // Baseline needs more inventory rounds to collect tags more completely.
        reader1Config.baselineAcquireCount = 3;
        reader2Config.baselineAcquireCount = 3;

        PhysicalAlienReader physicalReader1 = new PhysicalAlienReader(reader1Config);
        PhysicalAlienReader physicalReader2 = new PhysicalAlienReader(reader2Config);

        List<VirtualAlienReader> virtualReaders = new ArrayList<>();

        /*
         * If your Alien reader uses antenna ports 1-4 instead of 0-3,
         * change the antenna indices here.
         */
        virtualReaders.add(new VirtualAlienReader("V0", physicalReader1, 0));
        virtualReaders.add(new VirtualAlienReader("V1", physicalReader1, 1));
        virtualReaders.add(new VirtualAlienReader("V2", physicalReader1, 2));
        virtualReaders.add(new VirtualAlienReader("V3", physicalReader1, 3));

        virtualReaders.add(new VirtualAlienReader("V4", physicalReader2, 0));
        virtualReaders.add(new VirtualAlienReader("V5", physicalReader2, 1));
        virtualReaders.add(new VirtualAlienReader("V6", physicalReader2, 2));
        virtualReaders.add(new VirtualAlienReader("V7", physicalReader2, 3));

        try {
            physicalReader1.connect();
            physicalReader2.connect();

            BaselineProtocol baselineProtocol = new BaselineProtocol();
            BaselineProtocol.BaselineResult baselineResult =
                    baselineProtocol.discoverTopologyByFullInventory(virtualReaders);
            baselineProtocol.printAdjacencyMatrix(virtualReaders, baselineResult.graph);
        } finally {
            physicalReader1.close();
            physicalReader2.close();
        }
    }
}