package com.scorp.core.models;

import java.util.List;

import org.apache.sling.api.resource.Resource;

import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Exporter;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;

import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import com.adobe.cq.export.json.ComponentExporter;

@Model(
        adaptables = Resource.class,
        adapters = {
                ComponentExporter.class
        },
        resourceType = HeaderModel.RESOURCE_TYPE,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
@Exporter(
        name = "jackson",
        extensions = "json")
public class HeaderModel implements ComponentExporter {

    public static final String RESOURCE_TYPE =
            "scorp/components/header";

    @ValueMapValue
    private String logo;

    @ValueMapValue
    private String buttonText;

    @ValueMapValue
    private String adaptiveFormPath;

    @ChildResource(name = "navigationLinks")
    private List<NavigationItem> navigationLinks;

    public String getLogo() {
        return logo;
    }

    public String getButtonText() {
        return buttonText;
    }

    public String getAdaptiveFormPath() {
        return adaptiveFormPath;
    }

    public List<NavigationItem> getNavigationLinks() {
        return navigationLinks;
    }

    @Override
    public String getExportedType() {
        return RESOURCE_TYPE;
    }
}