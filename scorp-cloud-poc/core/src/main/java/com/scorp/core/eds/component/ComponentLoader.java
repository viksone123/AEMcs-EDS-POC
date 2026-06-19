package com.scorp.core.eds.component;

import org.apache.sling.api.resource.Resource;

public interface ComponentLoader {

    EDSBlock load(Resource component);

}