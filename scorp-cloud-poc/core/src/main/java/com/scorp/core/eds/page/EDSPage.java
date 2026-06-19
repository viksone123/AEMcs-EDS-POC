package com.scorp.core.eds.page;

import java.util.ArrayList;
import java.util.List;

public class EDSPage {

    private String pageName;

    private String pagePath;

    private List<EDSComponent> components =
            new ArrayList<>();

    public String getPageName() {
        return pageName;
    }

    public void setPageName(String pageName) {
        this.pageName = pageName;
    }

    public String getPagePath() {
        return pagePath;
    }

    public void setPagePath(String pagePath) {
        this.pagePath = pagePath;
    }

    public List<EDSComponent> getComponents() {
        return components;
    }

    public void setComponents(
            List<EDSComponent> components) {
        this.components = components;
    }
}