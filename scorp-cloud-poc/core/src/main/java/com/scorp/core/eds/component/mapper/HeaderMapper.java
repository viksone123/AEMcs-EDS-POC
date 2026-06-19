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
public class HeaderMapper implements ComponentMapper {

    @Override
    public boolean supports(String resourceType) {

        return resourceType != null
                && resourceType.contains("header");
    }

    @Override
    public EDSBlock map(Resource resource) {

        EDSBlock block =
                new EDSBlock();

        block.setBlockType("header");

        ValueMap vm =
                resource.getValueMap();

        Map<String, Object> data =
                new HashMap<>();

        data.put(
                "logo",
                vm.get("logo", ""));

        data.put(
                "buttonText",
                vm.get("buttonText", ""));

        data.put(
                "adaptiveFormPath",
                vm.get("adaptiveFormPath", ""));

        List<Map<String, String>> navLinks =
                new ArrayList<>();

        Resource navigationLinks =
                resource.getChild(
                        "navigationLinks");

        if (navigationLinks != null) {

            for (Resource item :
                    navigationLinks.getChildren()) {

                ValueMap itemVm =
                        item.getValueMap();

                Map<String, String> navItem =
                        new HashMap<>();

                navItem.put(
                        "title",
                        itemVm.get(
                                "title",
                                ""));

                navItem.put(
                        "url",
                        itemVm.get(
                                "url",
                                ""));

                navLinks.add(
                        navItem);
            }
        }

        data.put(
                "navigationLinks",
                navLinks);

        block.setData(
                data);

        return block;
    }
}