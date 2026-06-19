package com.scorp.core.eds.component;

import java.util.ArrayList;
import java.util.List;

import org.apache.sling.api.resource.Resource;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;

@Component(service = ComponentLoader.class)
public class ComponentLoaderImpl implements ComponentLoader {

    private final List<ComponentMapper> mappers =
            new ArrayList<>();

    @Reference(
            service = ComponentMapper.class,
            cardinality = ReferenceCardinality.MULTIPLE,
            policy = ReferencePolicy.DYNAMIC)
    protected void bindMapper(
            ComponentMapper mapper) {

        System.out.println(
                "Binding Mapper : "
                        + mapper.getClass().getName());

        mappers.add(mapper);
    }

    protected void unbindMapper(
            ComponentMapper mapper) {

        mappers.remove(mapper);
    }

    @Override
    public EDSBlock load(
            Resource component) {

        System.out.println(
                "Mapper Count = "
                        + mappers.size());

        String resourceType =
                component.getResourceType();

        System.out.println(
                "Resource Type = "
                        + resourceType);

        for (ComponentMapper mapper :
                mappers) {

            System.out.println(
                    "Checking Mapper = "
                            + mapper.getClass().getName());

            if (mapper.supports(
                    resourceType)) {

                System.out.println(
                        "MATCHED");

                return mapper.map(
                        component);
            }
        }

        EDSBlock block =
                new EDSBlock();

        block.setBlockType(
                "unsupported");

        return block;
    }
}