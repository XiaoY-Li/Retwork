import com.alien.enterpriseRFID.reader.*;
import com.alien.enterpriseRFID.tags.Tag;
import java.util.HashSet;
import java.util.Set;

public class PhysicalAlienReader {
    private final AlienReaderConfig config;
    private final AlienClass1Reader reader;
    private boolean connected = false;

    public PhysicalAlienReader(AlienReaderConfig config) {
        this.config = config;
        this.reader = new AlienClass1Reader();
    }

    public String getName() {
        return config.name;
    }

    public String getIp() {
        return config.ip;
    }

    public void connect() throws AlienReaderException {
        reader.setConnection(config.ip, config.port);
        reader.setUsername(config.username);
        reader.setPassword(config.password);
        reader.open();

        reader.setReaderFunction("Alien");
        reader.doReaderCommand(config.freqCommand);

        reader.setPersistTime(-1);
        reader.setAcquireMode("INVENTORY");
        reader.setAcquireTime(0);

        reader.setTagListCustomFormat("Tag:${TAGIDB} TID:${G2DATA1} Time:${MSEC1}");
        reader.setTagListFormat(AlienClass1Reader.CUSTOM_FORMAT);

        reader.setRFAttenuations(0, 0, 0);
        reader.setAcqG2SL("ALL");

        reader.setAcquireG2Session(config.session);
        reader.setAcqG2Mask(1, 32, 0, "");

        reader.setAcquireG2Q(config.q);
        reader.doReaderCommand("AcqG2QMax = " + config.qMax);

        reader.setAcquireG2OpsMode(AlienClass1Reader.OFF);
        reader.doReaderCommand("AcqG2AntennaCombine = OFF");

        connected = true;
        System.out.println("[CONNECT] " + config.name + " @ " + config.ip);
    }

    public void close() {
        try {
            if (connected) {
                reader.close();
                connected = false;
                System.out.println("[CLOSE] " + config.name);
            }
        } catch (Exception ignored) {
        }
    }

    private void ensureConnected() throws AlienReaderException {
        if (!connected) {
            throw new AlienReaderException("Reader is not connected: " + config.name);
        }
    }

    private void useAntenna(int antennaPort) throws AlienReaderException {
        ensureConnected();
        reader.setAntennaSequence(String.valueOf(antennaPort));
    }

    public void setFlag(int antennaPort, String maskAction, String target) throws AlienReaderException {
        useAntenna(antennaPort);

        reader.clearTagList();
        reader.doReaderCommand(config.freqCommand);

        reader.setRFAttenuations(0, 0, 0);
        reader.setAcquireTime(0);
        reader.setAcqG2SL("ALL");

        reader.setAcquireG2Session(config.session);

        // Execute Select command(s) to update tag flag.
        reader.setAcquireG2Selects(config.flagSelectCount);

        // Mask length = 0 means all tags visible to this antenna are matched.
        reader.setAcqG2Mask(1, 32, 0, "");

        // "AB" for setting matched tags to A; "BA" for setting matched tags to B.
        reader.setAcqG2MaskAction(maskAction);
        reader.setAcquireG2Target(target);

        // Count=0: flag-setting only; no full inventory.
        reader.setAcquireG2Count(config.flagAcquireCount);

        reader.getCustomTagList();
    }

    public Tag[] inventoryFlag(int antennaPort, String target) throws AlienReaderException {
        useAntenna(antennaPort);

        reader.clearTagList();
        reader.doReaderCommand(config.freqCommand);

        reader.setRFAttenuations(0, 0, 0);
        reader.setAcquireTime(0);
        reader.setAcqG2SL("ALL");

        // No Select here. We must not modify flags during Query.
        reader.setAcquireG2Selects(0);

        reader.setAcquireG2Session(config.session);
        reader.setAcqG2Mask(1, 32, 0, "");
        reader.setAcquireG2Target(target);

        // Retwork only checks whether at least one tag exists.
        reader.setTimeOutMilliseconds(1000);
        reader.setAcquireG2Count(config.queryAcquireCount);
        reader.setAcquireG2Cycles(1);
        reader.setAcquireG2Q(3);
        reader.doReaderCommand("AcqG2QMax = 6");

        return reader.getCustomTagList();
    }

    public boolean hasFlagBTags(int antennaPort) throws AlienReaderException {
        Tag[] tags = inventoryFlag(antennaPort, "B");
        return tags != null && tags.length > 0;
    }

    public int countFlagBTags(int antennaPort) throws AlienReaderException {
        Tag[] tags = inventoryFlag(antennaPort, "B");
        return tags == null ? 0 : tags.length;
    }

    public Set<String> inventoryAllTags(int antennaPort) throws AlienReaderException {
        /*
         * Baseline inventory:
         * 1. Switch to the antenna port.
         * 2. Reset visible tags to flag A.
         * 3. Inventory target A and collect tag EPCs.
         *
         * This simulates the naive inventory-based solution:
         * each virtual reader independently collects all tags in its coverage.
         */
        useAntenna(antennaPort);

        // Reset visible tags to A before full inventory.
        setFlag(antennaPort, "AB", "A");

        useAntenna(antennaPort);

        reader.clearTagList();
        reader.doReaderCommand(config.freqCommand);

        reader.setRFAttenuations(0, 0, 0);
        reader.setAcquireTime(0);
        reader.setAcqG2SL("ALL");

        // No Select during inventory; directly read target A.
        reader.setAcquireG2Selects(0);
        reader.setAcquireG2Session(config.session);
        reader.setAcqG2Mask(1, 32, 0, "");
        reader.setAcquireG2Target("A");
        reader.setAcquireG2Count(config.baselineAcquireCount);

        Tag[] tags = reader.getCustomTagList();

        Set<String> result = new HashSet<>();

        if (tags != null) {
            for (Tag tag : tags) {
                if (tag != null && tag.getTagID() != null) {
                    result.add(tag.getTagID());
                }
            }
        }
        return result;
    }
}