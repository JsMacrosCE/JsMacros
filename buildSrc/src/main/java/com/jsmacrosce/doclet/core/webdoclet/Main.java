package com.jsmacrosce.doclet.core.webdoclet;

import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.doclet.core.ClassGroup;
import com.jsmacrosce.doclet.core.ScriptNamespaceReader;
import com.sun.source.util.DocTrees;
import jdk.javadoc.doclet.Doclet;
import jdk.javadoc.doclet.DocletEnvironment;
import jdk.javadoc.doclet.Reporter;
import com.jsmacrosce.FileHandler;
import com.jsmacrosce.doclet.core.webdoclet.parsers.ClassParser;
import com.jsmacrosce.doclet.options.IgnoredItem;
import com.jsmacrosce.doclet.options.OutputDirectory;
import com.jsmacrosce.doclet.options.Version;
import com.jsmacrosce.doclet.options.Links;
import com.jsmacrosce.doclet.options.McVersion;

import javax.lang.model.SourceVersion;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.Diagnostic;
import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@DocletIgnore
public class Main implements Doclet {
    public static Reporter reporter;
    public static Elements elementUtils;
    public static DocTrees treeUtils;
    public static Types types;
    public static Set<? extends Element> elements;
    public static Map<Element, ClassParser> internalClasses = new LinkedHashMap<>();
    public static List<ScriptNamespaceReader.Namespace> scriptNamespaces = List.of();

    @Override
    public void init(Locale locale, Reporter reporter) {
        Main.reporter = reporter;
    }

    @Override
    public String getName() {
        return "WebDoc Generator (Core)";
    }

    @Override
    public Set<? extends Option> getSupportedOptions() {
        return Set.of(
                new Version(),
                new McVersion(),
                new OutputDirectory(),
                new Links(),
                new Links(true),
                new IgnoredItem("-doctitle", 1),
                new IgnoredItem("-notimestamp", 0),
                new IgnoredItem("-windowtitle", 1)
        );
    }

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.RELEASE_16;
    }

    @Override
    public boolean run(DocletEnvironment environment) {
        internalClasses.clear();
        elements = environment.getIncludedElements();
        treeUtils = environment.getDocTrees();
        types = environment.getTypeUtils();
        elementUtils = environment.getElementUtils();
        // Legacy HTML bypasses DocletModelBuilder; share its catalog reader to keep aliases aligned.
        scriptNamespaces = ScriptNamespaceReader.read(elements);

        File outDir = new File(OutputDirectory.outputDir, Version.version);
        try {
            if (!outDir.exists() && !outDir.mkdirs()) {
                reporter.print(Diagnostic.Kind.ERROR, "Failed to create version dir\n");
                return false;
            }

            StringBuilder pkgList = new StringBuilder();
            for (Element element : elements) {
                if (element.getKind() != javax.lang.model.element.ElementKind.PACKAGE) {
                    continue;
                }
                String name = ((javax.lang.model.element.PackageElement) element).getQualifiedName().toString();
                if (Links.externalPackages.containsKey(name)) {
                    continue;
                }
                pkgList.append(name).append("\n");
            }
            if (!pkgList.isEmpty()) {
                pkgList.setLength(pkgList.length() - 1);
            }
            new FileHandler(new File(outDir, "package-list")).write(pkgList.toString());

            elements.stream().filter(e -> e instanceof TypeElement).map(e -> (TypeElement) e).forEach(e -> {
                if (isIgnored(e)) return;
                AnnotationMirror mirror = e.getAnnotationMirrors().stream().filter(a -> a.getAnnotationType().asElement().getSimpleName().toString().equals("Event")).findFirst().orElse(null);
                //Event
                if (mirror != null) {
                    internalClasses.put(e, new ClassParser(e, ClassGroup.Event, getAnnotationValue("value", mirror).toString()));
                    return;
                }

                mirror = e.getAnnotationMirrors().stream().filter(a -> a.getAnnotationType().asElement().getSimpleName().toString().equals("Library")).findFirst().orElse(null);
                //Library
                if (mirror != null) {
                    internalClasses.put(e, new ClassParser(e, ClassGroup.Library, getAnnotationValue("value", mirror).toString()));
                    return;
                }

                internalClasses.put(e, new ClassParser(e, ClassGroup.Class, null));
            });

            StringBuilder searchList = new StringBuilder();
            for (ClassParser value : internalClasses.values()) {
                searchList.append(value.genSearchData());
                File out = new File(outDir, value.getPathPart() + ".html");
                File parent = out.getParentFile();
                if (!parent.exists() && !parent.mkdirs()) {
                    reporter.print(Diagnostic.Kind.ERROR, "Failed to create package dir " + parent + "\n");
                    return false;
                }
                new FileHandler(out).write(value.genXML());
            }
            new FileHandler(new File(outDir, "search-list")).write(searchList.toString());

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    public static Object getAnnotationValue(String key, AnnotationMirror annotation) {
        for (Map.Entry<? extends ExecutableElement, ? extends AnnotationValue> el : annotation.getElementValues().entrySet()) {
            if (el.getKey().getSimpleName().toString().equals(key)) {
                return el.getValue().getValue();
            }
        }
        return null;
    }

    public static boolean isIgnored(Element element) {
        for (Element current = element; current != null; current = current.getEnclosingElement()) {
            if (current.getAnnotation(DocletIgnore.class) != null) return true;
        }
        return false;
    }

}
