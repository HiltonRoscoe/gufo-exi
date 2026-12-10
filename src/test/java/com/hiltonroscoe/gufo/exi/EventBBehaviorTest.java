package com.hiltonroscoe.gufo.exi;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The EXI closure has transitions, so Camille text is the source. The test
 * generates each Rodin save, checks it against that development's coverage
 * rows, and walks the concrete states. Formulas the checker rejects stay in
 * the obligations registry.
 */
class EventBBehaviorTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final String VOCABULARY = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final String ASSIGN = "\u2254";
    private static final String UNION = "\u222a";
    private static final String GE = "\u2265";
    private static final String STRING_TABLE = "entries " + ASSIGN + " entries " + UNION + " {literal}";
    private static final String CREATE_GRAMMAR = "grammars " + ASSIGN + " grammars " + UNION + " {created}";
    private static final String ADD_PRODUCTION = "productions " + ASSIGN + " productions " + UNION + " {learned}";
    private static final String LATER_QNAME = "later " + ASSIGN + " later " + UNION + " {sameName}";
    private static final String BLOCKS = "blocks " + ASSIGN + " blocks " + UNION + " {block}";
    private static final String CHANNELS = "channels " + ASSIGN + " channels " + UNION + " {value}";
    private static final String PADDING = "padding " + ASSIGN + " 0";
    private static final String LENGTH = "length " + ASSIGN + " 2";
    private static final String BOUND = "count" + GE + "maximum";
    private static final String RHS_MESSAGE = "RhsStep.step applies next to a non-maplet";

    private static final List<Development> DEVELOPMENTS = List.of(
            new Development("grammar-cap", "GrammarCap_flag.bum", "limit",
                    "phase", "applied", "pending", "limited",
                    List.of("schemaInformed(stream\u21a6processor)=TRUE")),
            new Development("learning-disable", "LearningDisable_flag.bum", "insert",
                    "phase", "inserted", "pending", "disabled",
                    List.of("learningDisabled(element\u21a6grammar)=TRUE",
                            "alreadyTyped(element\u21a6grammar)=FALSE")),
            new Development("local-value", "LocalValue_flag.bum", "cite",
                    "phase", "referenced", "pending", "cited",
                    List.of("usesLocal(parameters\u21a6processor)=TRUE")),
            new Development("precompression", "Precompression_flag.bum", "rewrite",
                    "phase", "rewritten", "pending", "precompressed",
                    List.of("sourceCompressed(stream\u21a6options)=TRUE")),
            new Development("datatype-map", "DatatypeMap_flag.bum", "report",
                    "phase", "reported", "reading", "signalled",
                    List.of("implementsMap(processor\u21a6options)=FALSE",
                            "mapPresent(options\u21a6header)=TRUE")));

    private static final Map<String, Path> PROJECTS = new LinkedHashMap<>();

    @BeforeAll
    static void translateCamille() throws Exception {
        for (Development development : DEVELOPMENTS) {
            PROJECTS.put(development.directory, CamilleProject.generate(ROOT.resolve("eventb").resolve(development.directory)));
        }
    }

    @Test
    void reasonedModulesDoNotImportTheEventBVocabulary() throws Exception {
        List<Path> files = new ArrayList<>();
        try (var ontology = Files.list(ROOT.resolve("ontology"))) {
            ontology.filter(path -> path.toString().endsWith(".ttl")).forEach(files::add);
        }
        try (var questions = Files.list(ROOT.resolve("cq"))) {
            questions.filter(path -> path.toString().endsWith(".ttl")).forEach(files::add);
        }
        for (Path file : files) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            assertFalse(text.contains(VOCABULARY), file + " names the Event-B coverage vocabulary");
            assertFalse(text.contains("eventb/"), file + " points at the Event-B directory");
        }
    }

    @Test
    void eachDevelopmentAgreesWithItsCoverageAndGlue() throws Exception {
        for (Development development : DEVELOPMENTS) {
            Path project = PROJECTS.get(development.directory);
            String registry = Files.readString(
                    ROOT.resolve("eventb").resolve(development.directory + "-coverage.ttl"),
                    StandardCharsets.UTF_8);
            assertDoesNotImportTheDomain(registry);
            assertTrue(registry.contains("event: "));
            EventBText.check(project, registry, "exi:EventB-");
            List<String> variables = List.of(development.phase, development.flag);
            Set<String> seen = walk(
                    project.resolve(development.concrete),
                    variables,
                    state -> development.after.equals(state.get(development.phase))
                            == "TRUE".equals(state.get(development.flag)));
            assertEquals(Set.of(
                    development.before + ",FALSE",
                    development.after + ",TRUE"), seen, development.directory);
            Map<String, EventSpec> events = events(project.resolve(development.concrete));
            EventSpec event = events.get(development.event);
            assertEquals(development.event, event.refines, development.directory);
            for (String guard : development.guards) {
                assertTrue(event.guards.contains(guard), development.directory + " " + guard);
            }
            Map<String, String> after = Map.of(
                    development.phase, development.after,
                    development.flag, "TRUE");
            assertFalse(enabled(event, after, variables), development.directory);
        }
        String camille = camilleText();
        assertFalse(camille.contains(UNION), "a rejected union is not weakened into Camille");
        assertFalse(camille.contains(GE), "the learning bound is not weakened into Camille");
        assertFalse(camille.contains("next("), "the right-hand side is not weakened into Camille");
    }

    @Test
    void obligationsRecordTheFormulasTheCheckerRejects() throws Exception {
        String registry = Files.readString(ROOT.resolve("eventb/obligations-coverage.ttl"), StandardCharsets.UTF_8);
        assertDoesNotImportTheDomain(registry);
        assertTrue(registry.contains("event: "));
        EventBText.check(PROJECTS.get("grammar-cap"), registry, "exi:EventB-");
        for (String formula : List.of(
                STRING_TABLE, CREATE_GRAMMAR, ADD_PRODUCTION, LATER_QNAME, BLOCKS, CHANNELS, PADDING, LENGTH)) {
            assertRejectedAssignment(registry, formula);
        }
        assertRejectedPredicate(registry, BOUND);
        assertEquals(RHS_MESSAGE, rightHandSideRejection());
        assertTrue(registry.contains(RHS_MESSAGE), RHS_MESSAGE);
        String clauses = Files.readString(ROOT.resolve("ontology/coverage.ttl"), StandardCharsets.UTF_8);
        String combined = registry;
        try (var paths = Files.list(ROOT.resolve("eventb"))) {
            for (Path path : paths.toList()) {
                if (path.toString().endsWith(".ttl")) {
                    combined += Files.readString(path, StandardCharsets.UTF_8);
                }
            }
        }
        Matcher numbers = Pattern.compile("cov:clauseNumber \"([^\"]+)\"").matcher(clauses);
        while (numbers.find()) {
            String clause = numbers.group(1);
            assertTrue(combined.contains("ebcov:clauseNumber \"" + clause + "\""), clause);
        }
    }

    private static String rightHandSideRejection() throws Exception {
        Path dir = Files.createTempDirectory("exi-rhs");
        Files.writeString(dir.resolve("ExiRhs.camille"), """
                context ExiRhs /* Unary right-hand side, used only to record the checker rejection. */

                sets
                  Production /* A grammar production. */
                  Grammar /* The grammar the production names. */

                constants
                  start
                  next

                axioms
                  @start start∈Grammar
                  @next next∈Production×Grammar→Grammar

                end
                """.replace("∈", "\u2208").replace("×", "\u00d7").replace("→", "\u2192"), StandardCharsets.UTF_8);
        Files.writeString(dir.resolve("RhsStep.camille"), """
                machine RhsStep /* Applies next to one production. */

                sees ExiRhs

                variables
                  current

                invariants
                  @typing current∈Grammar

                events
                  event INITIALISATION
                  then
                  @init current ≔ start
                  end

                  event step
                  any production
                  where
                  @grd production∈Production
                  then
                  @act current ≔ next(production)
                  end

                end
                """.replace("∈", "\u2208").replace("≔", ASSIGN), StandardCharsets.UTF_8);
        Path project = CamilleProject.generate(dir);
        IllegalArgumentException rejected = assertThrows(
                IllegalArgumentException.class,
                () -> EventBText.check(project, "exi:EventB-rhs-probe a ebcov:EventBCoverage ;\n    ebcov:status \"recorded\" ;\n    ebcov:rationale \"event: none; carrier: none; class: Undetermined; claim: unresolved. probe\"@en .\n", "exi:EventB-"));
        return rejected.getMessage();
    }

    private static void assertRejectedAssignment(String registry, String formula) {
        IllegalArgumentException rejected = assertThrows(
                IllegalArgumentException.class, () -> EventBText.parseAssignment(formula));
        assertTrue(registry.contains(rejected.getMessage()), rejected.getMessage());
    }

    private static void assertRejectedPredicate(String registry, String formula) {
        IllegalArgumentException rejected = assertThrows(
                IllegalArgumentException.class, () -> EventBText.parsePredicate(formula));
        assertTrue(registry.contains(rejected.getMessage()), rejected.getMessage());
    }

    private static String camilleText() throws Exception {
        StringBuilder text = new StringBuilder();
        try (var directories = Files.list(ROOT.resolve("eventb"))) {
            for (Path directory : directories.toList()) {
                if (!Files.isDirectory(directory)) {
                    continue;
                }
                try (var paths = Files.list(directory)) {
                    for (Path path : paths.toList()) {
                        if (path.toString().endsWith(".camille")) {
                            text.append(Files.readString(path, StandardCharsets.UTF_8));
                        }
                    }
                }
            }
        }
        return text.toString();
    }

    private static void assertDoesNotImportTheDomain(String registry) {
        for (String iri : List.of(
                "https://hiltonroscoe.com/ns/gufo/exi#",
                "https://hiltonroscoe.com/ns/gufo/exi#format",
                "https://hiltonroscoe.com/ns/gufo/exi#grammars",
                "https://hiltonroscoe.com/ns/gufo/exi#profile",
                "https://hiltonroscoe.com/ns/gufo/exi#canonical",
                "https://hiltonroscoe.com/ns/gufo/infoset#",
                "https://hiltonroscoe.com/ns/gufo/xsdstr#",
                "https://hiltonroscoe.com/ns/gufo/xsddt#",
                "https://hiltonroscoe.com/ns/gufo/markup#")) {
            assertFalse(registry.contains("owl:imports <" + iri + ">"), iri);
        }
    }

    private static Set<String> walk(Path machine, List<String> variables, java.util.function.Predicate<Map<String, String>> glue)
            throws Exception {
        Map<String, EventSpec> specs = events(machine);
        Map<String, String> start = apply(new LinkedHashMap<>(), specs.get("INITIALISATION").actions);
        Set<String> seen = new LinkedHashSet<>();
        ArrayDeque<Map<String, String>> pending = new ArrayDeque<>();
        pending.add(start);
        while (!pending.isEmpty()) {
            Map<String, String> state = pending.remove();
            String key = key(variables, state);
            if (!seen.add(key)) {
                continue;
            }
            assertTrue(glue.test(state), key);
            for (EventSpec event : specs.values()) {
                if (event.label.equals("INITIALISATION") || !enabled(event, state, variables)) {
                    continue;
                }
                pending.add(apply(state, event.actions));
            }
        }
        return seen;
    }

    private static boolean enabled(EventSpec event, Map<String, String> state, List<String> variables) {
        for (String guard : event.guards) {
            if (guard.contains("\u2208") || !guard.contains("=")) {
                continue;
            }
            int eq = guard.indexOf('=');
            String left = guard.substring(0, eq);
            String right = guard.substring(eq + 1);
            if (!variables.contains(left)) {
                continue;
            }
            if (!right.equals(state.get(left))) {
                return false;
            }
        }
        return true;
    }

    private static Map<String, String> apply(Map<String, String> state, List<String> actions) {
        Map<String, String> next = new LinkedHashMap<>(state);
        for (String action : actions) {
            if (action.contains(":\u2208")) {
                throw new AssertionError("concrete action is nondeterministic: " + action);
            }
            int becomes = action.indexOf(" " + ASSIGN + " ");
            if (becomes < 0) {
                throw new AssertionError("unparsed action " + action);
            }
            next.put(action.substring(0, becomes), action.substring(becomes + (" " + ASSIGN + " ").length()));
        }
        return next;
    }

    private static String key(List<String> variables, Map<String, String> state) {
        return variables.stream().map(state::get).collect(Collectors.joining(","));
    }

    private static Map<String, EventSpec> events(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, EventSpec> specs = new LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, EventSpec> specs) {
        if (element.getTagName().endsWith(".event")) {
            String label = element.getAttribute("org.eventb.core.label");
            specs.put(label, eventSpec(label, element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static EventSpec eventSpec(String label, Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new EventSpec(label, guards, actions, refines);
    }

    private record Development(
            String directory,
            String concrete,
            String event,
            String phase,
            String flag,
            String before,
            String after,
            List<String> guards) {
    }

    private record EventSpec(String label, List<String> guards, List<String> actions, String refines) {
    }
}
