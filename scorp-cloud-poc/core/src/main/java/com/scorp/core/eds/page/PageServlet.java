package com.scorp.core.eds.page;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;

import org.apache.sling.api.resource.Resource;

import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.ServletResolverConstants;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;

@Component(
        service = Servlet.class,
        property = {
                ServletResolverConstants.SLING_SERVLET_PATHS
                        + "=/bin/scorp/eds/page",

                ServletResolverConstants.SLING_SERVLET_METHODS
                        + "=" + HttpConstants.METHOD_GET
        })
public class PageServlet
        extends org.apache.sling.api.servlets.SlingSafeMethodsServlet {

    @Reference
    private PageLoader pageLoader;

    @Override
    protected void doGet(
            SlingHttpServletRequest request,
            SlingHttpServletResponse response) {

        try {

            String path =
                    request.getParameter("path");

            Resource page =
                    request.getResourceResolver()
                            .getResource(path);

            if (page == null) {

                response.sendError(
                        SlingHttpServletResponse.SC_NOT_FOUND,
                        "Page not found");

                return;
            }

            EDSPage edsPage =
                    pageLoader.load(page);

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            new ObjectMapper()
                    .writeValue(
                            response.getWriter(),
                            edsPage);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}