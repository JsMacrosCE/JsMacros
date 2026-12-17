package com.jsmacrosce.doclet.core.mddoclet;

import com.jsmacrosce.doclet.DocletIgnore;
import com.sun.source.util.DocTrees;
import jdk.javadoc.doclet.Doclet;
import jdk.javadoc.doclet.DocletEnvironment;
import jdk.javadoc.doclet.Reporter;
import com.jsmacrosce.doclet.core.BasicDocCommentParser;
import com.jsmacrosce.doclet.core.BasicTypeResolver;
import com.jsmacrosce.doclet.core.DocletModelBuilder;
import com.jsmacrosce.doclet.core.render.MarkdownWriter;
import com.jsmacrosce.doclet.options.Links;
import com.jsmacrosce.doclet.options.McVersion;
import com.jsmacrosce.doclet.options.IgnoredItem;
import com.jsmacrosce.doclet.options.OutputDirectory;
import com.jsmacrosce.doclet.options.Version;

import javax.lang.model.SourceVersion;
import javax.tools.Diagnostic;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;

@DocletIgnore
public class Main implements Doclet {
    private Reporter reporter;

    @Override
    public void init(Locale locale, Reporter reporter) {
        this.reporter = reporter;
    }

    @Override
    public String getName() {
        return "VitePressDoc Generator (Core)";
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
        DocTrees trees = environment.getDocTrees();
        BasicTypeResolver typeResolver = new BasicTypeResolver();
        DocletModelBuilder builder = new DocletModelBuilder(typeResolver, new BasicDocCommentParser(trees));
        var model = builder.build(environment);

        File outDir = OutputDirectory.outputDir.toPath().resolve("content")
            .resolve(McVersion.mcVersion).toFile();
        if (!outDir.exists() && !outDir.mkdirs()) {
            reporter.print(Diagnostic.Kind.ERROR, "Failed to create Minecraft target dir\n");
            return false;
        }

        // The same model produces both trees in one javadoc run. VitePress source
        // keeps links, tokens and frontmatter; the plain tree is what agents fetch.
        File plainDir = OutputDirectory.outputDir.toPath().resolve("markdown")
            .resolve(McVersion.mcVersion).toFile();
        if (!plainDir.exists() && !plainDir.mkdirs()) {
            reporter.print(Diagnostic.Kind.ERROR, "Failed to create plain markdown dir\n");
            return false;
        }

        try {
            MarkdownWriter writer = new MarkdownWriter();
            writer.setExternalPackages(Links.externalPackages);
            writer.setSourceMinecraftVersion(McVersion.sourceVersion());
            writer.write(model, outDir, Version.version, McVersion.mcVersion);

            MarkdownWriter plain = new MarkdownWriter(MarkdownWriter.Flavor.PLAIN);
            plain.setExternalPackages(Links.externalPackages);
            plain.setSourceMinecraftVersion(McVersion.sourceVersion());
            plain.write(model, plainDir, Version.version, McVersion.mcVersion);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }
}
