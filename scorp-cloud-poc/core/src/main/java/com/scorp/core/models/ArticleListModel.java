package com.scorp.core.models;

import java.util.List;

import org.apache.sling.api.resource.Resource;

import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Exporter;
import org.apache.sling.models.annotations.Model;

import org.apache.sling.models.annotations.injectorspecific.ChildResource;

import com.adobe.cq.export.json.ComponentExporter;

@Model(
        adaptables = Resource.class,
        adapters = {
                ComponentExporter.class
        },
        resourceType = ArticleListModel.RESOURCE_TYPE,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
@Exporter(
        name = "jackson",
        extensions = "json")
public class ArticleListModel implements ComponentExporter {

    public static final String RESOURCE_TYPE =
            "scorp/components/articlelist";

    @ChildResource(name = "articles")
    private List<ArticleItem> articles;

    public List<ArticleItem> getArticles() {
        return articles;
    }

    @Override
    public String getExportedType() {
        return RESOURCE_TYPE;
    }
}