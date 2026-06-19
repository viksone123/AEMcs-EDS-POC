package com.scorp.core.eds.component;

import javax.servlet.Servlet;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;

import org.apache.sling.api.resource.Resource;

import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.ServletResolverConstants;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(
service = Servlet.class,
property = {
ServletResolverConstants.SLING_SERVLET_PATHS
        + "=/bin/scorp/eds/component",

ServletResolverConstants.SLING_SERVLET_METHODS
        + "=" + HttpConstants.METHOD_GET
})
public class ComponentServlet
extends org.apache.sling.api.servlets.SlingSafeMethodsServlet {

    @Reference
    private ComponentLoader componentLoader;

    @Override
    protected void doGet(
            SlingHttpServletRequest request,
            SlingHttpServletResponse response) {

        try {

            String path =
                    request.getParameter("path");

            Resource resource =
                    request.getResourceResolver()
                            .getResource(path);

            EDSBlock block =
                    componentLoader.load(resource);

            response.setContentType(
                    "application/json");

            new ObjectMapper()
                    .writeValue(
                            response.getWriter(),
                            block);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}