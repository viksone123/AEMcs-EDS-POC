package com.scorp.core.eds.template;

import java.util.ArrayList;
import java.util.List;

public class EDSTemplate {

    private String name;

    private String path;

    private List<String> fixedBlocks = new ArrayList<>();

    private String editableRegion;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public List<String> getFixedBlocks() {
        return fixedBlocks;
    }

    public void setFixedBlocks(List<String> fixedBlocks) {
        this.fixedBlocks = fixedBlocks;
    }

    public String getEditableRegion() {
        return editableRegion;
    }

    public void setEditableRegion(String editableRegion) {
        this.editableRegion = editableRegion;
    }
}