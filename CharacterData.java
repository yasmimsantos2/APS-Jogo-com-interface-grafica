public class CharacterData {

    private final String name;
    private final String idlePath;
    private final String walkPath;
    private final String jumpPath;
    private final String sitPath;

    public CharacterData(String name, String idlePath, String walkPath, String jumpPath, String sitPath) {
        this.name = name;
        this.idlePath = idlePath;
        this.walkPath = walkPath;
        this.jumpPath = jumpPath;
        this.sitPath = sitPath;
    }

    public String getName() {
        return name;
    }

    public String getIdlePath() {
        return idlePath;
    }

    public String getWalkPath() {
        return walkPath;
    }

    public String getJumpPath() {
        return jumpPath;
    }

    public String getSitPath() {
        return sitPath;
    }
}