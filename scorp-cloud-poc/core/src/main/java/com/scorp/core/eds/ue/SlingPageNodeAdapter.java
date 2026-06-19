package com.scorp.core.eds.ue;

import org.apache.sling.api.resource.Resource;

import java.util.ArrayList;
import java.util.List;

/** Adapts a Sling {@link Resource} to {@link EdsConverter.PageNode}. */
public class SlingPageNodeAdapter implements EdsConverter.PageNode {

    private final Resource resource;

    public SlingPageNodeAdapter(Resource resource) {
        this.resource = resource;
    }

    @Override
    public String getName() {
        return resource.getName();
    }

    @Override
    public String getResourceType() {
        return resource.getResourceType();
    }

    @Override
    public String getProperty(String key) {
        Object value = resource.getValueMap().get(key);
        return value == null ? null : String.valueOf(value);
    }

    @Override
    public List<EdsConverter.PageNode> getChildren() {
        List<EdsConverter.PageNode> children = new ArrayList<>();
        for (Resource child : resource.getChildren()) {
            children.add(new SlingPageNodeAdapter(child));
        }
        return children;
    }
}
