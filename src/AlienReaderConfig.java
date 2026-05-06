

public class AlienReaderConfig {
    public final String name;
    public final String ip;
    public final String freqCommand;
    public final int session;

    public int port = 23;
    public String username = "alien";
    public String password = "password";

    public int q = 8;
    public int qMax = 10;

    // Select/flag-setting stage.
    public int flagSelectCount = 1;
    // Count = 0 means we only trigger Select/flag setting and do not perform a full inventory.
    public int flagAcquireCount = 0;
    // Query/inventory stage.
    public int queryAcquireCount = 1;

    // Baseline full inventory count.
    // Larger value improves completeness but increases time cost.
    public int baselineAcquireCount = 3;

    public AlienReaderConfig(String name, String ip, String freqCommand, int session) {
        this.name = name;
        this.ip = ip;
        this.freqCommand = freqCommand;
        this.session = session;
    }
}