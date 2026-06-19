package com.scorp.core.eds.component;

import org.apache.sling.api.resource.Resource;

public interface ComponentMapper {

    boolean supports(String resourceType);

    EDSBlock map(Resource resource);

}