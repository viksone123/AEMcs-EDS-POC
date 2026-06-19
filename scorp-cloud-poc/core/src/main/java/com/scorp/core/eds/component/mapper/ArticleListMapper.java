package com.scorp.core.eds.component.mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;

import org.osgi.service.component.annotations.Component;

import com.scorp.core.eds.component.ComponentMapper;
import com.scorp.core.eds.component.EDSBlock;

@Component(service = ComponentMapper.class)
public class ArticleListMapper implements ComponentMapper {

   @Override
public boolean supports(
        String resourceType) {

    return resourceType != null
            && resourceType.contains(
                    "articlelist");
}
    @Override
    public EDSBlock map(Resource resource) {

        EDSBlock block = new EDSBlock();

        block.setBlockType("articlelist");

        List<Map<String, String>> articles =
                new ArrayList<>();

        Resource articlesNode =
                resource.getChild("articles");

        if (articlesNode != null) {

            for (Resource item :
                    articlesNode.getChildren()) {

                ValueMap vm =
                        item.getValueMap();

                Map<String, String> article =
                        new HashMap<>();

                article.put(
                        "title",
                        vm.get("title", ""));

                article.put(
                        "description",
                        vm.get("description", ""));

                article.put(
                        "articleLink",
                        vm.get("articleLink", ""));

                articles.add(article);
            }
        }

        block.getData()
                .put("articles", articles);

        return block;
    }
}