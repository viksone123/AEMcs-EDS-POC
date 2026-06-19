package com.scorp.core.eds.xf;

import java.util.ArrayList;
import java.util.List;

import com.scorp.core.eds.component.EDSBlock;

public class EDSXF {

    private String xfName;

    private String xfPath;

    private List<EDSBlock> blocks =
            new ArrayList<>();

    public String getXfName() {
        return xfName;
    }

    public void setXfName(String xfName) {
        this.xfName = xfName;
    }

    public String getXfPath() {
        return xfPath;
    }

    public void setXfPath(String xfPath) {
        this.xfPath = xfPath;
    }

    public List<EDSBlock> getBlocks() {
        return blocks;
    }

    public void setBlocks(
            List<EDSBlock> blocks) {
        this.blocks = blocks;
    }
}