package com.scorp.core.eds.page;

import org.apache.sling.api.resource.Resource;

public interface PageLoader {

    EDSPage load(Resource pageResource);

}