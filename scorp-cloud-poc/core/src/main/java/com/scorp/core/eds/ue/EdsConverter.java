package com.scorp.core.eds.ue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * AEM -> Universal Editor (Edge Delivery "Crosswalk") config generator.
 *
 * Content lives in AEM, code lives in your GitHub repo, the Universal Editor
 * edits it. This generates the three files your repo needs:
 *
 *   component-models.json      fields per block       (from each component)
 *   component-definition.json  blocks for the editor  (from each component)
 *   component-filters.json     allowed children       (from each template)
 *
 * The engine works against the {@link PageNode} abstraction, not AEM APIs, so
 * it compiles and runs standalone. A Sling adapter bridges it to live content.
 */
public final class EdsConverter {

    private EdsConverter() { }

    /* ===================== JCR node abstraction ===================== */

    public interface PageNode {
        String getName();
        String getResourceType();
        String getProperty(String key);
        List<PageNode> getChildren();
    }

    public static final class MapPageNode implements PageNode {
        private final String name, resourceType;
        private final Map<String, String> props = new LinkedHashMap<>();
        private final List<PageNode> children = new ArrayList<>();
        public MapPageNode(String name, String rt) { this.name = name; this.resourceType = rt; }
        public MapPageNode prop(String k, String v) { props.put(k, v); return this; }
        public MapPageNode child(PageNode c) { children.add(c); return this; }
        @Override public String getName() { return name; }
        @Override public String getResourceType() { return resourceType; }
        @Override public String getProperty(String k) { return props.get(k); }
        @Override public List<PageNode> getChildren() { return children; }
    }

    /* ===================== Mapping model ===================== */

    /** Universal Editor field component types. */
    public enum FieldType {
        TEXT("text", "string"),
        RICHTEXT("richtext", "string"),
        REFERENCE("aem-content", "string"), // content/asset path picker
        SELECT("select", "string"),
        BOOLEAN("boolean", "boolean"),
        NUMBER("number", "number");
        public final String component, valueType;
        FieldType(String component, String valueType) { this.component = component; this.valueType = valueType; }
    }

    public static final class FieldMapping {
        public final String name;     // property persisted in AEM
        public final String label;
        public final FieldType type;
        public final List<String[]> options = new ArrayList<>(); // {name,value} for SELECT
        public FieldMapping(String name, String label, FieldType type) {
            this.name = name; this.label = label; this.type = type;
        }
        public FieldMapping option(String name, String value) { options.add(new String[]{name, value}); return this; }
    }

    public static final class BlockDefinition {
        public final String resourceType;
        public final String id;            // model id / block id
        public final String title;         // editor label
        public final boolean defaultContent; // true => UE "text" default content
        public final List<FieldMapping> fields = new ArrayList<>();

        private BlockDefinition(String rt, String id, String title, boolean dc) {
            this.resourceType = rt; this.id = id; this.title = title; this.defaultContent = dc;
        }
        public static BlockDefinition block(String rt, String id, String title) {
            return new BlockDefinition(rt, id, title, false);
        }
        public static BlockDefinition text(String rt) {
            return new BlockDefinition(rt, "text", "Text", true);
        }
        public BlockDefinition field(String name, String label, FieldType type) {
            fields.add(new FieldMapping(name, label, type)); return this;
        }
        public FieldMapping addField(String name, String label, FieldType type) {
            FieldMapping f = new FieldMapping(name, label, type); fields.add(f); return f;
        }
    }

    public static final class BlockRegistry {
        private final Map<String, BlockDefinition> byType = new LinkedHashMap<>();
        private final List<String> containerTypes = new ArrayList<>();
        public BlockRegistry register(BlockDefinition d) { byType.put(d.resourceType, d); return this; }
        public BlockRegistry container(String rt) { containerTypes.add(rt); return this; }
        public BlockDefinition get(String rt) { return rt == null ? null : byType.get(rt); }
        public Iterable<BlockDefinition> all() { return byType.values(); }
        public boolean isContainer(String rt) {
            if (rt == null) return false;
            for (String c : containerTypes) if (rt.equals(c)) return true;
            return rt.contains("responsivegrid") || rt.endsWith("/container") || rt.endsWith("/section");
        }

        public static BlockRegistry defaults() {
            BlockRegistry r = new BlockRegistry();
            r.container("wcm/foundation/components/responsivegrid");
            r.container("scorp-cloud-poc/components/section");

            r.register(BlockDefinition.text("foundation/components/text"));

            r.register(BlockDefinition.block("scorp-cloud-poc/components/title", "title", "Title")
                    .field("title", "Title Text", FieldType.TEXT));

            BlockDefinition flip = BlockDefinition.block(
                    "scorp-cloud-poc/components/flipcard", "flipcard", "Flip Card");
            flip.field("frontTitle", "Front Title", FieldType.TEXT)
                .field("frontImage", "Front Image", FieldType.REFERENCE)
                .field("backText",   "Back Text",   FieldType.RICHTEXT)
                .field("linkText",   "Link Text",   FieldType.TEXT)
                .field("linkUrl",    "Link URL",    FieldType.REFERENCE)
                .addField("flipTrigger", "Flip Trigger", FieldType.SELECT)
                    .option("On hover", "hover").option("On click", "click");
            r.register(flip);
            return r;
        }
    }

    /* ===================== Template -> filters ===================== */

    /** Derives component-filters entries (allowed blocks per container) from a template structure. */
    public static final class TemplateConverter {
        private final BlockRegistry reg;
        public TemplateConverter(BlockRegistry reg) { this.reg = reg; }

        /** @return map of container id -> allowed block ids. */
        public Map<String, List<String>> convert(PageNode structureContent) {
            Map<String, List<String>> filters = new LinkedHashMap<>();
            List<String> section = new ArrayList<>();
            filters.put("section", section);
            collect(structureContent, section);
            return filters;
        }

        private void collect(PageNode node, List<String> allowed) {
            String allowedProp = node.getProperty("cq:allowedComponents");
            if (allowedProp != null && !allowedProp.isBlank()) {
                for (String rt : allowedProp.split(",")) addBlock(rt.trim(), allowed);
            }
            for (PageNode child : node.getChildren()) {
                if (reg.isContainer(child.getResourceType())) {
                    collect(child, allowed);
                } else {
                    addBlock(child.getResourceType(), allowed);
                }
            }
        }

        private void addBlock(String rt, List<String> allowed) {
            BlockDefinition d = reg.get(rt);
            String id = d != null ? d.id : EdsConverter.lastSegment(rt);
            if (!id.isEmpty() && !allowed.contains(id)) allowed.add(id);
        }
    }

    /* ===================== Universal Editor JSON ===================== */

    public static final class UniversalEditorGenerator {

        public String componentModels(BlockRegistry reg) {
            Json.Arr arr = Json.arr();
            for (BlockDefinition d : reg.all()) {
                if (d.defaultContent) continue; // text default content has no custom model
                Json.Obj model = Json.obj().put("id", d.id);
                Json.Arr fields = Json.arr();
                for (FieldMapping f : d.fields) {
                    Json.Obj field = Json.obj()
                            .put("component", f.type.component)
                            .put("name", f.name)
                            .put("value", "")
                            .put("label", f.label)
                            .put("valueType", f.type.valueType);
                    if (f.type == FieldType.SELECT) {
                        Json.Arr opts = Json.arr();
                        for (String[] o : f.options) {
                            opts.add(Json.obj().put("name", o[0]).put("value", o[1]));
                        }
                        field.put("options", opts);
                    }
                    fields.add(field);
                }
                model.put("fields", fields);
                arr.add(model);
            }
            return arr.toString(0);
        }

        public String componentDefinition(BlockRegistry reg, String groupTitle, String groupId) {
            Json.Arr blocks = Json.arr();
            Json.Arr defaults = Json.arr();
            for (BlockDefinition d : reg.all()) {
                if (d.defaultContent) {
                    defaults.add(Json.obj()
                            .put("title", d.title)
                            .put("id", d.id)
                            .put("plugins", Json.obj().put("xwalk", Json.obj().put("page", Json.obj()
                                    .put("resourceType", "core/franklin/components/text/v1/text")
                                    .put("template", Json.obj().put("text", "<p>Text</p>"))))));
                } else {
                    blocks.add(Json.obj()
                            .put("title", d.title)
                            .put("id", d.id)
                            .put("plugins", Json.obj().put("xwalk", Json.obj().put("page", Json.obj()
                                    .put("resourceType", "core/franklin/components/block/v1/block")
                                    .put("template", Json.obj()
                                            .put("name", d.title)
                                            .put("model", d.id))))));
                }
            }
            Json.Arr groups = Json.arr();
            groups.add(Json.obj().put("title", groupTitle).put("id", groupId).put("components", blocks));
            groups.add(Json.obj().put("title", "Default Content").put("id", "default").put("components", defaults));
            return Json.obj().put("groups", groups).toString(0);
        }

        public String componentFilters(Map<String, List<String>> filters) {
            Json.Arr arr = Json.arr();
            for (Map.Entry<String, List<String>> e : filters.entrySet()) {
                Json.Arr comps = Json.arr();
                for (String id : e.getValue()) comps.add(id);
                arr.add(Json.obj().put("id", e.getKey()).put("components", comps));
            }
            return arr.toString(0);
        }
    }

    /* ===================== Tiny JSON writer ===================== */

    static final class Json {
        static Obj obj() { return new Obj(); }
        static Arr arr() { return new Arr(); }

        static String esc(String s) {
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                switch (c) {
                    case '"': b.append("\\\""); break;
                    case '\\': b.append("\\\\"); break;
                    case '\n': b.append("\\n"); break;
                    case '\r': b.append("\\r"); break;
                    case '\t': b.append("\\t"); break;
                    default: b.append(c);
                }
            }
            return b.toString();
        }

        static String indent(int n) { return "  ".repeat(n); }

        static void writeValue(StringBuilder sb, Object v, int depth) {
            if (v instanceof Obj) ((Obj) v).write(sb, depth);
            else if (v instanceof Arr) ((Arr) v).write(sb, depth);
            else if (v instanceof Boolean || v instanceof Number) sb.append(v);
            else sb.append('"').append(esc(String.valueOf(v))).append('"');
        }

        static final class Obj {
            final List<String> keys = new ArrayList<>();
            final List<Object> vals = new ArrayList<>();
            Obj put(String k, Object v) { keys.add(k); vals.add(v); return this; }
            String toString(int depth) { StringBuilder sb = new StringBuilder(); write(sb, depth); return sb.toString(); }
            void write(StringBuilder sb, int depth) {
                if (keys.isEmpty()) { sb.append("{}"); return; }
                sb.append("{\n");
                for (int i = 0; i < keys.size(); i++) {
                    sb.append(indent(depth + 1)).append('"').append(esc(keys.get(i))).append("\": ");
                    writeValue(sb, vals.get(i), depth + 1);
                    sb.append(i < keys.size() - 1 ? ",\n" : "\n");
                }
                sb.append(indent(depth)).append('}');
            }
        }

        static final class Arr {
            final List<Object> items = new ArrayList<>();
            Arr add(Object v) { items.add(v); return this; }
            String toString(int depth) { StringBuilder sb = new StringBuilder(); write(sb, depth); return sb.toString(); }
            void write(StringBuilder sb, int depth) {
                if (items.isEmpty()) { sb.append("[]"); return; }
                sb.append("[\n");
                for (int i = 0; i < items.size(); i++) {
                    sb.append(indent(depth + 1));
                    writeValue(sb, items.get(i), depth + 1);
                    sb.append(i < items.size() - 1 ? ",\n" : "\n");
                }
                sb.append(indent(depth)).append(']');
            }
        }
    }

    static String lastSegment(String rt) {
        if (rt == null) return "block";
        int i = rt.lastIndexOf('/');
        return i >= 0 ? rt.substring(i + 1) : rt;
    }

    /* ===================== Demo ===================== */

    public static void main(String[] args) {
        BlockRegistry reg = BlockRegistry.defaults();
        UniversalEditorGenerator gen = new UniversalEditorGenerator();

        System.out.println("=== component-models.json ===");
        System.out.println(gen.componentModels(reg));

        System.out.println("\n=== component-definition.json ===");
        System.out.println(gen.componentDefinition(reg, "Scorp Blocks", "scorp-blocks"));

        MapPageNode tpl = new MapPageNode("jcr:content", "scorp-cloud-poc/components/page");
        MapPageNode root = new MapPageNode("root", "wcm/foundation/components/responsivegrid")
                .prop("cq:allowedComponents",
                        "scorp-cloud-poc/components/title,foundation/components/text,scorp-cloud-poc/components/flipcard");
        tpl.child(root);
        Map<String, List<String>> filters = new TemplateConverter(reg).convert(tpl);

        System.out.println("\n=== component-filters.json ===");
        System.out.println(gen.componentFilters(filters));
    }
}
