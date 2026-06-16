package com.scorp.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model(adaptables = Resource.class)
public class ArticleItem {

    @ValueMapValue
    private String title;

    @ValueMapValue
    private String description;

    @ValueMapValue
    private String articleLink;

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getArticleLink() {
        return articleLink;
    }
}