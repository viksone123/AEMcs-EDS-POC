package com.scorp.core.eds.page;

import org.apache.sling.api.resource.Resource;
import org.osgi.service.component.annotations.Component;

@Component(service = PageLoader.class)
public class PageLoaderImpl implements PageLoader {

    @Override
    public EDSPage load(Resource pageResource) {

        EDSPage page = new EDSPage();

        page.setPageName(pageResource.getName());
        page.setPagePath(pageResource.getPath());

        scan(pageResource, page);

        return page;
    }

    private void scan(Resource resource,
                      EDSPage page) {

        String resourceType =
                resource.getResourceType();

        if (isAuthorableComponent(resource, resourceType)) {

            EDSComponent component =
                    new EDSComponent();

            component.setName(resource.getName());
            component.setResourceType(resourceType);

            page.getComponents().add(component);
        }

        for (Resource child : resource.getChildren()) {
            scan(child, page);
        }
    }

    private boolean isAuthorableComponent(
            Resource resource,
            String resourceType) {

        if (resourceType == null) {
            return false;
        }

        if ("cq:Page".equals(resourceType)) {
            return false;
        }

        if ("nt:unstructured".equals(resourceType)) {
            return false;
        }

        if ("jcr:content".equals(resource.getName())) {
            return false;
        }

        if (resourceType.endsWith("/page")) {
            return false;
        }

        if (resourceType.endsWith("/container")) {
            return false;
        }

        return true;
    }
}