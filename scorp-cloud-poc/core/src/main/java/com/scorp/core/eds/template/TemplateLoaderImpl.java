package com.scorp.core.eds.template;

import org.apache.sling.api.resource.Resource;
import org.osgi.service.component.annotations.Component;

@Component(service = TemplateLoader.class)
public class TemplateLoaderImpl implements TemplateLoader {

    @Override
    public EDSTemplate load(Resource templateResource) {

        EDSTemplate template = new EDSTemplate();

        template.setName(templateResource.getName());
        template.setPath(templateResource.getPath());

        scan(templateResource, template);

        return template;
    }

    private void scan(Resource resource,
                      EDSTemplate template) {

        String nodeName = resource.getName();

        // Experience Fragments
        if (nodeName.startsWith("experiencefragment")) {

            String fragmentPath =
                    resource.getValueMap()
                            .get("fragmentPath", String.class);

            if (fragmentPath != null) {
                template.getFixedBlocks().add(fragmentPath);
            } else {
                template.getFixedBlocks().add(nodeName);
            }
        }

        // Editable Region
        if ("container".equals(nodeName)) {
            template.setEditableRegion(nodeName);
        }

        // Continue recursion
        for (Resource child : resource.getChildren()) {
            scan(child, template);
        }
    }
}