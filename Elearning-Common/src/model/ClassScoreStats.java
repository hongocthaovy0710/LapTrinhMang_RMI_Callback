package model;

import java.io.Serializable;

public class ClassScoreStats implements Serializable {
    private int aCount;
    private int bCount;
    private int cCount;
    private int dCount;
    private int fCount;
    private int total;

    public ClassScoreStats(int aCount, int bCount, int cCount, int dCount, int fCount, int total) {
        this.aCount = aCount;
        this.bCount = bCount;
        this.cCount = cCount;
        this.dCount = dCount;
        this.fCount = fCount;
        this.total = total;
    }

    public int getACount() { return aCount; }
    public int getBCount() { return bCount; }
    public int getCCount() { return cCount; }
    public int getDCount() { return dCount; }
    public int getFCount() { return fCount; }
    public int getTotal() { return total; }
}
