package com.scorp.core.models;

import java.util.List;

import org.apache.sling.api.resource.Resource;

import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Exporter;
import org.apache.sling.models.annotations.Model;

import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import com.adobe.cq.export.json.ComponentExporter;

@Model(
        adaptables = Resource.class,
        adapters = {
                ComponentExporter.class
        },
        resourceType = FooterModel.RESOURCE_TYPE,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
@Exporter(
        name = "jackson",
        extensions = "json")
public class FooterModel implements ComponentExporter {

    public static final String RESOURCE_TYPE =
            "scorp/components/footer";

    @ValueMapValue
    private String footerText;

    @ChildResource(name = "footerLinks")
    private List<FooterLink> footerLinks;

    public String getFooterText() {
        return footerText;
    }

    public List<FooterLink> getFooterLinks() {
        return footerLinks;
    }

    @Override
    public String getExportedType() {
        return RESOURCE_TYPE;
    }
}