package com.scorp.core.eds.component;

import java.util.HashMap;
import java.util.Map;

public class EDSBlock {

    private String blockType;

    private Map<String, Object> data =
            new HashMap<>();

    public String getBlockType() {
        return blockType;
    }

    public void setBlockType(String blockType) {
        this.blockType = blockType;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }
}