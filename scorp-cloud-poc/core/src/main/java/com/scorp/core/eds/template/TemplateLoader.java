package com.scorp.core.eds.template;

import org.apache.sling.api.resource.Resource;

public interface TemplateLoader {

    EDSTemplate load(Resource templateResource);

}