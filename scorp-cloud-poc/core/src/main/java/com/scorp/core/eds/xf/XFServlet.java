package com.scorp.core.eds.xf;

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
        + "=/bin/scorp/eds/xf",

ServletResolverConstants.SLING_SERVLET_METHODS
        + "=" + HttpConstants.METHOD_GET
})
public class XFServlet
extends org.apache.sling.api.servlets.SlingSafeMethodsServlet {

    @Reference
    private XFLoader xfLoader;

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

            EDSXF xf =
                    xfLoader.load(resource);

            response.setContentType(
                    "application/json");

            response.setCharacterEncoding(
                    "UTF-8");

            new ObjectMapper()
                    .writeValue(
                            response.getWriter(),
                            xf);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}