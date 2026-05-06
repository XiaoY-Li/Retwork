import java.util.Set;

public class VirtualAlienReader {
    private final String name;
    private final PhysicalAlienReader physicalReader;
    private final int antennaPort;

    public VirtualAlienReader(
            String name,
            PhysicalAlienReader physicalReader,
            int antennaPort
    ) {
        this.name = name;
        this.physicalReader = physicalReader;
        this.antennaPort = antennaPort;
    }

    public String getName() {
        return name;
    }

    public PhysicalAlienReader getPhysicalReader() {
        return physicalReader;
    }

    public int getAntennaPort() {
        return antennaPort;
    }

    public void setFlagA() throws Exception {
        physicalReader.setFlag(antennaPort, "AB", "A");
    }

    public void setFlagB() throws Exception {
        physicalReader.setFlag(antennaPort, "BA", "B");
    }

    public boolean hasFlagBTags() throws Exception {
        return physicalReader.hasFlagBTags(antennaPort);
    }

    public int countFlagBTags() throws Exception {
        return physicalReader.countFlagBTags(antennaPort);
    }

    public Set<String> inventoryAllTags() throws Exception {
        return physicalReader.inventoryAllTags(antennaPort);
    }

    @Override
    public String toString() {
        return name + "(" + physicalReader.getName() + ", ant=" + antennaPort + ")";
    }
}