package com.scorp.core.eds.xf;

import org.apache.sling.api.resource.Resource;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import com.scorp.core.eds.component.ComponentLoader;
import com.scorp.core.eds.component.EDSBlock;

@Component(service = XFLoader.class)
public class XFLoaderImpl implements XFLoader {

    @Reference
    private ComponentLoader componentLoader;

    @Override
    public EDSXF load(Resource xfResource) {

        EDSXF xf = new EDSXF();

        if (xfResource == null) {
            return xf;
        }

        xf.setXfName(xfResource.getName());
        xf.setXfPath(xfResource.getPath());

        System.out.println(
                "================================");

        System.out.println(
                "Loading XF : "
                        + xfResource.getPath());

        System.out.println(
                "================================");

        /*
         * CASE 1
         *
         * /content/experience-fragments/.../header
         */

        Resource master =
                xfResource.getChild(
                        "master");

        if (master != null) {

            Resource content =
                    master.getChild(
                            "jcr:content");

            if (content != null) {

                Resource root =
                        content.getChild(
                                "root");

                if (root != null) {

                    processComponents(
                            root,
                            xf);

                    return xf;
                }
            }
        }

        /*
         * CASE 2
         *
         * /content/experience-fragments/.../master
         */

        Resource content =
                xfResource.getChild(
                        "jcr:content");

        if (content != null) {

            Resource root =
                    content.getChild(
                            "root");

            if (root != null) {

                processComponents(
                        root,
                        xf);

                return xf;
            }
        }

        /*
         * CASE 3
         *
         * /content/experience-fragments/.../master/jcr:content
         */

        Resource root =
                xfResource.getChild(
                        "root");

        if (root != null) {

            processComponents(
                    root,
                    xf);
        }

        return xf;
    }

    private void processComponents(
            Resource resource,
            EDSXF xf) {

        if (resource == null) {
            return;
        }

        String resourceType =
                resource.getResourceType();

        System.out.println(
                "Scanning Resource : "
                        + resource.getPath());

        System.out.println(
                "Resource Type : "
                        + resourceType);

        /*
         * Skip containers,
         * pages,
         * technical nodes
         */

        if (resourceType != null
                && !resourceType.equals(
                        "nt:unstructured")
                && !resourceType.contains(
                        "/container")
                && !resourceType.contains(
                        "/page")
                && !resourceType.contains(
                        "responsivegrid")
                && !resourceType.equals(
                        "cq/experience-fragments/components/experiencefragment")) {

            try {

                EDSBlock block =
                        componentLoader.load(
                                resource);

                if (block != null) {

                    System.out.println(
                            "Returned Block : "
                                    + block.getBlockType());

                    if (!"unsupported".equals(
                            block.getBlockType())) {

                        xf.getBlocks()
                                .add(block);
                    }
                }

            } catch (Exception e) {

                e.printStackTrace();
            }
        }

        /*
         * Recursively scan all children
         */

        for (Resource child :
                resource.getChildren()) {

            processComponents(
                    child,
                    xf);
        }
    }
}