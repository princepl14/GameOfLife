package com.princepl14.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WorldHistory {

    private static final byte MAX_HISTORY_SIZE = 10;
    private final List<byte[][]> snapshots = new ArrayList<>();

    public boolean isCycle(byte[][] nextField){
        for (byte[][] pastfield : snapshots) {
            if(Arrays.deepEquals(pastfield, nextField)) {
                return true;
            }
        }
        return false;
    }
    public void record(byte[][] field){
        snapshots.add(field);
        if(snapshots.size() > MAX_HISTORY_SIZE){
            snapshots.remove(0);
        }
    }
    public void clear(){
        snapshots.clear();
    }
}
