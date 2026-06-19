package com.scorp.core.eds.template;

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
        ServletResolverConstants.SLING_SERVLET_PATHS + "=/bin/scorp/eds/template",
        ServletResolverConstants.SLING_SERVLET_METHODS + "=" + HttpConstants.METHOD_GET
    }
)
public class TemplateServlet
        extends org.apache.sling.api.servlets.SlingSafeMethodsServlet {

    @Reference
    private TemplateLoader templateLoader;

    @Override
    protected void doGet(
            SlingHttpServletRequest request,
            SlingHttpServletResponse response) {

        try {

            String path = request.getParameter("path");

            Resource template =
                    request.getResourceResolver()
                            .getResource(path);

            if (template == null) {
                response.sendError(
                        SlingHttpServletResponse.SC_NOT_FOUND,
                        "Template not found: " + path);
                return;
            }

            EDSTemplate edsTemplate =
                    templateLoader.load(template);

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            new ObjectMapper()
                    .writeValue(
                            response.getWriter(),
                            edsTemplate);

        } catch (Exception e) {

            e.printStackTrace();

            try {
                response.sendError(
                        SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        e.getMessage());
            } catch (Exception ignored) {
            }
        }
    }
}