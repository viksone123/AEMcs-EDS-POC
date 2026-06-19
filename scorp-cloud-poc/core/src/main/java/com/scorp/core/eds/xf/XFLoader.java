package com.scorp.core.eds.xf;

import org.apache.sling.api.resource.Resource;

public interface XFLoader {

    EDSXF load(Resource xfResource);

}