package com.scorp.core.eds.ue;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;

import javax.servlet.Servlet;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Emits the Universal Editor config you commit to your GitHub repo.
 *
 *   GET /bin/scorp/ue-config?file=models
 *   GET /bin/scorp/ue-config?file=definition[&group=Scorp%20Blocks&groupId=scorp-blocks]
 *   GET /bin/scorp/ue-config?file=filters[&template=/conf/scorp-cloud-poc/settings/wcm/templates/landing]
 *
 * Save each response into your repo root as component-models.json,
 * component-definition.json and component-filters.json respectively.
 *
 * This is a build-time/developer utility — protect it behind author
 * permissions and keep it off publish.
 */
@Component(
        service = Servlet.class,
        property = {
                "sling.servlet.paths=/bin/scorp/ue-config",
                "sling.servlet.methods=GET"
        }
)
public class UniversalEditorServlet extends SlingSafeMethodsServlet {

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws IOException {

        // Configure the registry to match your project's components.
        EdsConverter.BlockRegistry registry = EdsConverter.BlockRegistry.defaults();
        EdsConverter.UniversalEditorGenerator gen = new EdsConverter.UniversalEditorGenerator();

        String file = request.getParameter("file");
        if (file == null) {
            response.setStatus(SlingHttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Missing 'file' parameter (models | definition | filters).");
            return;
        }

        response.setContentType("application/json;charset=UTF-8");

        switch (file) {
            case "models":
                response.getWriter().write(gen.componentModels(registry));
                break;

            case "definition":
                String group = param(request, "group", "Scorp Blocks");
                String groupId = param(request, "groupId", "scorp-blocks");
                response.getWriter().write(gen.componentDefinition(registry, group, groupId));
                break;

            case "filters":
                response.getWriter().write(gen.componentFilters(filters(request, registry)));
                break;

            default:
                response.setStatus(SlingHttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("Unknown file '" + file + "'.");
        }
    }

    /** Derive filters from a template's structure, or fall back to one section with every block. */
    private Map<String, List<String>> filters(SlingHttpServletRequest request,
                                               EdsConverter.BlockRegistry registry) {
        String templatePath = request.getParameter("template");
        if (templatePath != null && !templatePath.isEmpty()) {
            Resource tpl = request.getResourceResolver().getResource(templatePath);
            Resource structure = tpl != null ? tpl.getChild("structure/jcr:content") : null;
            if (structure != null) {
                return new EdsConverter.TemplateConverter(registry)
                        .convert(new SlingPageNodeAdapter(structure));
            }
        }
        // Fallback: allow every registered block in the default section.
        List<String> all = new ArrayList<>();
        for (EdsConverter.BlockDefinition d : registry.all()) {
            if (!all.contains(d.id)) all.add(d.id);
        }
        Map<String, List<String>> filters = new LinkedHashMap<>();
        filters.put("section", all);
        return filters;
    }

    private static String param(SlingHttpServletRequest request, String name, String def) {
        String v = request.getParameter(name);
        return (v == null || v.isEmpty()) ? def : v;
    }
}
