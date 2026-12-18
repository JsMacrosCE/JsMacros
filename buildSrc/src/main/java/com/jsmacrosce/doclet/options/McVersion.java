package com.jsmacrosce.doclet.options;

import com.jsmacrosce.doclet.DocletIgnore;
import jdk.javadoc.doclet.Doclet;

import java.util.List;

@DocletIgnore
public class McVersion implements Doclet.Option {
    /** Public Minecraft target shown in docs, e.g. the compatibility line `26.1`. */
    public static String mcVersion;
    /** Exact Minecraft artifact used for external source links, e.g. compile pin `26.1.2`. */
    public static String mcSourceVersion;

    @Override
    public int getArgumentCount() {
        return 1;
    }

    @Override
    public String getDescription() {
        return "Minecraft target and exact source version";
    }

    @Override
    public Kind getKind() {
        return Kind.STANDARD;
    }

    @Override
    public List<String> getNames() {
        return List.of("-mcv", "--mcversion", "-mcsrcv", "--mcsourceversion");
    }

    @Override
    public String getParameters() {
        return "<McVersion: SemVer>";
    }

    @Override
    public boolean process(String option, List<String> arguments) {
        if (option.equals("-mcsrcv") || option.equals("--mcsourceversion")) {
            mcSourceVersion = arguments.get(0);
        } else {
            mcVersion = arguments.get(0);
        }
        return true;
    }

    /** Exact artifact version for source-browser links, falling back to the display target. */
    public static String sourceVersion() {
        return mcSourceVersion == null || mcSourceVersion.isBlank() ? mcVersion : mcSourceVersion;
    }
}
